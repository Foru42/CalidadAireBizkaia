package com.ipartek.contaminacion.service;

import java.util.List;

import com.ipartek.contaminacion.model.EstacionMedicion;
import com.ipartek.contaminacion.model.Station;

public interface AirQualityService {

    List<Station> obtenerEstacionesBizkaia();

    List<EstacionMedicion> obtenerMedicionesActuales();
}