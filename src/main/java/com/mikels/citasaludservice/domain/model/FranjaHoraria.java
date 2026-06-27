package com.mikels.citasaludservice.domain.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;
import java.util.UUID;

public record FranjaHoraria(
        UUID id,
        LocalDate fecha,
        LocalTime horaInicio,
        LocalTime horaFin,
        EstadoFranja estado) {

    public FranjaHoraria {
        Objects.requireNonNull(id,         "id must not be null");
        Objects.requireNonNull(fecha,      "fecha must not be null");
        Objects.requireNonNull(horaInicio, "horaInicio must not be null");
        Objects.requireNonNull(horaFin,    "horaFin must not be null");
        Objects.requireNonNull(estado,     "estado must not be null");
        if (!horaFin.isAfter(horaInicio)) {
            throw new IllegalArgumentException(
                "horaFin must be strictly after horaInicio");
        }
    }
}
