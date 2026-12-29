# Caso de uso específico 1 — Gestionar programa de auditoría

## Actores (permisos)

- `PROGRAMA_AUDITORIA_VER` — Ver el catálogo de programas de auditoría
- `PROGRAMA_AUDITORIA_CREAR` — Crear o editar programas de auditoría
- `PROGRAMA_AUDITORIA_ELIMINAR` — Eliminar programas de auditoría

## Descripción

Permite establecer y mantener el catálogo de **programas de auditoría**, que es el primer nivel del proceso ISO 19011: define los objetivos, alcance, criterios y frecuencia de las auditorías, así como el responsable del programa. Un programa agrupa uno o varios planes de auditoría.

## Precondiciones

- El usuario debe poseer al menos uno de los permisos de actors para interactuar con el catálogo.
- Para crear/editar se requiere `PROGRAMA_AUDITORIA_CREAR`; para eliminar, `PROGRAMA_AUDITORIA_ELIMINAR`.

## Postcondiciones

- **Éxito:** el programa queda creado, actualizado o eliminado según la operación, con `fechaCreacion`/`fechaActualizacion` coherentes.
- **Mínima garantía:** si la operación falla, no se modifica el estado del catálogo (transaccionalidad).

## Flujo principal

1. El actor consulta el catálogo (`PROGRAMA_AUDITORIA_VER` → `GET /api/programas-auditoria`).
2. El actor selecciona un programa para ver el detalle (`GET /api/programas-auditoria/{id}`).
3. Para crear: el actor envía los datos del nuevo programa (`POST /api/programas-auditoria`) con `PROGRAMA_AUDITORIA_CREAR`.
4. El sistema valida los campos (nombre obligatorio ≤ 100, alcance, objetivos, criterios, responsable).
5. El sistema guarda el programa y asigna `fechaCreacion`.
6. Para editar: el actor envía los cambios (`PUT /api/programas-auditoria/{id}`) con `PROGRAMA_AUDITORIA_CREAR`; el sistema actualiza `fechaActualizacion`.
7. Para eliminar: el actor confirma (`DELETE /api/programas-auditoria/{id}`) con `PROGRAMA_AUDITORIA_ELIMINAR`; el sistema elimina el registro (o lo marca inactivo si tiene planes asociados).

## Flujos alternativos

- **3a. Datos inválidos:** el sistema devuelve error de validación (400) y no guarda nada.
- **4a. Responsable inexistente:** si `responsableId` no corresponde a un `Usuario`, el sistema rechaza la operación.
- **7a. Programa con planes asociados:** el sistema impide la eliminación física y sugiere desactivarlo (`activo=false`), o exige eliminar primero los planes.
- **Cualquiera. Permiso insuficiente:** el sistema responde 403 al actor que no posee el permiso requerido.

## Endpoints relacionados

| Método | Ruta | Permiso |
|---|---|---|
| GET | `/api/programas-auditoria` | `PROGRAMA_AUDITORIA_VER` |
| GET | `/api/programas-auditoria/{id}` | `PROGRAMA_AUDITORIA_VER` |
| POST | `/api/programas-auditoria` | `PROGRAMA_AUDITORIA_CREAR` |
| PUT | `/api/programas-auditoria/{id}` | `PROGRAMA_AUDITORIA_CREAR` |
| DELETE | `/api/programas-auditoria/{id}` | `PROGRAMA_AUDITORIA_ELIMINAR` |

## Reglas de negocio

- El campo `nombre` es obligatorio y único por nombre.
- Un programa debe tener un responsable asignado (`responsableId` → `Usuario`).
- La eliminación de un programa con planes de auditoría asociados requiere tratamiento especial (ver flujo alternativo 7a).

## Modelo y documentación relacionada

- Modelo: `docs/modelos/programa-auditoria.md`