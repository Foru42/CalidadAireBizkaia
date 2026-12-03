package com.ipartek.contaminacion.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.ipartek.contaminacion.config.JavaCertConfig;
import com.ipartek.contaminacion.model.EstacionMedicion;
import com.ipartek.contaminacion.model.Medicion;
import com.ipartek.contaminacion.model.Station;

import tools.jackson.databind.JsonNode;

@Service
public class AirQualityServiceImp implements AirQualityService {

    private static final Logger log = LoggerFactory.getLogger(AirQualityServiceImp.class);

    @Value("${airquality.base-url}")
    private String URL;

    private final RestClient restClient = JavaCertConfig.crearRestClientInseguro();

    @Override
    public List<Station> obtenerEstaciones(String countyId) {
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
            Station estacion = convertirAEstacion(feature, countyId);
            if (estacion != null) {
                estaciones.add(estacion);
            }
        }

        estaciones.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        log.info("{} estaciones en Bizkaia", estaciones.size());

        return estaciones;
    }

    private Station convertirAEstacion(JsonNode feature, String countyId) {
        JsonNode props = feature.path("properties");
        JsonNode location = props.path("location");

        if (!countyId.equals(location.path("countyId").asString())) {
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

    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    @Override
    public List<EstacionMedicion> obtenerMedicionesActuales(String countyId) {

        List<EstacionMedicion> mediciones = new ArrayList<>();

        JsonNode root = restClient.get()
                .uri(URL + "/stations/counties/" + countyId)
                .retrieve()
                .body(JsonNode.class);

        if (root == null || !root.path("features").isArray()) {
            log.warn("No se han podido obtener las estaciones");
            return mediciones;
        }

        Map<String, String[]> estaciones = new LinkedHashMap<>();

        for (JsonNode feature : root.path("features")) {

            JsonNode props = feature.path("properties");
            JsonNode location = props.path("location");

            if (!countyId.equals(location.path("countyId").asString())) {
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

        LocalDateTime hasta = LocalDateTime.now();
        LocalDateTime desde = hasta.minusDays(1);

        Map<String, String> calidadPorEstacion = new HashMap<>();

        Map<String, Map<String, Medicion>> medicionesPorEstacion = new HashMap<>();

        try {
            JsonNode datos = restClient.get()
                    .uri(URL + "/measurements/hourly/counties/" + countyId + "/from/"
                            + desde.format(FORMATO_FECHA_HORA)
                            + "/to/" + hasta.format(FORMATO_FECHA_HORA))
                    .retrieve()
                    .body(JsonNode.class);

            if (datos == null || !datos.isArray()) {
                log.warn("No se han podido obtener las mediciones del condado {}", countyId);
                return mediciones;
            }

            log.info("Mediciones horarias recibidas del condado {}: {} registros", countyId, datos.size());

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

                    Map<String, Medicion> ultimasMediciones = medicionesPorEstacion
                            .computeIfAbsent(idRegistro, k -> new LinkedHashMap<>());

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

        } catch (RestClientException e) {
            log.error("Error consultando las mediciones del condado {}: {}", countyId, e.getMessage());
            return mediciones;
        }

        for (Entry<String, String[]> entrada : estaciones.entrySet()) {

            String id = entrada.getKey();
            String nombreEstacion = entrada.getValue()[0];
            String municipio = entrada.getValue()[1];

            Map<String, Medicion> ultimasMediciones = medicionesPorEstacion.get(id);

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

    public Map<String, String> calidadPorNombreDeEstacion(String countyId) {
        Map<String, String> calidades = new HashMap<>();

        try {
            for (EstacionMedicion e : obtenerMedicionesActuales(countyId)) {
                String calidad = e.getCalidadAire();
                if (calidad != null && !calidad.isBlank()) {
                    calidades.put(e.getEstacion(), calidad);
                }
            }
        } catch (RuntimeException ex) {
            log.warn("No se ha podido obtener la calidad del aire para el mapa: {}", ex.getMessage());
        }

        return calidades;
    }
}