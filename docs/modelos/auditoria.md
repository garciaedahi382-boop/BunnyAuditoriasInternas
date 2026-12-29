# Auditoria — Auditoría

**Fase ISO 19011:** Ejecución (6.4: realización de la auditoría) y cierre formal.

## Campos

| Campo | Tipo | Restricciones | Descripción |
|---|---|---|---|
| `id` | `Long` | PK, autogenerado | Identificador |
| `planId` | `Long` | FK `plan_auditoria`, obligatorio | Auditoría derivada de un plan |
| `titulo` | `String` | obligatorio, ≤ 100 | Título de la auditoría |
| `fechaInicio` | `LocalDate` | obligatorio | Fecha de inicio real |
| `fechaFin` | `LocalDate` | obligatorio, ≥ `fechaInicio` | Fecha de fin real |
| `alcance` | `String` | ≤ 2000 | Alcance ejecutado |
| `criterios` | `String` | ≤ 2000 | Criterios aplicados |
| `estado` | `EstadoAuditoria` | por defecto `PLANIFICADA` | Estado de la auditoría |
| `auditorLiderId` | `Long` | FK `usuario`, obligatorio | Auditor líder (dirige la auditoría) |
| `auditadoId` | `Long` | FK `usuario`, obligatorio | Auditado (persona/área auditada) |
| `fechaCierre` | `LocalDateTime` | — | Fecha de cierre formal (se fija al cerrar) |
| `observaciones` | `String` | ≤ 1000 | Observaciones generales |

### Enum `EstadoAuditoria`

| Valor | Significado |
|---|---|
| `PLANIFICADA` | Creada, aún no iniciada |
| `EN_CURSO` | En ejecución |
| `CERRADA` | Cerrada formalmente |
| `CANCELADA` | Cancelada |

## Endpoints

Base: `/api/auditorias`

| Método | Ruta | Permiso | Descripción |
|---|---|---|---|
| GET | `/api/auditorias` | `AUDITORIA_VER` | Listar auditorías (filtros: plan, estado) |
| GET | `/api/auditorias/{id}` | `AUDITORIA_VER` | Detalle de una auditoría |
| POST | `/api/auditorias` | `AUDITORIA_CREAR` | Crear auditoría |
| PUT | `/api/auditorias/{id}` | `AUDITORIA_EDITAR` | Editar auditoría |
| DELETE | `/api/auditorias/{id}` | `AUDITORIA_ELIMINAR` | Eliminar auditoría |
| PATCH | `/api/auditorias/{id}/cerrar` | `AUDITORIA_CERRAR` | Cierre formal: fija `estado=CERRADA` y `fechaCierre` |

## Relaciones

- N:1 con `PlanAuditoria`.
- N:1 con `Usuario` (auditor líder y auditado).
- 1:N con `Evidencia`, `Hallazgo`.
- 1:1 con `Informe` (un informe por auditoría).

> La aplicación de los permisos se hará con `@PreAuthorize("hasAuthority('CODIGO')")` al integrar Spring Security (ADR-002).