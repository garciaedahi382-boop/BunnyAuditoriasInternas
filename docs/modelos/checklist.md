# Checklist — Checklist y criterios de auditoría

**Fase ISO 19011:** Planificación (preparación de documentos de trabajo) y ejecución (uso como guía durante la auditoría).

## Campos

| Campo | Tipo | Restricciones | Descripción |
|---|---|---|---|
| `id` | `Long` | PK, autogenerado | Identificador |
| `planId` | `Long` | FK `plan_auditoria`, obligatorio | Checklist pertenece a un plan |
| `criterio` | `String` | obligatorio, ≤ 500 | Criterio de auditoría / pregunta a verificar |
| `resultado` | `ResultadoChecklist` | por defecto `PENDIENTE` | Resultado de la verificación |
| `observacion` | `String` | ≤ 1000 | Observación del resultado |
| `orden` | `Integer` | obligatorio | Orden de exibición dentro del checklist |
| `obligatorio` | `boolean` | por defecto `true` | Si debe responderse sí/no |
| `fechaRegistro` | `LocalDateTime` | — | Fecha en que se registró el resultado |
| `registradoPorId` | `Long` | FK `usuario`, obligatorio | Auditor que registró el resultado |

### Enum `ResultadoChecklist`

| Valor | Significado |
|---|---|
| `PENDIENTE` | Sin verificar |
| `CUMPLE` | El criterio se cumple |
| `NO_CUMPLE` | El criterio no se cumple |
| `NO_APLICA` | El criterio no aplica al alcance |

## Endpoints

Base: `/api/checklists` (todos requieren `CHECKLIST_GESTIONAR`)

| Método | Ruta | Permiso | Descripción |
|---|---|---|---|
| GET | `/api/checklists?planId={id}` | `CHECKLIST_GESTIONAR` | Listar checklists de un plan |
| GET | `/api/checklists/{id}` | `CHECKLIST_GESTIONAR` | Detalle de un ítem |
| POST | `/api/checklists` | `CHECKLIST_GESTIONAR` | Crear ítem de checklist |
| PUT | `/api/checklists/{id}` | `CHECKLIST_GESTIONAR` | Editar ítem (criterio o resultado) |
| DELETE | `/api/checklists/{id}` | `CHECKLIST_GESTIONAR` | Eliminar ítem |

## Relaciones

- N:1 con `PlanAuditoria`.
- 0:N referenciado por `Hallazgo` (un hallazgo puede citar un ítem de checklist).

> La aplicación de los permisos se hará con `@PreAuthorize("hasAuthority('CODIGO')")` al integrar Spring Security (ADR-002).