# citasalud-service

REST service that exposes appointment slot availability for a medical practice, allowing
patients to check available time slots without calling by phone.

## Overview

**Stack**: Java 21 · Spring Boot 4.1.0 · Spring Data JPA · H2 (in-memory) · OpenAPI Generator · JaCoCo

**Architecture**: Clean Architecture — domain → application → adapter → infrastructure

**Base URL**: `http://localhost:8080/api/v1`

---

## Endpoint

### `GET /disponibilidad`

Returns the available appointment slots for a date range (defaults to the next 7 days).
No authentication required.

**Query parameters**

| Parameter    | Type   | Required | Description                          |
|-------------|--------|----------|--------------------------------------|
| `fechaDesde` | date   | No       | Start date (ISO 8601, e.g. `2026-06-27`). Defaults to today. |
| `fechaHasta` | date   | No       | End date (ISO 8601). Defaults to today + 7 days. |

**Response (200)**

```json
{
  "fechaDesde": "2026-06-27",
  "fechaHasta": "2026-07-04",
  "franjas": [
    {
      "id": "uuid",
      "fecha": "2026-06-27",
      "horaInicio": "09:00",
      "horaFin": "09:30",
      "estado": "LIBRE"
    }
  ],
  "mensaje": null
}
```

When no slots are found, `franjas` is empty and `mensaje` explains how to broaden the search.

---

## Running locally

```bash
./gradlew bootRun
```

Service starts at `http://localhost:8080`.  
H2 console available at `http://localhost:8080/api/v1/h2-console` (JDBC URL: `jdbc:h2:mem:citasalud`, user: `sa`, no password).

---

## Tests & coverage

```bash
# Run all tests
./gradlew test

# Coverage report (must be >= 80%)
./gradlew jacocoTestCoverageVerification

# Open HTML report
open build/reports/jacoco/test/html/index.html
```

Test tiers:
- **Unit** — `ConsultarDisponibilidadInteractorTest`, `FranjaHorariaRepositoryAdapterTest`
- **Integration** — `DisponibilidadControllerIT` (full Spring context + H2)
- **Smoke** — `CitasaludServiceApplicationTests`

---

## Project structure

```
src/main/java/com/mikels/citasaludservice/
├── domain/               # Entities, enums, repository output port
├── application/          # Use case port (in) + interactor
├── adapter/
│   ├── in/rest/          # Controller (implements generated OpenAPI interface), mapper, exception handler
│   └── out/persistence/  # JPA entity, Spring Data repository, adapter, mapper
└── infrastructure/       # Spring bean wiring

src/main/resources/
├── openapi/              # disponibilidad-api.yaml (source of truth)
├── schema.sql            # DDL — franja_horaria table
└── data.sql              # Seed data for dev/CI

specs/001-consultar-disponibilidad-turnos/
├── spec.md               # Feature specification and acceptance scenarios
├── plan.md               # Implementation plan and architecture decisions
├── quickstart.md         # Step-by-step validation guide
└── contracts/            # OpenAPI contract (mirrored in src/main/resources/openapi)
```

---

## Feature: Consultar Disponibilidad de Turnos (S-1.1)

Allows a patient to view the doctor's available time slots on a web screen without
needing to call. Key constraints:

- No login or personal data required
- Single timezone (consultorio local time, `America/Bogota`)
- Single doctor scope for MVP
- Default window of 7 days, extendable via query params
