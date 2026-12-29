# AccionCorrectiva — Acción correctiva

**Fase ISO 19011:** Seguimiento y mejora (6.6: seguimiento de las auditorías y verificación de la eficacia de las acciones tomadas; alineado con la mejora continua).

## Campos

| Campo | Tipo | Restricciones | Descripción |
|---|---|---|---|
| `id` | `Long` | PK, autogenerado | Identificador |
| `hallazgoId` | `Long` | FK `hallazgo`, obligatorio | Acción derivada de un hallazgo |
| `descripcion` | `String` | obligatorio, ≤ 2000 | Acción a ejecutar |
| `responsableId` | `Long` | FK `usuario`, obligatorio | Responsable (auditado) |
| `fechaLimite` | `LocalDate` | obligatorio | Fecha límite de ejecución |
| `estado` | `EstadoAccionCorrectiva` | por defecto `PENDIENTE` | Estado de la acción |
| `observaciones` | `String` | ≤ 1000 | Seguimiento/avances |
| `fechaCierre` | `LocalDateTime` | opcional | Fecha de cierre de la ejecución |
| `validadoPorId` | `Long` | FK `usuario`, opcional | Auditor que valida la eficacia |
| `fechaValidacion` | `LocalDateTime` | opcional | Fecha de validación |

### Enum `EstadoAccionCorrectiva`

| Valor | Significado |
|---|---|
| `PENDIENTE` | Creada, aún no ejecutada |
| `EN_EJECUCION` | El auditado la está ejecutando |
| `PENDIENTE_VALIDACION` | Ejecutada, pendiente de verificar eficacia |
| `EFICAZ` | Verificada como eficaz (cerrada) |
| `NO_EFICAZ` | La verificación falló; requiere nueva acción |

## Endpoints

Base: `/api/acciones-correctivas`

| Método | Ruta | Permiso | Descripción |
|---|---|---|---|
| GET | `/api/acciones-correctivas?hallazgoId={id}` | `ACCION_CORRECTIVA_VER` | Listar acciones de un hallazgo |
| GET | `/api/acciones-correctivas/{id}` | `ACCION_CORRECTIVA_VER` | Detalle de una acción |
| POST | `/api/acciones-correctivas` | `ACCION_CORRECTIVA_GESTIONAR` | Crear acción (auditado) |
| PUT | `/api/acciones-correctivas/{id}` | `ACCION_CORRECTIVA_GESTIONAR` | Actualizar acción (auditado responsable) |
| PATCH | `/api/acciones-correctivas/{id}/validar` | `ACCION_VALIDAR` | Validar eficacia (auditor): fija `EFICAZ`/`NO_EFICAZ` |

## Relaciones

- N:1 con `Hallazgo`.
- N:1 con `Usuario` (responsable y validador).

> La aplicación de los permisos se hará con `@PreAuthorize("hasAuthority('CODIGO')")` al integrar Spring Security (ADR-002).