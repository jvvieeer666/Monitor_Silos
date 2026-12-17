package com.duoc.silos.dto;

import com.duoc.silos.model.Silo;

import java.util.List;

/** Respuesta de granja con sus silos (el formato que espera la app móvil). */
public record GranjaDto(
        Long id,
        String nombre,
        String ubicacion,
        Double latitud,
        Double longitud,
        List<Silo> silos
) {
}
