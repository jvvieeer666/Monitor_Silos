package com.duoc.movimientos.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Subconjunto de los datos de un silo que devuelve silos-service. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SiloInfo(
        Long id,
        String identificacion,
        Double capacidadTotalKg,
        Double nivelActualKg,
        String estado
) {
}
