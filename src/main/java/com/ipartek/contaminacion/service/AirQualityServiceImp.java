package com.ipartek.contaminacion.service;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.ipartek.contaminacion.model.EstacionMedicion;
import com.ipartek.contaminacion.model.Medicion;
import com.ipartek.contaminacion.model.Station;

import tools.jackson.databind.JsonNode;

@Service
public class AirQualityServiceImp implements AirQualityService {

    private static final Logger log = LoggerFactory.getLogger(AirQualityServiceImp.class);

    @Value("${airquality.base-url}")
    private String URL;

    @Value("${airquality.bizkaia-county-id}")
    private String bizkaiaCountyId;

    private final RestClient restClient = RestClient.create();

    @Override
    public List<Station> obtenerEstacionesBizkaia() {
        JsonNode root = restClient.get()
                .uri(URL + "/stations")
                .retrieve()
                .body(JsonNode.class);

        List<Station> estaciones = new ArrayList<>();

        if (root == null) {
            log.warn("Respuesta vacia de /stations");
            return estaciones;
        }

        JsonNode features = root.path("features");

        if (!features.isArray()) {
            log.warn("Respuesta inesperada de /stations: {}", root);
            return estaciones;
        }

        for (JsonNode feature : features) {
            Station estacion = convertirAEstacion(feature);
            if (estacion != null) {
                estaciones.add(estacion);
            }
        }

        estaciones.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        log.info("{} estaciones en Bizkaia", estaciones.size());

        return estaciones;
    }

    private Station convertirAEstacion(JsonNode feature) {
        JsonNode props = feature.path("properties");
        JsonNode location = props.path("location");

        if (!bizkaiaCountyId.equals(location.path("countyId").asString())) {
            return null;
        }

        String nombre = props.path("name").asString();
        JsonNode coords = feature.path("geometry").path("coordinates");

        if (nombre.isBlank() || !coords.isArray() || coords.size() < 2) {
            log.warn("Estacion descartada (sin nombre o coordenadas): {}", props);
            return null;
        }

        double lon = coords.get(0).asDouble();
        double lat = coords.get(1).asDouble();

        return new Station(nombre, location.path("municipalityId").asString(), lat, lon);
    }

    private static final java.time.format.DateTimeFormatter FORMATO_FECHA_HORA = java.time.format.DateTimeFormatter
            .ofPattern("yyyy-MM-dd'T'HH:mm");

    @Override
    public List<EstacionMedicion> obtenerMedicionesActuales() {

        List<EstacionMedicion> mediciones = new ArrayList<>();

        JsonNode root = restClient.get()
                .uri(URL + "/stations/counties/" + bizkaiaCountyId)
                .retrieve()
                .body(JsonNode.class);

        if (root == null || !root.path("features").isArray()) {
            log.warn("No se han podido obtener las estaciones");
            return mediciones;
        }

        java.util.Map<String, String[]> estaciones = new java.util.LinkedHashMap<>();

        for (JsonNode feature : root.path("features")) {

            JsonNode props = feature.path("properties");
            JsonNode location = props.path("location");

            if (!bizkaiaCountyId.equals(location.path("countyId").asString())) {
                continue;
            }

            String id = feature.path("id").asString();

            if (id.isBlank()) {
                id = props.path("id").asString();
            }

            if (id.isBlank()) {
                log.warn("Estación sin identificador: {}", props);
                continue;
            }

            String nombreEstacion = props.path("name").asString();

            String municipio = location.path("municipalityName").asString();

            if (municipio.isBlank()) {
                municipio = location.path("municipalityId").asString();
            }

            estaciones.put(id, new String[] { nombreEstacion, municipio });
        }

        java.time.LocalDateTime hasta = java.time.LocalDateTime.now();
        java.time.LocalDateTime desde = hasta.minusDays(1);

        java.util.Map<String, String> calidadPorEstacion = new java.util.HashMap<>();

        java.util.Map<String, java.util.Map<String, Medicion>> medicionesPorEstacion = new java.util.HashMap<>();

        try {
            JsonNode datos = restClient.get()
                    .uri(URL + "/measurements/hourly/counties/" + bizkaiaCountyId + "/from/"
                            + desde.format(FORMATO_FECHA_HORA)
                            + "/to/" + hasta.format(FORMATO_FECHA_HORA))
                    .retrieve()
                    .body(JsonNode.class);

            if (datos == null || !datos.isArray()) {
                log.warn("No se han podido obtener las mediciones del condado {}", bizkaiaCountyId);
                return mediciones;
            }

            log.info("Mediciones horarias recibidas del condado {}: {} registros", bizkaiaCountyId, datos.size());

            for (JsonNode registro : datos) {

                if (registro.path("date").asString("").isBlank()) {
                    continue;
                }

                JsonNode estacionesRegistro = registro.path("station");
                if (!estacionesRegistro.isArray()) {
                    continue;
                }

                for (JsonNode estacionRegistro : estacionesRegistro) {

                    String idRegistro = estacionRegistro.path("id").asString("");

                    if (!estaciones.containsKey(idRegistro)) {
                        continue;
                    }

                    String calidadEstacion = estacionRegistro.path("airQualityStation").asString("");

                    if (!calidadEstacion.isBlank()) {
                        calidadPorEstacion.put(idRegistro, calidadEstacion);
                    }

                    JsonNode listaMediciones = estacionRegistro.path("measurements");

                    if (!listaMediciones.isArray()) {
                        continue;
                    }

                    java.util.Map<String, Medicion> ultimasMediciones = medicionesPorEstacion
                            .computeIfAbsent(idRegistro, k -> new java.util.LinkedHashMap<>());

                    for (JsonNode dato : listaMediciones) {

                        String contaminante = dato.path("name").asString("");
                        String unidad = dato.path("unit").asString("");
                        String calidadContaminante = dato.path("airquality").asString("");
                        JsonNode valorNodo = dato.path("value");

                        if (contaminante.isBlank() || !valorNodo.isNumber() || unidad.isBlank()) {
                            continue;
                        }

                        double valor = valorNodo.asDouble();
                        if (valor <= 0) {
                            continue;
                        }

                        Medicion medicion = new Medicion(contaminante, valor, unidad,
                                calidadContaminante.isBlank() ? null : calidadContaminante);

                        ultimasMediciones.put(contaminante, medicion);
                    }
                }
            }

        } catch (org.springframework.web.client.RestClientException e) {
            log.error("Error consultando las mediciones del condado {}: {}",
                    bizkaiaCountyId, e.getMessage());
            return mediciones;
        }

        for (java.util.Map.Entry<String, String[]> entrada : estaciones.entrySet()) {

            String id = entrada.getKey();
            String nombreEstacion = entrada.getValue()[0];
            String municipio = entrada.getValue()[1];

            java.util.Map<String, Medicion> ultimasMediciones = medicionesPorEstacion.get(id);

            if (ultimasMediciones != null && !ultimasMediciones.isEmpty()) {

                EstacionMedicion estacionMedicion = new EstacionMedicion(municipio, nombreEstacion,
                        calidadPorEstacion.get(id), new ArrayList<>(ultimasMediciones.values()));

                mediciones.add(estacionMedicion);

                log.info("Estación {}: {} contaminantes, calidad: {}",
                        nombreEstacion,
                        ultimasMediciones.size(),
                        calidadPorEstacion.getOrDefault(id, "No disponible"));
            }
        }

        log.info("FIN obtenerMedicionesActuales(). Total: {}", mediciones.size());
        return mediciones;
    }
}