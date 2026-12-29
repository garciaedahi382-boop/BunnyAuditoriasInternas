# Informe — Informe/acta de auditoría

**Fase ISO 19011:** Informe (6.6: preparación y aprobación del informe de auditoría).

## Campos

| Campo | Tipo | Restricciones | Descripción |
|---|---|---|---|
| `id` | `Long` | PK, autogenerado | Identificador |
| `auditoriaId` | `Long` | FK `auditoria`, obligatorio, único | Un informe por auditoría (1:1) |
| `titulo` | `String` | obligatorio, ≤ 150 | Título del informe/acta |
| `contenido` | `String` | obligatorio | Cuerpo del acta o informe |
| `estado` | `EstadoInforme` | por defecto `BORRADOR` | Estado del ciclo de vida |
| `redactadoPorId` | `Long` | FK `usuario`, opcional | Quien redactó el informe |
| `fechaRedaccion` | `LocalDateTime` | opcional | Fecha de redacción |
| `aprobadoPorId` | `Long` | FK `usuario`, opcional | Quien aprobó/firmó |
| `fechaAprobacion` | `LocalDateTime` | opcional | Fecha de aprobación |

### Enum `EstadoInforme`

| Valor | Significado |
|---|---|
| `BORRADOR` | En creación/edición |
| `REDACTADO` | Redactado, pendiente de aprobación |
| `APROBADO` | Aprobado y firmado |

## Endpoints

Base: `/api/informes`

| Método | Ruta | Permiso | Descripción |
|---|---|---|---|
| GET | `/api/informes?auditoriaId={id}` | `INFORME_VER` | Listar informes |
| GET | `/api/informes/{id}` | `INFORME_VER` | Detalle de un informe |
| POST | `/api/informes` | `INFORME_REDACTAR` | Iniciar/redactar informe de una auditoría |
| PUT | `/api/informes/{id}` | `INFORME_REDACTAR` | Editar el contenido (estado `BORRADOR`/`REDACTADO`) |
| PATCH | `/api/informes/{id}/aprobar` | `INFORME_APROBAR` | Aprobar y firmar (fija `aprobadoPorId` y `fechaAprobacion`) |

## Relaciones

- 1:1 con `Auditoria`.
- N:1 con `Usuario` (redactor y aprobador).

> La aplicación de los permisos se hará con `@PreAuthorize("hasAuthority('CODIGO')")` al integrar Spring Security (ADR-002).