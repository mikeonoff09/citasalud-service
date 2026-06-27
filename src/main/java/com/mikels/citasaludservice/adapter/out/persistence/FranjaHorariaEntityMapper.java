package com.mikels.citasaludservice.adapter.out.persistence;

import com.mikels.citasaludservice.domain.model.FranjaHoraria;

class FranjaHorariaEntityMapper {

    private FranjaHorariaEntityMapper() {}

    static FranjaHoraria toDomain(FranjaHorariaJpaEntity entity) {
        return new FranjaHoraria(
                entity.getId(),
                entity.getFecha(),
                entity.getHoraInicio(),
                entity.getHoraFin(),
                entity.getEstado());
    }

    static FranjaHorariaJpaEntity toEntity(FranjaHoraria domain) {
        FranjaHorariaJpaEntity entity = new FranjaHorariaJpaEntity();
        entity.setId(domain.id());
        entity.setFecha(domain.fecha());
        entity.setHoraInicio(domain.horaInicio());
        entity.setHoraFin(domain.horaFin());
        entity.setEstado(domain.estado());
        return entity;
    }
}
