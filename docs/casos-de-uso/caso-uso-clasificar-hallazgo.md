# Caso de uso específico 8 — Clasificar hallazgo

## Actores (permisos)

- `HALLAZGO_CLASIFICAR` — Clasificar hallazgos como mayores/menores (auditor líder)

## Descripción

Permite al **auditor líder** clasificar un hallazgo como **mayor** o **menor**. Es una decisión de control de calidad de la auditoría (ISO 19011): la clasificación de la no conformidad la realiza el responsable de la auditoría. Este caso de uso extiende la gestión de hallazgos (caso de uso 7) con una operación específica reservada al líder.

## Precondiciones

- Debe existir un **hallazgo** (ver caso de uso 7).
- El actor debe poseer `HALLAZGO_CLASIFICAR` y, en la práctica, ser el **auditor líder** de la auditoría a la que pertenece el hallazgo (regla de aplicación).

## Postcondiciones

- **Éxito:** el hallazgo queda con su `clasificacion` (`MAYOR` o `MENOR`) fijada.
- **Mínima garantía:** si la operación falla, el hallazgo conserva su clasificación anterior (o nula).

## Flujo principal

1. El actor localiza el hallazgo a clasificar (`GET /api/hallazgos/{id}` con `HALLAZGO_VER`).
2. El actor ejecuta la clasificación (`PATCH /api/hallazgos/{id}/clasificar`) con `HALLAZGO_CLASIFICAR`, enviando `MAYOR` o `MENOR`.
3. El sistema verifica que el actor sea el auditor líder de la auditoría del hallazgo.
4. El sistema fija `clasificacion` y actualiza `fechaActualizacion`.
5. El sistema devuelve el hallazgo clasificado.

## Flujos alternativos

- **3a. Hallazgo inexistente:** el sistema responde 404.
- **3b. Actor no es auditor líder:** el sistema responde 403 (aunque posea el permiso, la regla de líder se aplica).
- **3c. Clasificación inválida:** el sistema devuelve error de validación (400).
- **2. Permiso insuficiente:** el sistema responde 403.

## Endpoints relacionados

| Método | Ruta | Permiso |
|---|---|---|
| PATCH | `/api/hallazgos/{id}/clasificar` | `HALLAZGO_CLASIFICAR` |

## Reglas de negocio

- Solo el **auditor líder** puede clasificar (coherente con la descripción del permiso).
- La clasificación aplica a no conformidades; para `OBSERVACION` u `OPORTUNIDAD_MEJORA` la clasificación mayor/menor puede no aplicar (decisión de negocio: permitir nula).
- La clasificación es reversible por el líder (puede re-clasificar).

## Modelo y documentación relacionada

- Modelo: `docs/modelos/hallazgo.md`
- Depende de: `docs/casos-de-uso/caso-uso-gestionar-hallazgo.md`