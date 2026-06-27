package com.mikels.citasaludservice.adapter.in.rest;

import com.mikels.citasaludservice.adapter.in.rest.generated.DisponibilidadApi;
import com.mikels.citasaludservice.adapter.in.rest.generated.model.DisponibilidadResponse;
import com.mikels.citasaludservice.application.port.in.ConsultarDisponibilidadUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
public class DisponibilidadController implements DisponibilidadApi {

    private final ConsultarDisponibilidadUseCase useCase;

    public DisponibilidadController(ConsultarDisponibilidadUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public ResponseEntity<DisponibilidadResponse> consultarDisponibilidad(
            LocalDate fechaDesde, LocalDate fechaHasta) {
        if (fechaDesde != null && fechaHasta != null && fechaHasta.isBefore(fechaDesde)) {
            throw new IllegalArgumentException(
                    "fechaHasta debe ser posterior o igual a fechaDesde.");
        }
        var disponibilidad = useCase.consultar(fechaDesde, fechaHasta);
        return ResponseEntity.ok(DisponibilidadMapper.toResponse(disponibilidad));
    }
}
