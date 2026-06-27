package com.mikels.citasaludservice.adapter.in.rest;

import com.mikels.citasaludservice.adapter.in.rest.generated.model.DisponibilidadResponse;
import com.mikels.citasaludservice.adapter.in.rest.generated.model.EstadoFranja;
import com.mikels.citasaludservice.adapter.in.rest.generated.model.FranjaHorariaDto;
import com.mikels.citasaludservice.domain.model.Disponibilidad;
import com.mikels.citasaludservice.domain.model.FranjaHoraria;

import java.util.List;

class DisponibilidadMapper {

    private DisponibilidadMapper() {}

    static DisponibilidadResponse toResponse(Disponibilidad disponibilidad) {
        DisponibilidadResponse response = new DisponibilidadResponse();
        response.setFechaDesde(disponibilidad.fechaDesde());
        response.setFechaHasta(disponibilidad.fechaHasta());
        response.setFranjas(toFranjaDtoList(disponibilidad.franjas()));
        response.setMensaje(disponibilidad.mensaje());
        return response;
    }

    private static List<FranjaHorariaDto> toFranjaDtoList(List<FranjaHoraria> franjas) {
        return franjas.stream().map(DisponibilidadMapper::toFranjaDto).toList();
    }

    private static FranjaHorariaDto toFranjaDto(FranjaHoraria franja) {
        FranjaHorariaDto dto = new FranjaHorariaDto();
        dto.setId(franja.id());
        dto.setFecha(franja.fecha());
        dto.setHoraInicio(franja.horaInicio().toString());
        dto.setHoraFin(franja.horaFin().toString());
        dto.setEstado(EstadoFranja.fromValue(franja.estado().name()));
        return dto;
    }
}
