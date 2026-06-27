package com.mikels.citasaludservice.domain.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public record Disponibilidad(
        List<FranjaHoraria> franjas,
        LocalDate fechaDesde,
        LocalDate fechaHasta,
        String mensaje) {

    public Disponibilidad {
        Objects.requireNonNull(franjas,    "franjas must not be null");
        Objects.requireNonNull(fechaDesde, "fechaDesde must not be null");
        Objects.requireNonNull(fechaHasta, "fechaHasta must not be null");
        if (franjas.isEmpty() && mensaje == null) {
            throw new IllegalArgumentException(
                "mensaje must not be null when franjas is empty");
        }
    }
}
