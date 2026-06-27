package com.mikels.citasaludservice.application.port.in;

import com.mikels.citasaludservice.domain.model.Disponibilidad;

import java.time.LocalDate;

public interface ConsultarDisponibilidadUseCase {

    Disponibilidad consultar(LocalDate fechaDesde, LocalDate fechaHasta);
}
