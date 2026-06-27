# Quickstart: Consultar Disponibilidad de Turnos

**Feature**: 001-consultar-disponibilidad-turnos
**Date**: 2026-06-27

---

## Prerequisites

- Java 25+ installed (`java --version`)
- Gradle wrapper available (`./gradlew --version`)
- Service running locally on port 8080

---

## 1. Build & Run

```bash
# From project root
./gradlew clean build

# Run the service
./gradlew bootRun
```

Service starts at `http://localhost:8080`.

---

## 2. Seed Test Data (H2 Console)

Access the H2 console at `http://localhost:8080/h2-console`:
- JDBC URL: `jdbc:h2:mem:testdb`
- User: `sa` / Password: (empty)

```sql
INSERT INTO franja_horaria (id, fecha, hora_inicio, hora_fin, estado) VALUES
  (RANDOM_UUID(), '2026-06-27', '09:00', '09:30', 'DISPONIBLE'),
  (RANDOM_UUID(), '2026-06-27', '09:30', '10:00', 'OCUPADA'),
  (RANDOM_UUID(), '2026-06-28', '10:00', '10:30', 'DISPONIBLE');
```

---

## 3. Validate Acceptance Scenarios

### Scenario 1 — Ver grilla con franjas de 7 días

```bash
curl -s "http://localhost:8080/api/v1/disponibilidad" | jq .
```

**Expected response (200)**:
```json
{
  "fechaDesde": "<today>",
  "fechaHasta": "<today+7>",
  "franjas": [
    {
      "id": "...",
      "fecha": "2026-06-27",
      "horaInicio": "09:00",
      "horaFin": "09:30",
      "estado": "DISPONIBLE"
    },
    ...
  ],
  "mensaje": null
}
```

Verification checklist:
- [ ] Status code is `200`
- [ ] `franjas` contains entries for dates within the next 7 days
- [ ] Each franja includes `fecha`, `horaInicio`, `horaFin`, `estado`
- [ ] `mensaje` is `null`

---

### Scenario 2 — Sin franjas disponibles

Query a date range with no data:

```bash
curl -s "http://localhost:8080/api/v1/disponibilidad?fechaDesde=2030-01-01&fechaHasta=2030-01-07" | jq .
```

**Expected response (200)**:
```json
{
  "fechaDesde": "2030-01-01",
  "fechaHasta": "2030-01-07",
  "franjas": [],
  "mensaje": "No hay turnos disponibles en el rango solicitado. Por favor amplíe el rango de fechas."
}
```

Verification checklist:
- [ ] Status code is `200`
- [ ] `franjas` is an empty array `[]`
- [ ] `mensaje` is non-null and explains the situation

---

### Scenario 3 — Acceso sin autenticación

```bash
curl -s -o /dev/null -w "%{http_code}" \
  "http://localhost:8080/api/v1/disponibilidad"
```

**Expected**: `200` (not `401` or `403`).

---

### Scenario 4 — Rango de fechas personalizado

```bash
curl -s "http://localhost:8080/api/v1/disponibilidad?fechaDesde=2026-06-27&fechaHasta=2026-06-28" | jq .
```

**Expected**: Only franjas within `2026-06-27` to `2026-06-28` are returned.

---

### Scenario 5 — Parámetro inválido

```bash
curl -s -w "\nHTTP %{http_code}" \
  "http://localhost:8080/api/v1/disponibilidad?fechaDesde=not-a-date"
```

**Expected**: `400` with `application/problem+json` body.

---

## 4. Run Tests

```bash
# All tests (unit + integration + functional)
./gradlew test

# Coverage report (opens in browser)
./gradlew jacocoTestReport
open build/reports/jacoco/test/html/index.html

# Coverage gate (fails build if < 80%)
./gradlew jacocoTestCoverageVerification
```

**Expected**: All tests green, global instruction coverage ≥ 80%.

---

## 5. Validate OpenAPI Contract

```bash
# Confirm generated sources exist after build
ls build/generated/openapi/src/main/java/com/mikels/citasaludservice/adapter/in/rest/generated/
```

Expected files: `DisponibilidadApi.java`, model DTOs matching `contracts/disponibilidad-api.yaml`.

---

## References

- OpenAPI contract: `specs/001-consultar-disponibilidad-turnos/contracts/disponibilidad-api.yaml`
- Data model: `specs/001-consultar-disponibilidad-turnos/data-model.md`
- Constitution: `.specify/memory/constitution.md`
