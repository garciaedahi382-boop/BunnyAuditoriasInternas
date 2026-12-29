# Caso de uso específico 2 — Gestionar plan de auditoría

## Actores (permisos)

- `PLAN_VER` — Ver planes de auditoría
- `PLAN_GESTIONAR` — Crear y gestionar planes de auditoría y asignación de auditores

## Descripción

Permite planificar las auditorías dentro de un programa: define fechas, alcance, criterios y **asigna los auditores** y el auditado. Es la fase de planificación de ISO 19011 (6.3). Un plan puede dar origen a una o varias auditorías y contiene los checklists asociados.

## Precondiciones

- Debe existir al menos un **programa de auditoría** (ver caso de uso 1).
- El actor debe poseer `PLAN_GESTIONAR` para crear/editar/eliminar, o `PLAN_VER` para consultar.
- Los auditores a asignar deben existir como `Usuario`.

## Postcondiciones

- **Éxito:** el plan queda creado/actualizado/eliminado con su lista de auditores y su estado.
- **Mínima garantía:** si la operación falla, no se modifican los planes ni sus asignaciones.

## Flujo principal

1. El actor consulta los planes (`PLAN_VER` → `GET /api/planes-auditoria`), opcionalmente filtrando por programa o estado.
2. El actor selecciona un plan para ver el detalle (`GET /api/planes-auditoria/{id}`).
3. Para crear: el actor envía los datos (`POST /api/planes-auditoria`) con `PLAN_GESTIONAR`, incluyendo `programaId`, fechas, alcance, criterios, `auditoresIds` y `auditadoId`.
4. El sistema valida (fechas coherentes, programa existente, auditores existentes).
5. El sistema guarda el plan con estado `PLANIFICADO` y la lista de auditores.
6. Para editar: el actor envía los cambios (`PUT /api/planes-auditoria/{id}`) con `PLAN_GESTIONAR`; la edición incluye reasignar auditores.
7. Para eliminar: el actor confirma (`DELETE /api/planes-auditoria/{id}`) con `PLAN_GESTIONAR`.

## Flujos alternativos

- **4a. Programa inexistente:** el sistema rechaza la operación (400/404).
- **4b. Auditor inexistente:** si algún `auditorId` no corresponde a un `Usuario`, el sistema rechaza la asignación.
- **4c. Fecha fin menor que fecha inicio:** el sistema devuelve error de validación.
- **7a. Plan con auditorías asociadas:** el sistema impide la eliminación física o exige cerrar/cancelar primero las auditorías.
- **Cualquiera. Permiso insuficiente:** el sistema responde 403.

## Endpoints relacionados

| Método | Ruta | Permiso |
|---|---|---|
| GET | `/api/planes-auditoria` | `PLAN_VER` |
| GET | `/api/planes-auditoria/{id}` | `PLAN_VER` |
| POST | `/api/planes-auditoria` | `PLAN_GESTIONAR` |
| PUT | `/api/planes-auditoria/{id}` | `PLAN_GESTIONAR` |
| DELETE | `/api/planes-auditoria/{id}` | `PLAN_GESTIONAR` |

## Reglas de negocio

- `fechaFin` debe ser ≥ `fechaInicio`.
- Un plan debe pertenecer a un programa (`programaId` obligatorio).
- La asignación de auditores (`auditoresIds`) se gestiona dentro de la edición del plan (`PUT`), no como endpoint separado.
- Estado inicial de un plan nuevo: `PLANIFICADO`.

## Modelo y documentación relacionada

- Modelo: `docs/modelos/plan-auditoria.md`
- Depende de: `docs/casos-de-uso/caso-uso-gestionar-programa-auditoria.md`