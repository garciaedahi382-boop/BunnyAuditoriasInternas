# Evidencia — Evidencias y documentos

**Fase ISO 19011:** Ejecución (registros y evidencias de la auditoría, 6.4).

## Campos

| Campo | Tipo | Restricciones | Descripción |
|---|---|---|---|
| `id` | `Long` | PK, autogenerado | Identificador |
| `auditoriaId` | `Long` | FK `auditoria`, obligatorio | Evidencia adjunta a una auditoría |
| `nombre` | `String` | obligatorio, ≤ 255 | Nombre del archivo o de la evidencia |
| `tipo` | `TipoEvidencia` | obligatorio | Tipo de evidencia |
| `ruta` | `String` | obligatorio, ≤ 500 | Ruta de almacenamiento o URL del archivo |
| `descripcion` | `String` | ≤ 1000 | Descripción de lo que evidencia |
| `subidoPorId` | `Long` | FK `usuario`, obligatorio | Usuario que subió la evidencia |
| `fechaSubida` | `LocalDateTime` | obligatorio | Fecha de subida |

### Enum `TipoEvidencia`

| Valor | Significado |
|---|---|
| `ARCHIVO` | Documento adjunto (PDF, Office, etc.) |
| `IMAGEN` | Fotografía/captura |
| `ENLACE` | Referencia externa (URL) |

## Endpoints

Base: `/api/evidencias`

| Método | Ruta | Permiso | Descripción |
|---|---|---|---|
| GET | `/api/evidencias?auditoriaId={id}` | `EVIDENCIA_VER` | Listar evidencias de una auditoría |
| GET | `/api/evidencias/{id}` | `EVIDENCIA_VER` | Detalle/descarga de una evidencia |
| POST | `/api/evidencias` | `EVIDENCIA_SUBIR` | Subir evidencia (multipart: archivo o enlace) |
| DELETE | `/api/evidencias/{id}` | `EVIDENCIA_SUBIR`* | Eliminar evidencia |

\* El catálogo no tiene un permiso específico de borrado; se ata a `EVIDENCIA_SUBIR` (solo el subidor o ADMIN). Si se requiere control fino, añadir un permiso `EVIDENCIA_ELIMINAR` al enum.

## Relaciones

- N:1 con `Auditoria`.
- N:1 con `Usuario` (quien la sube).

> La aplicación de los permisos se hará con `@PreAuthorize("hasAuthority('CODIGO')")` al integrar Spring Security (ADR-002).