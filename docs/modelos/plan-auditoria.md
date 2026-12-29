# PlanAuditoria — Plan de auditoría

**Fase ISO 19011:** Planificación (6.3: establecimiento de objetivos, alcance y criterios; selección y asignación de auditores; gestión de la planificación).

## Campos

| Campo | Tipo | Restricciones | Descripción |
|---|---|---|---|
| `id` | `Long` | PK, autogenerado | Identificador |
| `programaId` | `Long` | FK `programa_auditoria`, obligatorio | Plan pertenece a un programa |
| `titulo` | `String` | obligatorio, ≤ 100 | Título del plan |
| `fechaInicio` | `LocalDate` | obligatorio | Fecha de inicio prevista |
| `fechaFin` | `LocalDate` | obligatorio, ≥ `fechaInicio` | Fecha de fin prevista |
| `alcance` | `String` | ≤ 2000 | Alcance específico del plan |
| `criterios` | `String` | ≤ 2000 | Criterios de auditoría aplicables |
| `auditoresIds` | `List<Long>` | M:N con `usuario` | Auditores asignados al plan |
| `auditadoId` | `Long` | FK `usuario`, obligatorio | Auditado (persona/área auditada) |
| `estado` | `EstadoPlanAuditoria` | por defecto `PLANIFICADO` | Estado del plan |
| `observaciones` | `String` | ≤ 1000 | Observaciones de planificación |
| `fechaCreacion` | `LocalDateTime` | obligatorio | Fecha de creación |
| `fechaActualizacion` | `LocalDateTime` | — | Última actualización |

### Enum `EstadoPlanAuditoria`

| Valor | Significado |
|---|---|
| `PLANIFICADO` | Plan creado, aún no ejecutado |
| `EN_CURSO` | Ejecución en curso |
| `COMPLETADO` | Plan finalizado |
| `CANCELADO` | Plan cancelado |

## Endpoints

Base: `/api/planes-auditoria`

| Método | Ruta | Permiso | Descripción |
|---|---|---|---|
| GET | `/api/planes-auditoria` | `PLAN_VER` | Listar planes (filtros: programa, estado) |
| GET | `/api/planes-auditoria/{id}` | `PLAN_VER` | Detalle de un plan |
| POST | `/api/planes-auditoria` | `PLAN_GESTIONAR` | Crear plan |
| PUT | `/api/planes-auditoria/{id}` | `PLAN_GESTIONAR` | Editar plan (incluye asignación de auditores) |
| DELETE | `/api/planes-auditoria/{id}` | `PLAN_GESTIONAR` | Eliminar plan |

## Relaciones

- N:1 con `ProgramaAuditoria`.
- 1:N con `Checklist` (checklists del plan).
- 1:N con `Auditoria` (un plan puede dar origen a auditorías).

> La aplicación de los permisos se hará con `@PreAuthorize("hasAuthority('CODIGO')")` al integrar Spring Security (ADR-002).