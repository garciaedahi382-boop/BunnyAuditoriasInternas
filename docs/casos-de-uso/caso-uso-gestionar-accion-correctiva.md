# Caso de uso específico 11 — Gestionar acción correctiva

## Actores (permisos)

- `ACCION_CORRECTIVA_VER` — Ver acciones correctivas
- `ACCION_CORRECTIVA_GESTIONAR` — Crear y actualizar acciones correctivas (auditado)

## Descripción

Permite crear y mantener las **acciones correctivas** derivadas de los hallazgos, como parte del seguimiento y la mejora (ISO 19011, 6.6). Las gestiona el **auditado** (responsable de ejecutar la acción), con fecha límite y estado de avance.

## Precondiciones

- Debe existir un **hallazgo** (ver caso de uso 7).
- El responsable debe existir como `Usuario`.
- El actor debe poseer `ACCION_CORRECTIVA_GESTIONAR` para crear/actualizar, o `ACCION_CORRECTIVA_VER` para consultar.

## Postcondiciones

- **Éxito:** la acción correctiva queda creada/actualizada con su responsable y estado.
- **Mínima garantía:** si la operación falla, no se modifica la acción.

## Flujo principal

1. El actor lista las acciones de un hallazgo (`GET /api/acciones-correctivas?hallazgoId={id}`) con `ACCION_CORRECTIVA_VER`.
2. El actor consulta el detalle (`GET /api/acciones-correctiva/{id}`).
3. Para crear: el actor envía los datos (`POST /api/acciones-correctivas`) con `ACCION_CORRECTIVA_GESTIONAR`, incluyendo `hallazgoId`, `descripcion`, `responsableId` y `fechaLimite`.
4. El sistema valida el hallazgo destino, el responsable y la fecha límite.
5. El sistema guarda la acción con estado `PENDIENTE`.
6. Para actualizar: el actor envía los cambios (`PUT /api/acciones-correctivas/{id}`) con `ACCION_CORRECTIVA_GESTIONAR`, avanzando el estado (p. ej. a `EN_EJECUCION`) y registrando observaciones.

## Flujos alternativos

- **4a. Hallazgo inexistente:** el sistema rechaza la creación (404).
- **4b. Responsable inexistente:** el sistema rechaza la operación.
- **6a. Acción en validación o cerrada:** el sistema impide la edición una vez enviada a validación o cerrada (ver caso de uso 12).
- **Cualquiera. Permiso insuficiente:** el sistema responde 403.

## Endpoints relacionados

| Método | Ruta | Permiso |
|---|---|---|
| GET | `/api/acciones-correctivas?hallazgoId={id}` | `ACCION_CORRECTIVA_VER` |
| GET | `/api/acciones-correctivas/{id}` | `ACCION_CORRECTIVA_VER` |
| POST | `/api/acciones-correctivas` | `ACCION_CORRECTIVA_GESTIONAR` |
| PUT | `/api/acciones-correctivas/{id}` | `ACCION_CORRECTIVA_GESTIONAR` |

## Reglas de negocio

- Toda acción correctiva nace de un hallazgo (`hallazgoId` obligatorio).
- La gestiona el **auditado** (responsable), coherente con la descripción del permiso.
- `fechaLimite` es obligatoria.
- Estado inicial: `PENDIENTE`. La validación de eficacia es el caso de uso 12.

## Modelo y documentación relacionada

- Modelo: `docs/modelos/accion-correctiva.md`
- Depende de: `docs/casos-de-uso/caso-uso-gestionar-hallazgo.md`
- Se complementa con: `docs/casos-de-uso/caso-uso-validar-accion-correctiva.md`