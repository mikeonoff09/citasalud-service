package com.mikels.citasaludservice.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

interface FranjaHorariaJpaRepository extends JpaRepository<FranjaHorariaJpaEntity, UUID> {

    List<FranjaHorariaJpaEntity> findByFechaBetween(LocalDate fechaDesde, LocalDate fechaHasta);
}
