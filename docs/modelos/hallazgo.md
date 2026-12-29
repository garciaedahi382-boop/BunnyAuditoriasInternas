# Hallazgo — Hallazgo de auditoría

**Fase ISO 19011:** Ejecución e informe (6.4.2/6.5: registro de evidencias, no conformidades, observaciones y oportunidades de mejora).

## Campos

| Campo | Tipo | Restricciones | Descripción |
|---|---|---|---|
| `id` | `Long` | PK, autogenerado | Identificador |
| `auditoriaId` | `Long` | FK `auditoria`, obligatorio | Hallazgo encontrado en una auditoría |
| `checklistId` | `Long` | FK `checklist`, opcional | Ítem de checklist relacionado |
| `tipo` | `TipoHallazgo` | obligatorio | Naturaleza del hallazgo |
| `clasificacion` | `ClasificacionHallazgo` | opcional | Mayor/menor (la fija el auditor líder) |
| `titulo` | `String` | obligatorio, ≤ 150 | Título corto del hallazgo |
| `descripcion` | `String` | obligatorio, ≤ 2000 | Descripción detallada |
| `criterio` | `String` | ≤ 500 | Criterio incumplido o relacionado |
| `estado` | `EstadoHallazgo` | por defecto `ABIERTO` | Estado de gestión |
| `autorId` | `Long` | FK `usuario`, obligatorio | Auditor que lo registra |
| `auditadoId` | `Long` | FK `usuario`, opcional | Auditado asignado para su tratamiento |
| `fechaCreacion` | `LocalDateTime` | obligatorio | Fecha de registro |
| `fechaActualizacion` | `LocalDateTime` | — | Última actualización |

### Enums

**`TipoHallazgo`**

| Valor | Significado |
|---|---|
| `NO_CONFORMIDAD` | Incumplimiento de un criterio |
| `OBSERVACION` | Situación que no incumple pero conviene atender |
| `OPORTUNIDAD_MEJORA` | Posible mejora del sistema de gestión |

**`ClasificacionHallazgo`**

| Valor | Significado |
|---|---|
| `MAYOR` | No conformidad mayor (sistema comprometido) |
| `MENOR` | No conformidad menor (incidente aislado) |

**`EstadoHallazgo`**

| Valor | Significado |
|---|---|
| `ABIERTO` | Registrado, sin tratar |
| `EN_REVISION` | En tratamiento por el auditado |
| `CERRADO` | Resuelto y cerrado |

## Endpoints

Base: `/api/hallazgos`

| Método | Ruta | Permiso | Descripción |
|---|---|---|---|
| GET | `/api/hallazgos?auditoriaId={id}` | `HALLAZGO_VER` | Listar hallazgos de una auditoría |
| GET | `/api/hallazgos/{id}` | `HALLAZGO_VER` | Detalle de un hallazgo |
| POST | `/api/hallazgos` | `HALLAZGO_CREAR` | Crear hallazgo durante la auditoría |
| PUT | `/api/hallazgos/{id}` | `HALLAZGO_EDITAR` | Editar hallazgo (solo los propios, regla de aplicación) |
| PATCH | `/api/hallazgos/{id}/clasificar` | `HALLAZGO_CLASIFICAR` | Clasificar como mayor/menor (auditor líder) |

## Relaciones

- N:1 con `Auditoria`.
- 0:1 con `Checklist`.
- 0:N con `AccionCorrectiva` (cada hallazgo puede generar acciones correctivas).

> La aplicación de los permisos se hará con `@PreAuthorize("hasAuthority('CODIGO')")` al integrar Spring Security (ADR-002).