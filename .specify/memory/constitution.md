<!--
SYNC IMPACT REPORT
==================
Version change: [TEMPLATE] → 1.0.0
Modified principles: N/A (initial population from template)
Added sections:
  - I. Clean Architecture (Robert C. Martin)
  - II. BDD Testing
  - III. Programming Best Practices (SOLID, YAGNI, DRY)
  - IV. API First with OpenAPI
  - V. Coverage & Quality Gates
  - Quality Standards (section 2)
  - Development Workflow (section 3)
  - Governance
Templates reviewed:
  - .specify/templates/plan-template.md ✅ (Constitution Check section aligned)
  - .specify/templates/spec-template.md ✅ (BDD Acceptance Scenarios already present)
  - .specify/templates/tasks-template.md ✅ (test-first approach aligned)
Deferred TODOs:
  - RATIFICATION_DATE: set to project start date 2026-06-27 (today, first version)
-->

# CitaSalud Service Constitution

## Core Principles

### I. Clean Architecture (Robert C. Martin)

The codebase MUST be structured following Clean Architecture layers. Dependencies MUST point
inward: Frameworks & Drivers → Interface Adapters → Application Use Cases → Domain Entities.

- **Domain layer**: Pure Java entities and business rules. MUST NOT depend on any framework,
  database, or delivery mechanism.
- **Application layer**: Use cases (interactors). Orchestrates domain objects. MUST NOT import
  Spring, JPA, or any infrastructure concern directly.
- **Interface Adapters layer**: Controllers, presenters, gateways. Converts data between use
  cases and external formats. MAY depend on Spring MVC / REST.
- **Infrastructure layer**: Database implementations, external API clients, Spring Boot
  configuration. All framework-specific code lives here.

Cross-layer violations (e.g., a domain entity importing a JPA annotation) MUST be rejected
at code review and MUST fail a static-analysis gate when tooling is available.

Suggested package structure:
```
com.mikels.citasaludservice
├── domain          # Entities, value objects, domain services, repository interfaces
├── application     # Use cases, input/output ports (DTOs)
├── adapter
│   ├── in          # REST controllers (generated stubs land here)
│   └── out         # JPA repositories, external HTTP clients
└── infrastructure  # Spring Boot config, bean wiring, persistence config
```

### II. BDD Testing (Behavior-Driven Development)

All test suites MUST be organized around observable behavior described in Gherkin-style
Given/When/Then language, regardless of whether a BDD framework (e.g., Cucumber) is used.

- **Unit tests**: Test a single class/use-case in isolation. MUST cover every public method
  and every branch. Use Mockito to isolate collaborators.
- **Integration tests**: Verify interaction between two or more layers (e.g., use case +
  repository). MUST use a real (embedded or containerized) database via Spring Boot Test /
  Testcontainers.
- **Functional / acceptance tests**: Exercise the full HTTP stack from request to response.
  MUST be written against the OpenAPI contract and express user-facing scenarios.

Each test class or scenario MUST include a plain-language description of what behavior it
verifies. Test method names MUST follow the pattern:
`should_<expected_outcome>_when_<condition>`.

Test data MUST be deterministic and self-contained; shared mutable state across tests is
prohibited.

### III. Programming Best Practices (SOLID, YAGNI, DRY)

Every production class MUST comply with the following rules:

**SOLID**
- **Single Responsibility**: A class or module MUST have one reason to change. Classes longer
  than ~200 lines are a smell and require justification.
- **Open/Closed**: Extend behavior via new classes/interfaces, not by modifying existing ones.
- **Liskov Substitution**: Subtypes MUST be fully substitutable for their base types.
- **Interface Segregation**: Clients MUST NOT be forced to depend on methods they do not use.
  Prefer narrow, role-specific interfaces.
- **Dependency Inversion**: High-level modules MUST depend on abstractions, not concretions.
  All cross-layer communication MUST use interfaces defined in the inner layer.

**YAGNI** — You Aren't Gonna Need It.
Implement only what is required by a current, defined use case. Speculative abstractions,
unused configuration flags, and placeholder code MUST NOT be merged.

**DRY** — Don't Repeat Yourself.
Duplicated logic MUST be extracted into a shared abstraction when the same concept appears
more than twice. Copy-paste of business rules is a blocking defect.

### IV. API First with OpenAPI

Every external-facing API MUST be designed contract-first:

1. Write (or update) the OpenAPI 3.x contract in `src/main/resources/openapi/` before
   writing any controller or client code.
2. Generate server stubs and model DTOs using `openapi-generator-maven-plugin` as part of
   the standard `mvn generate-sources` lifecycle.
3. Controllers MUST implement the generated delegate/API interface; hand-written controllers
   that bypass the generated contract are prohibited.
4. The contract file (`openapi.yaml`) MUST be committed and treated as the source of truth.
   Generated sources MUST NOT be committed to version control.
5. Breaking changes to an existing contract (removal or renaming of fields/endpoints) MUST
   increment the API major version and be communicated to all consumers before merging.

Tooling reference: `org.openapitools:openapi-generator-maven-plugin` with
`generatorName=spring` and `interfaceOnly=true`.

### V. Coverage & Quality Gates (JaCoCo)

Code coverage is a mandatory quality gate enforced by JaCoCo during every build.

- **Per-class coverage**: MUST be ≥ 80 % (instruction coverage).
- **Global project coverage**: MUST be ≥ 80 % (instruction coverage across all classes).
- JaCoCo MUST be configured to **fail the build** (`<haltOnFailure>true</haltOnFailure>`) if
  either threshold is not met.
- Coverage reports MUST be generated in HTML and XML formats under `target/site/jacoco/`.
- Generated code (OpenAPI DTOs/stubs) MUST be excluded from coverage calculations via JaCoCo
  exclusion patterns.
- Coverage results MUST be reviewed as part of every pull-request review.

## Quality Standards

- All code MUST pass static analysis (e.g., Checkstyle, SpotBugs, or equivalent) without
  warnings that are classified as errors.
- No `System.out.println` or raw `e.printStackTrace()` calls in production code; use SLF4J.
- Every REST endpoint MUST return structured error responses conforming to the OpenAPI contract
  (RFC 7807 Problem Details format is recommended).
- External configuration (URLs, credentials, timeouts) MUST be externalized via
  `application.yaml` / environment variables. Hardcoded values are prohibited.
- All database migrations MUST be managed by a versioned migration tool (e.g., Flyway or
  Liquibase).

## Development Workflow

- A feature branch MUST reference a task or ticket (e.g., `feature/CITA-42-schedule-appointment`).
- Every PR MUST include:
  1. Updated or new OpenAPI contract (if the change touches an API).
  2. Tests covering the new/modified behavior (unit + integration minimum).
  3. Passing coverage gate (JaCoCo report attached or CI green).
  4. Constitution Check sign-off (see plan template).
- `main` branch is always releasable; no broken builds may be merged.
- Commit messages MUST follow Conventional Commits (`feat:`, `fix:`, `test:`, `docs:`,
  `refactor:`, `chore:`).

## Governance

This constitution supersedes all other development conventions for the `citasalud-service`
project. When a conflict arises between this document and any other guideline, this document
takes precedence.

**Amendment procedure**:
1. Open a discussion (issue or PR) describing the proposed change and rationale.
2. At least one peer review required before merging amendments.
3. Update `LAST_AMENDED_DATE` and bump `CONSTITUTION_VERSION` per semantic versioning:
   - MAJOR: removal or redefinition of a principle; breaking governance change.
   - MINOR: new principle, new mandatory section, or material expansion.
   - PATCH: clarification, wording fix, non-semantic refinement.
4. Propagate changes to dependent templates (plan, spec, tasks) as part of the same PR.

All PRs and code reviews MUST verify compliance with these principles. Non-compliance MUST
be flagged as a blocking review comment, not a suggestion.

**Version**: 1.0.0 | **Ratified**: 2026-06-27 | **Last Amended**: 2026-06-27
