# Feature Specification: Consultar Disponibilidad de Turnos

**Feature Branch**: `001-consultar-disponibilidad-turnos`

**Created**: 2026-06-27

**Status**: Draft

**Input**: User description: "S-1.1 · Consultar disponibilidad de turnos sin llamar"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Ver grilla de disponibilidad (Priority: P1)

Como paciente quiero ver las franjas horarias disponibles del médico en una pantalla web
sin necesidad de llamar por teléfono, para evaluar opciones y decidir cuándo agendar antes
de comprometerme con una reserva.

**Why this priority**: Es el núcleo de la funcionalidad. Sin esta vista no existe ningún
valor de negocio entregable. Elimina la barrera principal del paciente (llamar por teléfono
en horario limitado).

**Independent Test**: El paciente abre la URL de disponibilidad sin autenticarse y visualiza
la grilla con franjas de los próximos 7 días. La historia es completamente verificable de
forma aislada.

**Acceptance Scenarios**:

1. **Given** el sistema tiene franjas horarias cargadas para los próximos 7 días,
   **When** un paciente abre la vista de disponibilidad sin autenticarse,
   **Then** ve una grilla con todas las franjas de los próximos 7 días mostrando
   fecha, hora de inicio, hora de fin, y estado (libre / ocupada) para cada franja.

2. **Given** el sistema no tiene franjas disponibles en los próximos 7 días,
   **When** un paciente consulta la disponibilidad,
   **Then** el sistema muestra un mensaje claro indicando que no hay turnos disponibles
   y sugiere ampliar el rango de fechas.

3. **Given** un paciente no ha iniciado ningún proceso de reserva,
   **When** consulta la disponibilidad,
   **Then** puede hacerlo sin proporcionar datos personales ni autenticarse.

---

### Edge Cases

- ¿Qué ocurre si el servicio de disponibilidad no responde? El sistema muestra un mensaje
  de error amigable indicando que no se pudo cargar la información e invita a intentar
  nuevamente.
- ¿Qué ocurre si la zona horaria del paciente difiere de la del médico? Las franjas se
  muestran en la zona horaria local configurada del médico (supuesto: servicio local,
  una sola zona horaria).
- ¿Qué ocurre si se consulta la disponibilidad fuera del horario de atención? Las franjas
  aparecen igual en estado "ocupada" o "libre"; no se ocultan por estar fuera del horario
  actual.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El sistema DEBE exponer un endpoint que devuelva las franjas horarias de los
  próximos N días (por defecto 7) indicando fecha, hora y estado (libre / ocupada).
- **FR-002**: El sistema DEBE permitir la consulta de disponibilidad sin requerir
  autenticación ni datos personales del paciente.
- **FR-003**: El sistema DEBE devolver un resultado explícito (lista vacía + mensaje) cuando
  no existen franjas disponibles en el rango solicitado.
- **FR-004**: El sistema DEBE aceptar un parámetro opcional de rango de fechas para
  permitir al cliente ampliar la búsqueda más allá de los 7 días por defecto.
- **FR-005**: Cada franja horaria DEBE incluir al menos: fecha (ISO 8601), hora de inicio,
  hora de fin y estado (`DISPONIBLE` / `OCUPADA`).

### Key Entities

- **FranjaHoraria**: Representa un slot de tiempo ofrecido por el médico. Atributos clave:
  identificador, fecha, hora de inicio, hora de fin, estado.
- **Disponibilidad**: Resultado agregado de la consulta; contiene la lista de
  `FranjaHoraria` y metadatos del rango consultado (fecha desde, fecha hasta).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Un paciente puede verificar la disponibilidad completa de los próximos 7 días
  en menos de 5 segundos desde que abre la vista.
- **SC-002**: El 100 % de las consultas de disponibilidad se atienden sin requerir
  inicio de sesión ni formulario de datos personales.
- **SC-003**: Cuando no hay franjas disponibles, el 100 % de los pacientes recibe un mensaje
  que comunica claramente la situación y les indica cómo ampliar la búsqueda.
- **SC-004**: La tasa de abandono por falta de información de horarios disminuye; medible
  como reducción de llamadas telefónicas para consulta de disponibilidad (proxy: cero
  llamadas de "¿tienen turnos?" en período piloto).

## Assumptions

- El sistema opera en una única zona horaria (la del consultorio / médico); no se requiere
  conversión de zona horaria por paciente en esta versión.
- La reserva es anónima (sin autenticación) — opción más simple para MVP, alineada con la
  historia de origen.
- Los datos de disponibilidad son gestionados por el médico / administrador mediante un
  proceso separado (fuera del alcance de esta historia).
- El rango por defecto de 7 días es configurable en el backend pero no expuesto como
  parámetro de UI en esta versión.
- Solo se consulta disponibilidad de un médico a la vez (contexto de consultorio
  individual); búsqueda multi-médico está fuera de alcance.
