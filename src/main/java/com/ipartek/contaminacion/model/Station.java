package com.ipartek.contaminacion.model;

public class Station {

    private String name;
    private String municipalityId;
    private double lat;
    private double lon;

    public Station() {
    }

    public Station(String name, String municipalityId, double lat, double lon) {
        this.name = name;
        this.municipalityId = municipalityId;
        this.lat = lat;
        this.lon = lon;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMunicipalityId() {
        return municipalityId;
    }

    public void setMunicipalityId(String municipalityId) {
        this.municipalityId = municipalityId;
    }

    public double getLat() {
        return lat;
    }

    public void setLat(double lat) {
        this.lat = lat;
    }

    public double getLon() {
        return lon;
    }

    public void setLon(double lon) {
        this.lon = lon;
    }
}