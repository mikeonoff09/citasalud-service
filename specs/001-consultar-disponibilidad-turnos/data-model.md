# Data Model: Consultar Disponibilidad de Turnos

**Feature**: 001-consultar-disponibilidad-turnos
**Date**: 2026-06-27

---

## Domain Entities

### EstadoFranja (Enum)

Representa el estado de una franja horaria.

| Value | Description |
|-------|-------------|
| `DISPONIBLE` | La franja está libre para ser reservada |
| `OCUPADA` | La franja ya tiene un turno asignado |

---

### FranjaHoraria (Domain Entity)

Representa un slot de tiempo ofrecido por el médico.

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| `id` | `UUID` | NOT NULL, PK | Identificador único de la franja |
| `fecha` | `LocalDate` | NOT NULL | Fecha de la franja (ISO 8601) |
| `horaInicio` | `LocalTime` | NOT NULL | Hora de inicio de la franja |
| `horaFin` | `LocalTime` | NOT NULL | Hora de fin; MUST be > horaInicio |
| `estado` | `EstadoFranja` | NOT NULL, default DISPONIBLE | Estado actual de la franja |

**Business rules**:
- `horaFin` MUST be strictly after `horaInicio`.
- Two franjas for the same fecha MUST NOT overlap (`horaInicio`/`horaFin` ranges are exclusive).
- Once created, `fecha`, `horaInicio`, and `horaFin` are immutable (state transitions only).

---

### Disponibilidad (Aggregate / Query Result)

Resultado devuelto por el caso de uso. Encapsula el rango consultado y la lista de franjas.

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| `franjas` | `List<FranjaHoraria>` | NOT NULL, may be empty | Franjas en el rango solicitado |
| `fechaDesde` | `LocalDate` | NOT NULL | Inicio del rango consultado |
| `fechaHasta` | `LocalDate` | NOT NULL | Fin del rango consultado |
| `mensaje` | `String` | Nullable | Mensaje informativo cuando `franjas` está vacío |

**Business rules**:
- If `franjas` is empty, `mensaje` MUST be set to a human-readable explanation.
- `fechaHasta` MUST be ≥ `fechaDesde`.

---

## Persistence Mapping

`FranjaHorariaJpaEntity` maps to the `franja_horaria` table (H2 / future RDBMS).

| Column | SQL Type | Maps to domain field |
|--------|----------|----------------------|
| `id` | `UUID` PK | `FranjaHoraria.id` |
| `fecha` | `DATE` NOT NULL | `FranjaHoraria.fecha` |
| `hora_inicio` | `TIME` NOT NULL | `FranjaHoraria.horaInicio` |
| `hora_fin` | `TIME` NOT NULL | `FranjaHoraria.horaFin` |
| `estado` | `VARCHAR(20)` NOT NULL | `FranjaHoraria.estado` |

`FranjaHorariaJpaEntity` MUST NOT be exposed outside the `adapter.out.persistence` package.
A dedicated mapper converts between `FranjaHorariaJpaEntity` and `FranjaHoraria`.

---

## Flyway Migration

**File**: `src/main/resources/db/migration/V1__create_franja_horaria.sql`

```sql
CREATE TABLE franja_horaria (
    id          UUID         NOT NULL DEFAULT RANDOM_UUID(),
    fecha       DATE         NOT NULL,
    hora_inicio TIME         NOT NULL,
    hora_fin    TIME         NOT NULL,
    estado      VARCHAR(20)  NOT NULL DEFAULT 'DISPONIBLE',
    CONSTRAINT pk_franja_horaria PRIMARY KEY (id),
    CONSTRAINT chk_hora_fin_after_inicio CHECK (hora_fin > hora_inicio),
    CONSTRAINT chk_estado CHECK (estado IN ('DISPONIBLE', 'OCUPADA'))
);

CREATE INDEX idx_franja_horaria_fecha ON franja_horaria (fecha);
```

---

## Output Port (Repository Interface)

Defined in the **domain layer** to enforce the Dependency Inversion principle.

```java
// package com.mikels.citasaludservice.domain.repository
public interface FranjaHorariaRepository {
    List<FranjaHoraria> findByFechaBetween(LocalDate fechaDesde, LocalDate fechaHasta);
}
```

The implementation (`FranjaHorariaRepositoryAdapter`) lives in `adapter.out.persistence`
and depends on `FranjaHorariaJpaRepository` (Spring Data interface).
