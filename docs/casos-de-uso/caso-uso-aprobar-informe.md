# Caso de uso específico 10 — Aprobar informe

## Actores (permisos)

- `INFORME_APROBAR` — Aprobar y firmar el informe de auditoría

## Descripción

Permite **aprobar y firmar** el informe de auditoría, cerrando su ciclo de vida documental (ISO 19011, 6.6). La aprobación formaliza que el informe refleja los resultados acordados de la auditoría. Este caso de uso extiende la gestión de informes (caso de uso 9).

## Precondiciones

- Debe existir un **informe** en estado `REDACTADO` (ver caso de uso 9).
- El actor debe poseer `INFORME_APROBAR`.

## Postcondiciones

- **Éxito:** el informe queda en estado `APROBADO` con `aprobadoPorId` y `fechaAprobacion` fijados.
- **Mínima garantía:** si la operación falla, el informe mantiene su estado anterior.

## Flujo principal

1. El actor localiza el informe a aprobar (`GET /api/informes/{id}` con `INFORME_VER`).
2. El actor ejecuta la aprobación (`PATCH /api/informes/{id}/aprobar`) con `INFORME_APROBAR`.
3. El sistema verifica que el informe exista y esté en estado `REDACTADO`.
4. El sistema fija `estado = APROBADO`, `aprobadoPorId` (actor) y `fechaAprobacion = ahora`.
5. El sistema devuelve el informe aprobado.

## Flujos alternativos

- **3a. Informe inexistente:** el sistema responde 404.
- **3b. Informe en `BORRADOR`:** el sistema exige completarlo/redactarlo antes de aprobar (409).
- **3c. Informe ya aprobado:** el sistema responde 409 y no vuelve a firmar.
- **2. Permiso insuficiente:** el sistema responde 403.

## Endpoints relacionados

| Método | Ruta | Permiso |
|---|---|---|
| PATCH | `/api/informes/{id}/aprobar` | `INFORME_APROBAR` |

## Reglas de negocio

- La aprobación es la firma formal del informe; una vez `APROBADO`, el informe no se edita.
- `aprobadoPorId` y `fechaAprobacion` se fijan automáticamente en el momento de la aprobación.
- La aprobación del informe no cierra automáticamente la auditoría; el cierre de la auditoría es el caso de uso 5 (`AUDITORIA_CERRAR`).

## Modelo y documentación relacionada

- Modelo: `docs/modelos/informe.md`
- Depende de: `docs/casos-de-uso/caso-uso-gestionar-informe.md`