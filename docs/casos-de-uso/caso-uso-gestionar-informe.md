# Caso de uso específico 9 — Gestionar informe

## Actores (permisos)

- `INFORME_VER` — Ver informes de auditoría
- `INFORME_REDACTAR` — Redactar el acta o informe de auditoría

## Descripción

Permite redactar y mantener el **informe o acta de auditoría** (ISO 19011, 6.6: preparación del informe de auditoría). El informe documenta los resultados de la auditoría, los hallazgos y las conclusiones. Hay un informe por auditoría (relación 1:1).

## Precondiciones

- Debe existir una **auditoría** (ver caso de uso 4).
- El actor debe poseer `INFORME_REDACTAR` para redactar/editar, o `INFORME_VER` para consultar.

## Postcondiciones

- **Éxito:** el informe queda creado/editado con su contenido y estado.
- **Mínima garantía:** si la operación falla, no se modifica el informe.

## Flujo principal

1. El actor lista los informes (`GET /api/informes?auditoriaId={id}`) con `INFORME_VER`.
2. El actor consulta el detalle (`GET /api/informes/{id}`).
3. Para iniciar/redactar: el actor envía `auditoriaId` y `titulo` (`POST /api/informes`) con `INFORME_REDACTAR`; el informe nace en estado `BORRADOR`.
4. El sistema valida que la auditoría exista y no tenga ya un informe (relación 1:1).
5. El sistema guarda el informe y registra `redactadoPorId` (actor).
6. Para editar el contenido: el actor envía los cambios (`PUT /api/informes/{id}`) con `INFORME_REDACTAR`; al completar la redacción el estado pasa a `REDACTADO`.

## Flujos alternativos

- **4a. Auditoría inexistente:** el sistema rechaza la creación (404).
- **4b. La auditoría ya tiene informe:** el sistema impide crear un segundo informe (409).
- **6a. Informe ya aprobado:** el sistema impide la edición (el informe aprobado no se modifica; ver caso de uso 10).
- **Cualquiera. Permiso insuficiente:** el sistema responde 403.

## Endpoints relacionados

| Método | Ruta | Permiso |
|---|---|---|
| GET | `/api/informes?auditoriaId={id}` | `INFORME_VER` |
| GET | `/api/informes/{id}` | `INFORME_VER` |
| POST | `/api/informes` | `INFORME_REDACTAR` |
| PUT | `/api/informes/{id}` | `INFORME_REDACTAR` |

## Reglas de negocio

- Hay **un informe por auditoría** (`auditoriaId` único).
- Estados: `BORRADOR` → `REDACTADO` → `APROBADO` (la aprobación es el caso de uso 10).
- La edición solo es posible mientras el informe no esté `APROBADO`.

## Modelo y documentación relacionada

- Modelo: `docs/modelos/informe.md`
- Depende de: `docs/casos-de-uso/caso-uso-gestionar-auditoria.md`
- Se complementa con: `docs/casos-de-uso/caso-uso-aprobar-informe.md`