# Caso de uso específico 7 — Gestionar hallazgo

## Actores (permisos)

- `HALLAZGO_VER` — Ver hallazgos
- `HALLAZGO_CREAR` — Crear hallazgos durante la auditoría
- `HALLAZGO_EDITAR` — Editar hallazgos propios

## Descripción

Permite registrar y mantener los **hallazgos** de la auditoría: no conformidades, observaciones y oportunidades de mejora (ISO 19011, 6.4.2/6.5). Cada hallazgo se asocia a una auditoría, opcionalmente a un ítem de checklist, y tiene un autor (auditor) y un estado de gestión.

## Precondiciones

- Debe existir una **auditoría** (ver caso de uso 4).
- El actor debe poseer `HALLAZGO_CREAR` para registrar, `HALLAZGO_EDITAR` para editar los propios, o `HALLAZGO_VER` para consultar.

## Postcondiciones

- **Éxito:** el hallazgo queda creado/actualizado con su tipo, estado y autor.
- **Mínima garantía:** si la operación falla, no se modifica el hallazgo.

## Flujo principal

1. El actor lista los hallazgos de una auditoría (`GET /api/hallazgos?auditoriaId={id}`) con `HALLAZGO_VER`.
2. El actor consulta el detalle (`GET /api/hallazgos/{id}`).
3. Para crear: el actor envía los datos (`POST /api/hallazgos`) con `HALLAZGO_CREAR`, incluyendo `auditoriaId`, `tipo`, `titulo`, `descripcion`, `criterio`, y opcionalmente `checklistId` y `auditadoId`.
4. El sistema valida la auditoría destino y el tipo de hallazgo.
5. El sistema guarda el hallazgo con `autorId` (actor), estado `ABIERTO` y `fechaCreacion`.
6. Para editar: el actor envía los cambios (`PUT /api/hallazgos/{id}`) con `HALLAZGO_EDITAR`; **solo puede editar los hallazgos que creó** (regla de aplicación).

## Flujos alternativos

- **4a. Auditoría inexistente:** el sistema rechaza la creación (404).
- **4b. Tipo de hallazgo inválido:** el sistema devuelve error de validación.
- **6a. Hallazgo ajeno:** el sistema impide la edición de hallazgos de otros auditores (403 a nivel de recurso).
- **Cualquiera. Permiso insuficiente:** el sistema responde 403.

## Endpoints relacionados

| Método | Ruta | Permiso |
|---|---|---|
| GET | `/api/hallazgos?auditoriaId={id}` | `HALLAZGO_VER` |
| GET | `/api/hallazgos/{id}` | `HALLAZGO_VER` |
| POST | `/api/hallazgos` | `HALLAZGO_CREAR` |
| PUT | `/api/hallazgos/{id}` | `HALLAZGO_EDITAR` |

## Reglas de negocio

- Todo hallazgo pertenece a una auditoría (`auditoriaId` obligatorio).
- El `tipo` debe ser `NO_CONFORMIDAD`, `OBSERVACION` u `OPORTUNIDAD_MEJORA`.
- La clasificación (mayor/menor) **no** se hace en este caso de uso; se realiza en el caso de uso 8 (`HALLAZGO_CLASIFICAR`).
- La edición está restringida a los hallazgos propios del actor (`HALLAZGO_EDITAR` = "editar hallazgos propios").
- Estado inicial: `ABIERTO`.

## Modelo y documentación relacionada

- Modelo: `docs/modelos/hallazgo.md`
- Depende de: `docs/casos-de-uso/caso-uso-gestionar-auditoria.md`
- Se complementa con: `docs/casos-de-uso/caso-uso-clasificar-hallazgo.md`