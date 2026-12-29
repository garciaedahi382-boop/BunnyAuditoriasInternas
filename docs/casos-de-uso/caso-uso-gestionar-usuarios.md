# Caso de uso específico 13 — Gestionar usuarios

## Actores (permisos)

- `USUARIOS_GESTIONAR` — Gestionar usuarios

## Descripción

Permite administrar los **usuarios** del sistema: crear, editar, activar/desactivar y eliminar cuentas, y asignar a cada usuario un **rol** (que a su vez porta los permisos). Es un caso de uso transversal de administración: habilita a los demás casos de uso al garantizar que los actores (usuarios con sus permisos) existan.

> Nota: el modelo `Usuario` ya existe (`backend/.../models/Usuario.java`) con los campos `usuario`, `password` y `rol`. Este caso de uso se apoya en ese modelo.

## Precondiciones

- El actor debe poseer `USUARIOS_GESTIONAR`.
- Para asignar rol, debe existir el `Rol` destino (ver caso de uso 14).

## Postcondiciones

- **Éxito:** el usuario queda creado/actualizado/eliminado con su rol asignado.
- **Mínima garantía:** si la operación falla, no se modifica el usuario.

## Flujo principal

1. El actor lista los usuarios (`GET /api/usuarios`) con `USUARIOS_GESTIONAR`.
2. El actor consulta el detalle de un usuario (`GET /api/usuarios/{id}`).
3. Para crear: el actor envía `usuario`, `password` y `rolId` (`POST /api/usuarios`).
4. El sistema valida unicidad de `usuario` y existencia del rol.
5. El sistema guarda el usuario con su rol.
6. Para editar: el actor envía los cambios (`PUT /api/usuarios/{id}`), incluyendo cambio de rol.
7. Para eliminar/desactivar: el actor confirma (`DELETE /api/usuarios/{id}` o PATCH de estado).

## Flujos alternativos

- **4a. Usuario duplicado:** el sistema rechaza la creación (409).
- **4b. Rol inexistente:** el sistema rechaza la asignación (404).
- **7a. Usuario con datos asociados** (auditorías, hallazgos, acciones): el sistema impide la eliminación física o exige reasignar/desactivar.
- **Cualquiera. Permiso insuficiente:** el sistema responde 403.

## Endpoints relacionados

| Método | Ruta | Permiso |
|---|---|---|
| GET | `/api/usuarios` | `USUARIOS_GESTIONAR` |
| GET | `/api/usuarios/{id}` | `USUARIOS_GESTIONAR` |
| POST | `/api/usuarios` | `USUARIOS_GESTIONAR` |
| PUT | `/api/usuarios/{id}` | `USUARIOS_GESTIONAR` |
| DELETE | `/api/usuarios/{id}` | `USUARIOS_GESTIONAR` |

## Reglas de negocio

- El campo `usuario` es único.
- `password` se almacena con hash (no en claro); al integrar Spring Security se usará `PasswordEncoder`.
- Cada usuario tiene exactamente un rol (`rol` ManyToOne).
- La autenticación (login) es un caso de uso futuro (ver ADR-002, decisión diferida).

## Modelo y documentación relacionada

- Modelo existente: `backend/src/main/java/com/bunny/auditoriasinternas/models/Usuario.java`
- Se relaciona con: `docs/casos-de-uso/caso-uso-gestionar-roles.md`