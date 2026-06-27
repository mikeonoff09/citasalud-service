package com.mikels.citasaludservice.adapter.out.persistence;

import com.mikels.citasaludservice.domain.model.EstadoFranja;
import com.mikels.citasaludservice.domain.model.FranjaHoraria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class FranjaHorariaRepositoryAdapterTest {

    @Autowired
    private FranjaHorariaJpaRepository jpaRepository;

    @Autowired
    private FranjaHorariaRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        jpaRepository.deleteAll();

        LocalDate hoy = LocalDate.now();

        FranjaHorariaJpaEntity e1 = new FranjaHorariaJpaEntity();
        e1.setId(UUID.randomUUID());
        e1.setFecha(hoy.plusDays(1));
        e1.setHoraInicio(LocalTime.of(9, 0));
        e1.setHoraFin(LocalTime.of(9, 30));
        e1.setEstado(EstadoFranja.DISPONIBLE);

        FranjaHorariaJpaEntity e2 = new FranjaHorariaJpaEntity();
        e2.setId(UUID.randomUUID());
        e2.setFecha(hoy.plusDays(2));
        e2.setHoraInicio(LocalTime.of(10, 0));
        e2.setHoraFin(LocalTime.of(10, 30));
        e2.setEstado(EstadoFranja.OCUPADA);

        jpaRepository.saveAll(List.of(e1, e2));
    }

    @Test
    void should_find_franjas_within_date_range() {
        // Given
        LocalDate from = LocalDate.now().plusDays(1);
        LocalDate to   = LocalDate.now().plusDays(3);

        // When
        List<FranjaHoraria> result = adapter.findByFechaBetween(from, to);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(f -> !f.fecha().isBefore(from) && !f.fecha().isAfter(to));
    }

    @Test
    void should_return_empty_list_when_no_franjas_in_range() {
        // Given
        LocalDate from = LocalDate.of(2030, 1, 1);
        LocalDate to   = LocalDate.of(2030, 1, 7);

        // When
        List<FranjaHoraria> result = adapter.findByFechaBetween(from, to);

        // Then
        assertThat(result).isEmpty();
    }
}
