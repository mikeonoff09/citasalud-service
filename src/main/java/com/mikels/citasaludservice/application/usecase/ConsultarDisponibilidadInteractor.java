package com.mikels.citasaludservice.application.usecase;

import com.mikels.citasaludservice.application.port.in.ConsultarDisponibilidadUseCase;
import com.mikels.citasaludservice.domain.model.Disponibilidad;
import com.mikels.citasaludservice.domain.model.FranjaHoraria;
import com.mikels.citasaludservice.domain.repository.FranjaHorariaRepository;

import java.time.LocalDate;
import java.util.List;

public class ConsultarDisponibilidadInteractor implements ConsultarDisponibilidadUseCase {

    private final FranjaHorariaRepository repository;

    public ConsultarDisponibilidadInteractor(FranjaHorariaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Disponibilidad consultar(LocalDate fechaDesde, LocalDate fechaHasta) {
        LocalDate desde = fechaDesde != null ? fechaDesde : LocalDate.now();
        LocalDate hasta = fechaHasta != null ? fechaHasta : desde.plusDays(7);

        List<FranjaHoraria> franjas = repository.findByFechaBetween(desde, hasta);

        String mensaje = franjas.isEmpty()
                ? "No hay turnos disponibles en el rango solicitado. Por favor amplíe el rango de fechas."
                : null;

        return new Disponibilidad(franjas, desde, hasta, mensaje);
    }
}
