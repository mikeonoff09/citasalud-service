# Implementation Plan: Consultar Disponibilidad de Turnos

**Branch**: `001-consultar-disponibilidad-turnos` | **Date**: 2026-06-27 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/001-consultar-disponibilidad-turnos/spec.md`

## Summary

Implement a public (unauthenticated) REST endpoint `GET /api/v1/disponibilidad` that returns
the available appointment slots for the next 7 days (or a custom date range). Built with
Clean Architecture (domain → application → adapter → infrastructure), API-first via the
OpenAPI 3.x contract at `contracts/disponibilidad-api.yaml`, and BDD test coverage
(unit + integration + functional) enforced by JaCoCo ≥ 80%.

## Technical Context

**Language/Version**: Java 25

**Primary Dependencies**: Spring Boot 4.1.0, Spring Data JPA, Lombok, openapi-generator
Gradle plugin (v7.6.0), Flyway, JaCoCo (0.8.12), JUnit 5, Mockito, Testcontainers (H2)

**Storage**: H2 in-memory (dev/CI); schema managed by Flyway

**Testing**: JUnit 5 + Mockito (unit), Spring Boot Test + H2 (integration), MockMvc /
`@SpringBootTest` (functional)

**Target Platform**: Linux/macOS server (Spring Boot embedded Tomcat)

**Project Type**: REST web service

**Performance Goals**: Response time < 500 ms p95 for a 7-day window (small dataset)

**Constraints**: No authentication required on this endpoint; single timezone; single doctor
scope for MVP

**Scale/Scope**: Single consultorio, up to ~100 franjas per 7-day window

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Gate | Status |
|-----------|------|--------|
| I. Clean Architecture | 4-layer package split; no domain→infra imports | ✅ PASS — package structure defined in data-model.md |
| II. BDD Testing | Unit + integration + functional tiers; `should_X_when_Y` naming | ✅ PASS — three tiers planned in research.md |
| III. SOLID / YAGNI / DRY | Single-responsibility use case; no speculative code | ✅ PASS — one use case, one endpoint |
| IV. API First / OpenAPI | Contract written before controller; `interfaceOnly=true` | ✅ PASS — `contracts/disponibilidad-api.yaml` created first |
| V. JaCoCo ≥ 80% | Build fails below threshold; generated code excluded | ✅ PASS — Gradle JaCoCo config defined in research.md |

**Post-design re-check**: All gates still pass after Phase 1 design.

## Project Structure

### Documentation (this feature)

```text
specs/001-consultar-disponibilidad-turnos/
├── plan.md              # This file
├── spec.md              # Feature specification
├── research.md          # Phase 0 research decisions
├── data-model.md        # Entities, persistence mapping, output port
├── quickstart.md        # Runnable validation guide
├── contracts/
│   └── disponibilidad-api.yaml   # OpenAPI 3.0.3 contract (source of truth)
└── tasks.md             # Phase 2 output (/speckit-tasks — NOT created here)
```

### Source Code (repository root)

```text
src/
├── main/
│   ├── java/com/mikels/citasaludservice/
│   │   ├── domain/
│   │   │   ├── model/
│   │   │   │   ├── EstadoFranja.java           # Enum: DISPONIBLE | OCUPADA
│   │   │   │   ├── FranjaHoraria.java          # Pure domain entity (no JPA)
│   │   │   │   └── Disponibilidad.java         # Query result aggregate
│   │   │   └── repository/
│   │   │       └── FranjaHorariaRepository.java  # Output port interface
│   │   ├── application/
│   │   │   ├── port/
│   │   │   │   └── in/
│   │   │   │       └── ConsultarDisponibilidadUseCase.java  # Input port
│   │   │   └── usecase/
│   │   │       └── ConsultarDisponibilidadInteractor.java   # Use case impl
│   │   ├── adapter/
│   │   │   ├── in/
│   │   │   │   └── rest/
│   │   │   │       ├── DisponibilidadController.java        # Implements generated API
│   │   │   │       └── DisponibilidadMapper.java            # Domain ↔ DTO mapper
│   │   │   └── out/
│   │   │       └── persistence/
│   │   │           ├── FranjaHorariaJpaEntity.java
│   │   │           ├── FranjaHorariaJpaRepository.java      # Spring Data interface
│   │   │           ├── FranjaHorariaRepositoryAdapter.java  # Implements domain port
│   │   │           └── FranjaHorariaEntityMapper.java       # JPA entity ↔ domain
│   │   └── infrastructure/
│   │       └── config/
│   │           └── BeanConfig.java                          # Spring bean wiring
│   └── resources/
│       ├── openapi/
│       │   └── disponibilidad-api.yaml          # OpenAPI contract (source of truth)
│       ├── db/
│       │   ├── migration/
│       │   │   └── V1__create_franja_horaria.sql  # DDL: tabla franja_horaria
│       │   └── data/
│       │       └── R__franja_horaria_seed.sql     # Datos precargados (Flyway repeatable)
│       └── application.yaml
└── test/
    └── java/com/mikels/citasaludservice/
        ├── application/usecase/
        │   └── ConsultarDisponibilidadInteractorTest.java   # Unit tests
        ├── adapter/out/persistence/
        │   └── FranjaHorariaRepositoryAdapterTest.java       # Integration tests
        └── adapter/in/rest/
            └── DisponibilidadControllerIT.java               # Functional tests
```

**Structure Decision**: Single Spring Boot project (Option 1). No frontend; the web screen
consuming this API is a separate concern outside this service's scope.

## Complexity Tracking

> No constitution violations requiring justification.
