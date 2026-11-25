package com.ipartek.contaminacion.model;

public class Medicion {

    private String contaminante;
    private Double valor;
    private String unidad;
    private String calidadAire;

    public Medicion() {
    }

    public Medicion(String contaminante, Double valor, String unidad, String calidadAire) {
        this.contaminante = contaminante;
        this.valor = valor;
        this.unidad = unidad;
        this.calidadAire = calidadAire;
    }

    public String getCalidadAire() {
        return calidadAire;
    }

    public void setCalidadAire(String calidadAire) {
        this.calidadAire = calidadAire;
    }

    public String getContaminante() {
        return contaminante;
    }

    public void setContaminante(String contaminante) {
        this.contaminante = contaminante;
    }

    public Double getValor() {
        return valor;
    }

    public void setValor(Double valor) {
        this.valor = valor;
    }

    public String getUnidad() {
        return unidad;
    }

    public void setUnidad(String unidad) {
        this.unidad = unidad;
    }
}