package com.ipartek.contaminacion.service;

import java.util.List;
import java.util.Map;

import com.ipartek.contaminacion.model.EstacionMedicion;
import com.ipartek.contaminacion.model.Station;

public interface AirQualityService {

    List<Station> obtenerEstaciones(String countyId);

    List<EstacionMedicion> obtenerMedicionesActuales(String countyId);

    Map<String, String> calidadPorNombreDeEstacion(String countyId);
}