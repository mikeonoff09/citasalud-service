---
description: "Task list for feature: Consultar Disponibilidad de Turnos"
---

# Tasks: Consultar Disponibilidad de Turnos

**Input**: Design documents from `specs/001-consultar-disponibilidad-turnos/`

**Prerequisites**: plan.md ✅ | spec.md ✅ | research.md ✅ | data-model.md ✅ | contracts/ ✅

**Tests**: Incluidos — tres niveles BDD (unit, integration, functional) según Principio II de la constitución.

**Organization**: Una user story (US1 = P1). Setup y Foundational la desbloquean.

## Format: `[ID] [P?] [Story?] Description`

- **[P]**: Puede correr en paralelo (archivos distintos, sin dependencias)
- **[Story]**: A qué user story pertenece la tarea (US1)
- Incluir rutas exactas de archivos en las descripciones

---

## Phase 1: Setup (Build Infrastructure)

**Purpose**: Corregir `build.gradle`, agregar plugins y dependencias para que el proyecto compile
y las fases siguientes puedan ejecutarse.

- [X] T001 Corregir `build.gradle` — reemplazar starters no estándar: eliminar `spring-boot-h2console`, `spring-boot-starter-webmvc` → `spring-boot-starter-web`, `spring-boot-starter-data-jpa-test` + `spring-boot-starter-webmvc-test` → `spring-boot-starter-test`; NO agregar Testcontainers (ningún test lo usa en esta feature; YAGNI)
- [X] T002 Agregar plugin `org.openapi.generator` (v7.6.0) y tarea `openApiGenerate` en `build.gradle` apuntando a `src/main/resources/openapi/disponibilidad-api.yaml`; configurar `compileJava.dependsOn openApiGenerate` y agregar fuentes generadas a `sourceSets.main.java.srcDirs`
- [X] T003 Agregar plugin `jacoco` con tareas `jacocoTestReport` (XML + HTML) y `jacocoTestCoverageVerification` (mínimo 0.80 instruction coverage; excluir `**/adapter/in/rest/generated/**` y `**/CitasaludServiceApplication.class`) en `build.gradle`; conectar `check.dependsOn jacocoTestCoverageVerification`
- [X] T004 [P] Agregar dependencia de Flyway a `build.gradle`; crear `src/main/resources/db/migration/V1__create_franja_horaria.sql` con DDL de la tabla `franja_horaria` según `data-model.md` (columnas: `id UUID PK`, `fecha DATE`, `hora_inicio TIME`, `hora_fin TIME`, `estado VARCHAR(20)`; constraints `chk_hora_fin_after_inicio` y `chk_estado`; índice `idx_franja_horaria_fecha`)
- [X] T005 [P] Crear `src/main/resources/db/data/R__franja_horaria_seed.sql` — migration repeatable de Flyway con al menos 10 franjas usando fechas relativas H2-compatibles (ej. `DATEADD('DAY', 1, CURRENT_DATE)`, `DATEADD('DAY', 2, CURRENT_DATE)`, etc.) y horas fijas; alternar estados `DISPONIBLE` y `OCUPADA`; usar sintaxis `MERGE INTO franja_horaria ... KEY(id)` para idempotencia en re-ejecuciones; NO usar fechas hardcodeadas (quedarían obsoletas al reiniciar)
- [X] T006 [P] Copiar contrato OpenAPI a `src/main/resources/openapi/disponibilidad-api.yaml` (contenido desde `specs/001-consultar-disponibilidad-turnos/contracts/disponibilidad-api.yaml`)
- [X] T007 [P] Actualizar `src/main/resources/application.yaml` — datasource H2 en memoria (`jdbc:h2:mem:citasalud`), consola H2 habilitada, Flyway enabled con `locations: classpath:db/migration,classpath:db/data`, JPA `ddl-auto=validate`, Jackson `LocalDate`/`LocalTime` format, y `spring.jackson.time-zone: America/Bogota` (zona horaria única del consultorio; documenta la suposición EC2 del spec)

**Checkpoint**: `./gradlew openApiGenerate` exitoso; fuentes generadas en `build/generated/openapi/`; `./gradlew flywayInfo` muestra las migraciones V1 y R__seed.

---

## Phase 2: Foundational (Clean Architecture Skeleton)

**Purpose**: Estructura de 4 capas y puertos. Todos los tasks de US1 dependen de esta fase.

**⚠️ CRÍTICO**: Ningún task de user story puede comenzar hasta que esta fase esté completa.

- [X] T008 Crear enum `src/main/java/com/mikels/citasaludservice/domain/model/EstadoFranja.java` con valores `DISPONIBLE`, `OCUPADA`
- [X] T009 [P] Crear `src/main/java/com/mikels/citasaludservice/domain/model/FranjaHoraria.java` — clase Java pura (sin anotaciones JPA/Spring) con campos `UUID id`, `LocalDate fecha`, `LocalTime horaInicio`, `LocalTime horaFin`, `EstadoFranja estado`; incluir validación de negocio: `horaFin` DEBE ser estrictamente posterior a `horaInicio`
- [X] T010 [P] Crear `src/main/java/com/mikels/citasaludservice/domain/model/Disponibilidad.java` — clase/record con campos `List<FranjaHoraria> franjas`, `LocalDate fechaDesde`, `LocalDate fechaHasta`, `String mensaje`; garantizar que `mensaje` sea no-null cuando `franjas` está vacío
- [X] T011 Crear `src/main/java/com/mikels/citasaludservice/domain/repository/FranjaHorariaRepository.java` — interfaz (output port) con método `List<FranjaHoraria> findByFechaBetween(LocalDate fechaDesde, LocalDate fechaHasta)`
- [X] T012 Crear `src/main/java/com/mikels/citasaludservice/application/port/in/ConsultarDisponibilidadUseCase.java` — interfaz (input port) con método `Disponibilidad consultar(LocalDate fechaDesde, LocalDate fechaHasta)`

**Checkpoint**: `./gradlew compileJava` sin errores; ningún import JPA/Spring en paquetes `domain/` ni `application/port/`.

---

## Phase 3: User Story 1 — Ver Grilla de Disponibilidad (Priority: P1) 🎯 MVP

**Goal**: Endpoint público `GET /api/v1/disponibilidad` devuelve franjas del rango de fechas;
responde con lista vacía + mensaje cuando no hay slots; no requiere autenticación.

**Independent Test**: `curl http://localhost:8080/api/v1/disponibilidad` → 200 con array
`franjas` con datos del seed y campos `fechaDesde`/`fechaHasta` correctos.

### Tests para US1 ⚠️ Escribir PRIMERO — confirmar que FALLAN antes de implementar

- [X] T013 [P] [US1] Escribir test unitario `src/test/java/com/mikels/citasaludservice/application/usecase/ConsultarDisponibilidadInteractorTest.java` — escenarios BDD: `should_return_disponibilidad_with_franjas_when_repository_returns_data`, `should_return_empty_disponibilidad_with_message_when_repository_returns_no_franjas`, `should_use_default_7_day_range_when_dates_are_null`; usar Mockito para mockear `FranjaHorariaRepository`
- [X] T014 [P] [US1] Escribir test de integración `src/test/java/com/mikels/citasaludservice/adapter/out/persistence/FranjaHorariaRepositoryAdapterTest.java` — escenarios BDD: `should_find_franjas_within_date_range`, `should_return_empty_list_when_no_franjas_in_range`; usar `@DataJpaTest` con H2; insertar datos de prueba directamente mediante `@Sql("classpath:db/migration/V1__create_franja_horaria.sql")` + `@Sql` inline con `INSERT` de datos fijos (NO depender del seed repeatable; `@DataJpaTest` no carga migraciones repeatables de Flyway por defecto)
- [X] T015 [P] [US1] Escribir test funcional `src/test/java/com/mikels/citasaludservice/adapter/in/rest/DisponibilidadControllerIT.java` — escenarios BDD: `should_return_200_with_franjas_when_slots_exist`, `should_return_200_with_empty_franjas_and_message_when_no_slots`, `should_return_200_without_authentication`, `should_return_400_when_fechaHasta_is_before_fechaDesde`, `should_respond_within_5_seconds_for_7_day_window` (SC-001: medir `System.currentTimeMillis()` antes y después de la llamada y assertar `elapsed < 5000`); usar `@SpringBootTest(webEnvironment=RANDOM_PORT)` + `TestRestTemplate`

### Implementación de US1

- [X] T016 [US1] Crear `src/main/java/com/mikels/citasaludservice/adapter/out/persistence/FranjaHorariaJpaEntity.java` — entidad JPA mapeada a tabla `franja_horaria`; anotaciones `@Entity`, `@Table(name="franja_horaria")`; campos espejo de `data-model.md`; sin lógica de negocio
- [X] T017 [US1] Crear `src/main/java/com/mikels/citasaludservice/adapter/out/persistence/FranjaHorariaJpaRepository.java` — extiende `JpaRepository<FranjaHorariaJpaEntity, UUID>`; método derivado `List<FranjaHorariaJpaEntity> findByFechaBetween(LocalDate fechaDesde, LocalDate fechaHasta)`
- [X] T018 [US1] Crear `src/main/java/com/mikels/citasaludservice/adapter/out/persistence/FranjaHorariaEntityMapper.java` — mapea `FranjaHorariaJpaEntity` ↔ `FranjaHoraria`; sin dependencias de Spring; métodos estáticos o con constructor
- [X] T019 [US1] Crear `src/main/java/com/mikels/citasaludservice/adapter/out/persistence/FranjaHorariaRepositoryAdapter.java` — implementa `FranjaHorariaRepository` (domain port); delega en `FranjaHorariaJpaRepository`; usa `FranjaHorariaEntityMapper`; anotar con `@Repository`
- [X] T020 [US1] Crear `src/main/java/com/mikels/citasaludservice/application/usecase/ConsultarDisponibilidadInteractor.java` — implementa `ConsultarDisponibilidadUseCase`; rango por defecto = hoy → hoy + 7 días cuando los params son null; popula `mensaje` cuando `franjas` está vacío; depende únicamente de la interfaz `FranjaHorariaRepository`
- [X] T021 [US1] Crear `src/main/java/com/mikels/citasaludservice/adapter/in/rest/DisponibilidadMapper.java` — mapea `Disponibilidad` → `DisponibilidadResponse` (DTO generado); mapea `FranjaHoraria` → `FranjaHorariaDto`; sin dependencias de Spring
- [X] T022 [US1] Crear `src/main/java/com/mikels/citasaludservice/adapter/in/rest/DisponibilidadController.java` — implementa la interfaz `DisponibilidadApi` generada; delega en `ConsultarDisponibilidadUseCase`; valida `fechaHasta >= fechaDesde` (delega error 400 al `@ControllerAdvice`); usa `DisponibilidadMapper`; anotar con `@RestController`
- [X] T023 [US1] Crear `src/main/java/com/mikels/citasaludservice/adapter/in/rest/GlobalExceptionHandler.java` — `@ControllerAdvice` que devuelve respuestas RFC 7807 `ProblemDetail` para `MethodArgumentTypeMismatchException`, `ConstraintViolationException` y `Exception` genérica
- [X] T024 [US1] Crear `src/main/java/com/mikels/citasaludservice/infrastructure/config/BeanConfig.java` — `@Configuration` que conecta `ConsultarDisponibilidadInteractor` con `FranjaHorariaRepositoryAdapter` mediante inyección de dependencias

**Checkpoint**: Todos los tests de US1 pasan (`./gradlew test`); los 4 escenarios de aceptación del spec.md están cubiertos por el test funcional; `./gradlew jacocoTestCoverageVerification` pasa.

---

## Phase 4: Polish & Cross-Cutting Concerns

**Purpose**: Puertas de calidad finales y preparación para code review.

- [X] T025 [P] Verificar ausencia de violaciones de capas — buscar anotaciones JPA/Spring en paquetes `domain/` y `application/port/`; corregir cualquier hallazgo
- [X] T026 [P] Verificar `./gradlew jacocoTestCoverageVerification` pasa con ≥ 80% de instruction coverage global; revisar `build/reports/jacoco/test/html/index.html` para coverage por clase
- [X] T027 [P] Verificar que `src/main/resources/db/data/R__franja_horaria_seed.sql` usa sintaxis compatible con H2 (`MERGE INTO` o `INSERT INTO ... IF NOT EXISTS`); confirmar que `./gradlew bootRun` arranca y los datos del seed están disponibles en `http://localhost:8080/h2-console`
- [X] T028 Ejecutar `./gradlew clean build` completo; validar escenarios del `quickstart.md` contra el servicio en ejecución

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Sin dependencias — comenzar de inmediato
- **Foundational (Phase 2)**: Depende de Phase 1 (build debe compilar)
- **User Story 1 (Phase 3)**: Depende de Phase 2 (modelo de dominio y puertos deben existir)
  - Tests T013–T015 DEBEN escribirse y FALLAR antes de T016+
  - T016–T018 (persistencia) pueden correr en paralelo tras Foundational
  - T019 (use case) depende de T011 (output port) de Foundational
  - T020–T021 (mapper + controller) dependen de T019
  - T022–T024 pueden correr en paralelo con T021 una vez T019 esté listo
- **Polish (Phase 4)**: Depende de todos los tasks de Phase 3 completos

### Dentro de User Story 1

```
Foundational completo
    ↓
[T013] [T014] [T015]   ← tests en paralelo (deben FALLAR primero)
    ↓
[T016] [T017] [T018]   ← capa de persistencia en paralelo
    ↓
[T019]                 ← repository adapter (depende de T016 + T017 + T018)
    ↓
[T020]                 ← use case interactor (depende de T019 + T011)
    ↓
[T021] [T023] [T024]   ← mapper + exception handler + config en paralelo
    ↓
[T022]                 ← controller (depende de T020 + T021)
```

### Oportunidades de Paralelismo

```bash
# Phase 1 tasks paralelizables:
T004  # Flyway migration DDL
T005  # Flyway seed data
T006  # Copiar contrato OpenAPI
T007  # Actualizar application.yaml

# Phase 2 tasks paralelizables (tras T008):
T009  # FranjaHoraria entity
T010  # Disponibilidad aggregate

# Phase 3 tests (todos en paralelo, escribir primero):
T013  # Unit test
T014  # Integration test
T015  # Functional test

# Phase 3 persistencia (paralelos tras Foundational):
T016  # JPA entity
T017  # Spring Data repository
T018  # Entity mapper
```

---

## Implementation Strategy

### MVP (User Story 1 — entrega completa)

1. Completar Phase 1: Setup → build compila y `openApiGenerate` exitoso
2. Completar Phase 2: Foundational → estructura limpia de 4 capas
3. Escribir tests T013–T015 → confirmar que FALLAN
4. Implementar T016–T024 → tests pasan
5. **STOP & VALIDATE**: `./gradlew clean build`; verificar escenarios de `quickstart.md`
6. Deploy / demo

Esta feature tiene una sola user story → MVP = entrega completa.

---

## Notes

- `[P]` = archivos distintos, sin dependencias dentro de la fase
- `[US1]` mapea cada task a User Story 1 para trazabilidad
- Los tests DEBEN ser escritos y confirmados fallidos antes de implementar (constitución Principio II)
- Las fuentes generadas en `build/generated/` NO deben commitearse (agregar a `.gitignore` si no está)
- `R__franja_horaria_seed.sql` usa prefijo `R__` (Flyway repeatable) para re-ejecutarse en cada arranque en dev/CI; desactivar en producción con Spring profile
- Commits con formato Conventional Commits después de cada grupo lógico
- Ejecutar `./gradlew jacocoTestCoverageVerification` tras cada nueva clase de test
