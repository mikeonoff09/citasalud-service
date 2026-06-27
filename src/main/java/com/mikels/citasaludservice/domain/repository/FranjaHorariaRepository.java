package com.mikels.citasaludservice.domain.repository;

import com.mikels.citasaludservice.domain.model.FranjaHoraria;

import java.time.LocalDate;
import java.util.List;

public interface FranjaHorariaRepository {

    List<FranjaHoraria> findByFechaBetween(LocalDate fechaDesde, LocalDate fechaHasta);
}
