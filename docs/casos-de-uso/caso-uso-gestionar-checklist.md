# Caso de uso específico 3 — Gestionar checklist

## Actores (permisos)

- `CHECKLIST_GESTIONAR` — Gestionar checklists y criterios de auditoría

## Descripción

Permite preparar y mantener los **checklists y criterios de auditoría** que sirven de guía durante la ejecución. Los checklists son documentos de trabajo de la fase de planificación (ISO 19011) que se utilizan al realizar la auditoría. Cada ítem representa un criterio o pregunta a verificar, con su resultado (`PENDIENTE`, `CUMPLE`, `NO_CUMPLE`, `NO_APLICA`).

## Precondiciones

- Debe existir al menos un **plan de auditoría** (ver caso de uso 2).
- El actor debe poseer `CHECKLIST_GESTIONAR`.

## Postcondiciones

- **Éxito:** el ítem de checklist queda creado/actualizado/eliminado con su resultado.
- **Mínima garantía:** si la operación falla, no se modifican los checklists.

## Flujo principal

1. El actor lista los checklists de un plan (`GET /api/checklists?planId={id}`).
2. Para crear un ítem: el actor envía `planId`, `criterio`, `orden` y `obligatorio` (`POST /api/checklists`); el resultado inicia en `PENDIENTE`.
3. El sistema valida que el plan exista y que el `criterio` no esté vacío.
4. El sistema guarda el ítem con `orden` dentro del checklist.
5. Para actualizar un ítem (criterio o resultado): el actor envía los cambios (`PUT /api/checklists/{id}`); al registrar un resultado se fija `fechaRegistro` y `registradoPorId`.
6. Para eliminar un ítem: el actor confirma (`DELETE /api/checklists/{id}`).

## Flujos alternativos

- **3a. Plan inexistente:** el sistema rechaza la creación (404).
- **3b. Criterio vacío:** el sistema devuelve error de validación (400).
- **5a. Resultado `NO_CUMPLE`:** el sistema puede sugerir la creación de un hallazgo (fuera del alcance automático de este caso de uso).
- **Cualquiera. Permiso insuficiente:** el sistema responde 403.

## Endpoints relacionados

| Método | Ruta | Permiso |
|---|---|---|
| GET | `/api/checklists?planId={id}` | `CHECKLIST_GESTIONAR` |
| GET | `/api/checklists/{id}` | `CHECKLIST_GESTIONAR` |
| POST | `/api/checklists` | `CHECKLIST_GESTIONAR` |
| PUT | `/api/checklists/{id}` | `CHECKLIST_GESTIONAR` |
| DELETE | `/api/checklists/{id}` | `CHECKLIST_GESTIONAR` |

## Reglas de negocio

- Todo ítem pertenece a un plan (`planId` obligatorio).
- El campo `criterio` es obligatorio.
- `orden` determina la posición del ítem dentro del checklist del plan.
- Al pasar un ítem de `PENDIENTE` a un resultado, se registran `fechaRegistro` y `registradoPorId`.

## Modelo y documentación relacionada

- Modelo: `docs/modelos/checklist.md`
- Depende de: `docs/casos-de-uso/caso-uso-gestionar-plan-auditoria.md`