package com.mikels.citasaludservice.adapter.out.persistence;

import com.mikels.citasaludservice.domain.model.FranjaHoraria;
import com.mikels.citasaludservice.domain.repository.FranjaHorariaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public class FranjaHorariaRepositoryAdapter implements FranjaHorariaRepository {

    private final FranjaHorariaJpaRepository jpaRepository;

    public FranjaHorariaRepositoryAdapter(FranjaHorariaJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<FranjaHoraria> findByFechaBetween(LocalDate fechaDesde, LocalDate fechaHasta) {
        return jpaRepository.findByFechaBetween(fechaDesde, fechaHasta)
                .stream()
                .map(FranjaHorariaEntityMapper::toDomain)
                .toList();
    }
}
