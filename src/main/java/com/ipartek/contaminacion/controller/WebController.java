package com.ipartek.contaminacion.controller;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.ipartek.contaminacion.model.Station;
import com.ipartek.contaminacion.service.AirQualityService;

@Controller
public class WebController {

    private static final Logger log = LoggerFactory.getLogger(WebController.class);

    private final AirQualityService airQualityService;

    public WebController(AirQualityService airQualityService) {
        this.airQualityService = airQualityService;
    }

    @GetMapping("/mapa")
    public String mapa(@RequestParam(name = "provincia", defaultValue = "48") String provincia, Model model) {

        Map<String, String> provincias = Map.of(
                "01", "Álava",
                "48", "Bizkaia",
                "20", "Gipuzkoa");

        if (!provincias.containsKey(provincia)) {
            provincia = "48";
        }

        List<Station> estaciones = airQualityService.obtenerEstaciones(provincia);

        model.addAttribute("active", "mapa");
        model.addAttribute("estaciones", estaciones);
        model.addAttribute("calidades", airQualityService.calidadPorNombreDeEstacion(provincia));
        model.addAttribute("provincias", provincias);
        model.addAttribute("provinciaSeleccionada", provincia);
        model.addAttribute("nombreProvincia", provincias.get(provincia));

        return "mapa";
    }

    @GetMapping("/contaminantes")
    public String contaminantes(Model model) {
        model.addAttribute("active", "contaminantes");
        return "contaminantes";
    }

    @GetMapping("/mediciones")
    public String mostrarMediciones(@RequestParam(name = "provincia", defaultValue = "48") String provincia,
            Model model) {

        Map<String, String> provincias = Map.of(
                "01", "Álava",
                "48", "Bizkaia",
                "20", "Gipuzkoa");

        if (!provincias.containsKey(provincia)) {
            provincia = "48";
        }

        model.addAttribute("active", "mediciones");
        model.addAttribute("estaciones", airQualityService.obtenerEstaciones(provincia));
        model.addAttribute("mediciones", airQualityService.obtenerMedicionesActuales(provincia));

        return "mediciones";
    }

}
