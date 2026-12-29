# Caso de uso específico 6 — Gestionar evidencia

## Actores (permisos)

- `EVIDENCIA_VER` — Ver evidencias y documentos
- `EVIDENCIA_SUBIR` — Subir evidencias y documentos

## Descripción

Permite adjuntar y consultar las **evidencias y documentos** que respaldan los hallazgos y el desarrollo de la auditoría (ISO 19011, 6.4: registros y evidencias). Una evidencia puede ser un archivo, una imagen o un enlace, y queda asociada a una auditoría.

## Precondiciones

- Debe existir una **auditoría** (ver caso de uso 4).
- El actor debe poseer `EVIDENCIA_VER` para consultar o `EVIDENCIA_SUBIR` para subir/eliminar.

## Postcondiciones

- **Éxito:** la evidencia queda registrada con su ruta/tipo y quien la subió.
- **Mínima garantía:** si la subida falla, no queda registro parcial de la evidencia.

## Flujo principal

1. El actor lista las evidencias de una auditoría (`GET /api/evidencias?auditoriaId={id}`) con `EVIDENCIA_VER`.
2. El actor consulta el detalle o descarga una evidencia (`GET /api/evidencias/{id}`).
3. Para subir: el actor envía la evidencia (`POST /api/evidencias`, multipart con archivo o enlace) con `EVIDENCIA_SUBIR`, indicando `auditoriaId`, `nombre`, `tipo`, `ruta` y `descripcion`.
4. El sistema valida la auditoría destino y el tipo de evidencia.
5. El sistema registra la evidencia con `subidoPorId` (actor) y `fechaSubida`.
6. Para eliminar: el actor confirma (`DELETE /api/evidencias/{id}`) bajo `EVIDENCIA_SUBIR` (solo el subidor o ADMIN).

## Flujos alternativos

- **4a. Auditoría inexistente:** el sistema rechaza la subida (404).
- **4b. Archivo demasiado grande o tipo no permitido:** el sistema devuelve error de validación.
- **6a. Evidencia de otro usuario:** el sistema impide el borrado si no se es el subidor ni ADMIN.
- **Cualquiera. Permiso insuficiente:** el sistema responde 403.

## Endpoints relacionados

| Método | Ruta | Permiso |
|---|---|---|
| GET | `/api/evidencias?auditoriaId={id}` | `EVIDENCIA_VER` |
| GET | `/api/evidencias/{id}` | `EVIDENCIA_VER` |
| POST | `/api/evidencias` | `EVIDENCIA_SUBIR` |
| DELETE | `/api/evidencias/{id}` | `EVIDENCIA_SUBIR`* |

\* El catálogo no define un permiso específico de borrado; se ata a `EVIDENCIA_SUBIR`. Ver nota en `docs/modelos/evidencia.md`.

## Reglas de negocio

- Toda evidencia pertenece a una auditoría (`auditoriaId` obligatorio).
- El `tipo` debe ser uno de `ARCHIVO`, `IMAGEN`, `ENLACE`.
- La subida de un `ENLACE` no requiere archivo físico; se guarda la URL en `ruta`.

## Modelo y documentación relacionada

- Modelo: `docs/modelos/evidencia.md`
- Depende de: `docs/casos-de-uso/caso-uso-gestionar-auditoria.md`