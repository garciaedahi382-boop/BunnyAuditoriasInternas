# Caso de uso específico 5 — Cerrar auditoría

## Actores (permisos)

- `AUDITORIA_CERRAR` — Cerrar formalmente una auditoría

## Descripción

Permite el **cierre formal de una auditoría**, que es un evento de control del proceso ISO 19011: al cerrarse, la auditoría deja de ser editable y queda registrada la fecha de cierre. Es la conclusión del ciclo de ejecución.

## Precondiciones

- Debe existir una **auditoría** en estado `EN_CURSO` (o `PLANIFICADA` según política; normalmente se cierra tras la ejecución).
- El actor debe poseer `AUDITORIA_CERRAR`.

## Postcondiciones

- **Éxito:** la auditoría queda en estado `CERRADA` con `fechaCierre` fijada.
- **Mínima garantía:** si la operación falla, la auditoría mantiene su estado anterior.

## Flujo principal

1. El actor localiza la auditoría a cerrar (`GET /api/auditorias/{id}` con `AUDITORIA_VER`).
2. El actor ejecuta el cierre (`PATCH /api/auditorias/{id}/cerrar`) con `AUDITORIA_CERRAR`.
3. El sistema verifica que la auditoría exista y sea cerrable.
4. El sistema fija `estado = CERRADA` y `fechaCierre = ahora`.
5. El sistema devuelve la auditoría cerrada.

## Flujos alternativos

- **3a. Auditoría inexistente:** el sistema responde 404.
- **3b. Auditoría ya cerrada:** el sistema responde 409 (conflicto) y no vuelve a fijar la fecha.
- **3c. Auditoría cancelada:** el sistema impide el cierre (no aplica).
- **2. Permiso insuficiente:** el sistema responde 403.

## Endpoints relacionados

| Método | Ruta | Permiso |
|---|---|---|
| PATCH | `/api/auditorias/{id}/cerrar` | `AUDITORIA_CERRAR` |

## Reglas de negocio

- El cierre es **formal e irreversible** desde la perspectiva de edición: una vez `CERRADA`, la auditoría no se edita (ver caso de uso 4, regla de edición).
- `fechaCierre` se fija automáticamente en el momento del cierre.
- El cierre no elimina ni bloquea los hallazgos/acciones correctivas asociados, que continúan su ciclo de seguimiento.

## Modelo y documentación relacionada

- Modelo: `docs/modelos/auditoria.md`
- Depende de: `docs/casos-de-uso/caso-uso-gestionar-auditoria.md`