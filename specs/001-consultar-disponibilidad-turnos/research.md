# Research: Consultar Disponibilidad de Turnos

**Feature**: 001-consultar-disponibilidad-turnos
**Date**: 2026-06-27

---

## Tech Stack (resolved from existing project)

**Decision**: Java 25 + Spring Boot 4.1.0 + Gradle + H2 + Spring Data JPA + Lombok.
**Rationale**: Already established in `build.gradle`; no change required.
**Alternatives considered**: N/A — existing project, not greenfield choice.

---

## Build File Corrections Needed

**Decision**: Several dependency names in `build.gradle` are non-standard.
**Rationale**: Standard Spring Boot 4.x starter names differ from what was generated.
**Known corrections required (task for Phase 2)**:
- `spring-boot-h2console` → remove (H2 console enabled via `application.yaml`).
- `spring-boot-starter-webmvc` → `spring-boot-starter-web`.
- `spring-boot-starter-data-jpa-test` + `spring-boot-starter-webmvc-test`
  → both replaced by `spring-boot-starter-test`.
- Testcontainers dependency must be added for integration tests.

---

## OpenAPI Generator — Gradle Plugin

**Decision**: Use `org.openapi.generator` Gradle plugin (v7.x) with `spring` generator
and `interfaceOnly=true` + `useSpringBoot3=false` (Spring Boot 4/Jakarta).
**Rationale**: The constitution mandates API-first with `openapi-generator`; the project
uses Gradle, not Maven. The Gradle plugin is the direct equivalent.
**Alternatives considered**: Manually writing controllers — rejected; violates constitution
Principle IV.

Gradle plugin config (to be added to `build.gradle`):

```groovy
plugins {
    id 'org.openapi.generator' version '7.6.0'
}

openApiGenerate {
    generatorName   = "spring"
    inputSpec       = "$projectDir/src/main/resources/openapi/disponibilidad-api.yaml"
    outputDir       = "$buildDir/generated/openapi"
    apiPackage      = "com.mikels.citasaludservice.adapter.in.rest.generated"
    modelPackage    = "com.mikels.citasaludservice.adapter.in.rest.generated.model"
    configOptions   = [
        interfaceOnly       : "true",
        useSpringBoot3      : "false",   // Spring Boot 4 uses Jakarta EE natively
        useTags             : "true",
        dateLibrary         : "java8"
    ]
}

compileJava.dependsOn tasks.openApiGenerate
sourceSets.main.java.srcDirs += "$buildDir/generated/openapi/src/main/java"
```

---

## JaCoCo — Gradle Configuration

**Decision**: Use Gradle `jacoco` plugin; configure `jacocoTestCoverageVerification` to
fail build below 80% global instruction coverage. Exclude generated OpenAPI sources.
**Rationale**: Constitution Principle V mandates JaCoCo with build-failing gates.

```groovy
plugins {
    id 'jacoco'
}

jacoco {
    toolVersion = '0.8.12'
}

jacocoTestReport {
    dependsOn test
    reports {
        xml.required  = true
        html.required = true
    }
    afterEvaluate {
        classDirectories.setFrom(files(classDirectories.files.collect {
            fileTree(dir: it, excludes: [
                '**/adapter/in/rest/generated/**',
                '**/CitasaludServiceApplication.class'
            ])
        }))
    }
}

jacocoTestCoverageVerification {
    dependsOn jacocoTestReport
    violationRules {
        rule {
            limit {
                counter = 'INSTRUCTION'
                value   = 'COVEREDRATIO'
                minimum = 0.80
            }
        }
    }
    afterEvaluate {
        classDirectories.setFrom(files(classDirectories.files.collect {
            fileTree(dir: it, excludes: [
                '**/adapter/in/rest/generated/**',
                '**/CitasaludServiceApplication.class'
            ])
        }))
    }
}

check.dependsOn jacocoTestCoverageVerification
```

---

## Clean Architecture Layer Split

**Decision**: 4-layer Clean Architecture per constitution:
`domain` → `application` → `adapter` → `infrastructure`.
**Rationale**: Constitution Principle I is non-negotiable.

Layer responsibilities for this feature:

| Layer | Classes |
|-------|---------|
| domain | `FranjaHoraria`, `EstadoFranja`, `Disponibilidad`, `FranjaHorariaRepository` (interface) |
| application | `ConsultarDisponibilidadUseCase` (input port interface), `ConsultarDisponibilidadInteractor` (use case impl) |
| adapter.in.rest | `DisponibilidadController` (implements generated delegate) |
| adapter.out.persistence | `FranjaHorariaJpaEntity`, `FranjaHorariaJpaRepository`, `FranjaHorariaRepositoryAdapter` |
| infrastructure | `BeanConfig` (Spring bean wiring) |

---

## BDD Test Strategy

**Decision**: Three test tiers following constitution Principle II.

| Tier | Tool | Scope |
|------|------|-------|
| Unit | JUnit 5 + Mockito | `ConsultarDisponibilidadInteractor`; naming: `should_X_when_Y` |
| Integration | Spring Boot Test + H2 | `FranjaHorariaRepositoryAdapter` + JPA |
| Functional | `@SpringBootTest(webEnvironment=RANDOM_PORT)` + MockMvc | Full HTTP stack against OpenAPI contract |

---

## Database

**Decision**: H2 in-memory for development and CI; Flyway for schema versioning.
**Rationale**: H2 already in `build.gradle`; Flyway aligns with constitution Quality
Standards (all migrations via versioned migration tool).
**Migration file**: `src/main/resources/db/migration/V1__create_franja_horaria.sql`.
