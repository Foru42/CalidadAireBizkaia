package com.ipartek.contaminacion.model;

import java.util.ArrayList;
import java.util.List;

public class EstacionMedicion {

    private String municipio;
    private String estacion;
    private String calidadAire;
    private List<Medicion> mediciones = new ArrayList<>();

    public EstacionMedicion() {
    }

    public EstacionMedicion(String municipio, String estacion, String calidadAire, List<Medicion> mediciones) {
        this.municipio = municipio;
        this.estacion = estacion;
        this.mediciones = mediciones;
        this.calidadAire = calidadAire;
    }

    public String getCalidadAire() {
        return calidadAire;
    }

    public void setCalidadAire(String calidadAire) {
        this.calidadAire = calidadAire;
    }

    public String getMunicipio() {
        return municipio;
    }

    public void setMunicipio(String municipio) {
        this.municipio = municipio;
    }

    public String getEstacion() {
        return estacion;
    }

    public void setEstacion(String estacion) {
        this.estacion = estacion;
    }

    public List<Medicion> getMediciones() {
        return mediciones;
    }

    public void setMediciones(List<Medicion> mediciones) {
        this.mediciones = mediciones;
    }
}