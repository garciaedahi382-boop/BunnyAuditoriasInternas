# Caso de uso específico 4 — Gestionar auditoría

## Actores (permisos)

- `AUDITORIA_VER` — Ver auditorías
- `AUDITORIA_CREAR` — Crear auditorías
- `AUDITORIA_EDITAR` — Editar auditorías
- `AUDITORIA_ELIMINAR` — Eliminar auditorías

## Descripción

Permite crear y mantener las **auditorías** propiamente dichas, que son la ejecución del plan (ISO 19011, 6.4). Una auditoría se deriva de un plan, tiene auditor líder y auditado, fechas reales, alcance y criterios, y un estado que evoluciona hasta su cierre formal.

## Precondiciones

- Debe existir un **plan de auditoría** (ver caso de uso 2).
- El auditor líder y el auditado deben existir como `Usuario`.
- El actor debe poseer `AUDITORIA_CREAR`/`AUDITORIA_EDITAR`/`AUDITORIA_ELIMINAR` según la operación, o `AUDITORIA_VER` para consultar.

## Postcondiciones

- **Éxito:** la auditoría queda creada/actualizada/eliminata con su estado.
- **Mínima garantía:** si la operación falla, no se modifica la auditoría ni sus datos asociados.

## Flujo principal

1. El actor lista las auditorías (`AUDITORIA_VER` → `GET /api/auditorias`), filtrando por plan o estado.
2. El actor consulta el detalle (`GET /api/auditorias/{id}`).
3. Para crear: el actor envía los datos (`POST /api/auditorias`) con `AUDITORIA_CREAR`, incluyendo `planId`, fechas, alcance, criterios, `auditorLiderId` y `auditadoId`.
4. El sistema valida (plan existente, fechas coherentes, usuarios existentes).
5. El sistema guarda la auditoría con estado `PLANIFICADA`.
6. Para editar: el actor envía los cambios (`PUT /api/auditorias/{id}`) con `AUDITORIA_EDITAR` (mientras la auditoría no esté cerrada).
7. Para eliminar: el actor confirma (`DELETE /api/auditorias/{id}`) con `AUDITORIA_ELIMINAR` (solo si no tiene datos irreversibles asociados).

## Flujos alternativos

- **4a. Plan inexistente:** el sistema rechaza la creación.
- **4b. Auditor líder o auditado inexistentes:** el sistema rechaza la operación.
- **4c. Fecha fin menor que fecha inicio:** el sistema devuelve error de validación.
- **6a. Auditoría ya cerrada:** el sistema impide la edición (el cierre es formal; ver caso de uso 5).
- **7a. Auditoría con hallazgos/acciones:** el sistema impide la eliminación física o exige tratamiento previo.
- **Cualquiera. Permiso insuficiente:** el sistema responde 403.

## Endpoints relacionados

| Método | Ruta | Permiso |
|---|---|---|
| GET | `/api/auditorias` | `AUDITORIA_VER` |
| GET | `/api/auditorias/{id}` | `AUDITORIA_VER` |
| POST | `/api/auditorias` | `AUDITORIA_CREAR` |
| PUT | `/api/auditorias/{id}` | `AUDITORIA_EDITAR` |
| DELETE | `/api/auditorias/{id}` | `AUDITORIA_ELIMINAR` |

## Reglas de negocio

- Una auditoría pertenece a un plan (`planId` obligatorio).
- Debe tener auditor líder y auditado asignados.
- Estado inicial: `PLANIFICADA`; pasa a `EN_CURSO` al iniciar la ejecución y a `CERRADA` solo mediante el caso de uso 5.
- La edición no está permitida una vez cerrada la auditoría.

## Modelo y documentación relacionada

- Modelo: `docs/modelos/auditoria.md`
- Depende de: `docs/casos-de-uso/caso-uso-gestionar-plan-auditoria.md`
- Se relaciona con: `docs/casos-de-uso/caso-uso-cerrar-auditoria.md`