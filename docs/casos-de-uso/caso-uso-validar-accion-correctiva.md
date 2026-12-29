# Caso de uso específico 12 — Validar acción correctiva

## Actores (permisos)

- `ACCION_VALIDAR` — Validar la eficacia de las acciones correctivas (auditor)

## Descripción

Permite al **auditor** verificar la **eficacia** de una acción correctiva ejecutada (ISO 19011, 6.6: seguimiento y verificación de la eficacia de las acciones tomadas). Es el cierre del ciclo de mejora: la acción se marca `EFICAZ` o `NO_EFICAZ` según la verificación. Este caso de uso extiende la gestión de acciones correctivas (caso de uso 11).

## Precondiciones

- Debe existir una **acción correctiva** en estado `PENDIENTE_VALIDACION` (ver caso de uso 11).
- El actor debe poseer `ACCION_VALIDAR` y, en la práctica, ser el **auditor** correspondiente (regla de aplicación).

## Postcondiciones

- **Éxito:** la acción queda en estado `EFICAZ` o `NO_EFICAZ` con `validadoPorId` y `fechaValidacion` fijados.
- **Mínima garantía:** si la operación falla, la acción mantiene su estado anterior.

## Flujo principal

1. El actor localiza la acción a validar (`GET /api/acciones-correctivas/{id}` con `ACCION_CORRECTIVA_VER`).
2. El actor ejecuta la validación (`PATCH /api/acciones-correctivas/{id}/validar`) con `ACCION_VALIDAR`, enviando el resultado (`EFICAZ` o `NO_EFICAZ`) y una observación.
3. El sistema verifica que la acción exista y esté en estado `PENDIENTE_VALIDACION`.
4. El sistema fija `estado`, `validadoPorId` (actor) y `fechaValidacion = ahora`.
5. El sistema devuelve la acción validada.

## Flujos alternativos

- **3a. Acción inexistente:** el sistema responde 404.
- **3b. Acción no en `PENDIENTE_VALIDACION`:** el sistema exige que el auditado la haya marcado como ejecutada antes (409).
- **3c. Resultado inválido:** el sistema devuelve error de validación (400).
- **3d. Resultado `NO_EFICAZ`:** el sistema sugiere (fuera de alcance automático) la apertura de una nueva acción correctiva.
- **2. Permiso insuficiente:** el sistema responde 403.

## Endpoints relacionados

| Método | Ruta | Permiso |
|---|---|---|
| PATCH | `/api/acciones-correctivas/{id}/validar` | `ACCION_VALIDAR` |

## Reglas de negocio

- La validación la realiza el **auditor**, coherente con la descripción del permiso.
- Solo se valida una acción en estado `PENDIENTE_VALIDACION`.
- `EFICAZ` cierra la acción; `NO_EFICAZ` requiere replantear la acción (nuevo hallazgo/acción).
- `validadoPorId` y `fechaValidacion` se fijan automáticamente.

## Modelo y documentación relacionada

- Modelo: `docs/modelos/accion-correctiva.md`
- Depende de: `docs/casos-de-uso/caso-uso-gestionar-accion-correctiva.md`