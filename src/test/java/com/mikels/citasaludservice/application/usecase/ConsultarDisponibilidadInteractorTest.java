package com.mikels.citasaludservice.application.usecase;

import com.mikels.citasaludservice.domain.model.Disponibilidad;
import com.mikels.citasaludservice.domain.model.EstadoFranja;
import com.mikels.citasaludservice.domain.model.FranjaHoraria;
import com.mikels.citasaludservice.domain.repository.FranjaHorariaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultarDisponibilidadInteractorTest {

    @Mock
    private FranjaHorariaRepository repository;

    @InjectMocks
    private ConsultarDisponibilidadInteractor interactor;

    @Test
    void should_return_disponibilidad_with_franjas_when_repository_returns_data() {
        // Given
        LocalDate hoy = LocalDate.now();
        LocalDate fin = hoy.plusDays(7);
        FranjaHoraria franja = new FranjaHoraria(
                UUID.randomUUID(), hoy.plusDays(1),
                LocalTime.of(9, 0), LocalTime.of(9, 30), EstadoFranja.DISPONIBLE);
        when(repository.findByFechaBetween(hoy, fin)).thenReturn(List.of(franja));

        // When
        Disponibilidad result = interactor.consultar(null, null);

        // Then
        assertThat(result.franjas()).hasSize(1);
        assertThat(result.franjas().get(0)).isEqualTo(franja);
        assertThat(result.mensaje()).isNull();
        assertThat(result.fechaDesde()).isEqualTo(hoy);
        assertThat(result.fechaHasta()).isEqualTo(fin);
    }

    @Test
    void should_return_empty_disponibilidad_with_message_when_repository_returns_no_franjas() {
        // Given
        when(repository.findByFechaBetween(any(), any())).thenReturn(Collections.emptyList());

        // When
        Disponibilidad result = interactor.consultar(null, null);

        // Then
        assertThat(result.franjas()).isEmpty();
        assertThat(result.mensaje())
                .isNotNull()
                .isNotBlank()
                .contains("disponibles");
    }

    @Test
    void should_use_default_7_day_range_when_dates_are_null() {
        // Given
        LocalDate hoy = LocalDate.now();
        LocalDate fin = hoy.plusDays(7);
        when(repository.findByFechaBetween(hoy, fin)).thenReturn(Collections.emptyList());

        // When
        interactor.consultar(null, null);

        // Then
        verify(repository).findByFechaBetween(hoy, fin);
    }
}
