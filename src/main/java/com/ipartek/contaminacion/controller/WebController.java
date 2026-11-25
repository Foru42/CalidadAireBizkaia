package com.ipartek.contaminacion.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.ipartek.contaminacion.model.EstacionMedicion;
import com.ipartek.contaminacion.model.Station;
import com.ipartek.contaminacion.service.AirQualityService;

@Controller
public class WebController {

    @Autowired
    private AirQualityService airQualityService;

    @GetMapping("/")
    public String home() {
        return "redirect:/mapa";
    }

    @GetMapping("/mapa")
    public String mapa(Model model) {
        List<Station> estaciones = airQualityService.obtenerEstacionesBizkaia();
        model.addAttribute("active", "mapa");
        model.addAttribute("estaciones", estaciones);
        return "mapa";
    }

    @GetMapping("/contaminantes")
    public String contaminantes(Model model) {
        model.addAttribute("active", "contaminantes");
        return "contaminantes";
    }

    @GetMapping("/mediciones")
    public String mostrarMediciones(Model model) {
        model.addAttribute("active", "mediciones");
        model.addAttribute("estaciones", airQualityService.obtenerEstacionesBizkaia());
        model.addAttribute("mediciones", airQualityService.obtenerMedicionesActuales());

        return "mediciones";
    }
}