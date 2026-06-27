package com.mikels.citasaludservice.adapter.out.persistence;

import com.mikels.citasaludservice.domain.model.EstadoFranja;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "franja_horaria")
class FranjaHorariaJpaEntity {

    @Id
    private UUID id;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoFranja estado;

    UUID getId() { return id; }
    void setId(UUID id) { this.id = id; }

    LocalDate getFecha() { return fecha; }
    void setFecha(LocalDate fecha) { this.fecha = fecha; }

    LocalTime getHoraInicio() { return horaInicio; }
    void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }

    LocalTime getHoraFin() { return horaFin; }
    void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }

    EstadoFranja getEstado() { return estado; }
    void setEstado(EstadoFranja estado) { this.estado = estado; }
}
