# Caso de uso específico 14 — Gestionar roles

## Actores (permisos)

- `ROLES_GESTIONAR` — Gestionar roles y permisos

## Descripción

Permite administrar los **roles** del sistema y la **composición de permisos** que porta cada rol. El rol es el contenedor de permisos (el enum `Permiso`): al asignar un rol a un usuario, ese usuario adquiere los permisos del rol. Es el caso de uso que define qué capacidades (actores de los demás casos de uso) tiene cada perfil.

> Nota: el modelo `Rol` ya existe (`backend/.../models/Rol.java`) con `nombre` y `tipoPermiso` (CSV de códigos de permiso), y hay un `RolController` y un `RolSeeder` (roles ADMIN y USER sembrados). Este caso de uso se apoya en esos componentes.

## Precondiciones

- El actor debe poseer `ROLES_GESTIONAR`.
- Los códigos de permiso deben existir en el enum `Permiso` (catálogo en código).

## Postcondiciones

- **Éxito:** el rol queda creado/actualizado/eliminado con su lista de permisos.
- **Mínima garantía:** si la operación falla, no se modifica el rol.

## Flujo principal

1. El actor lista los roles (`GET /api/roles`) con `ROLES_GESTIONAR`.
2. El actor consulta el detalle de un rol (`GET /api/roles/{id}`).
3. Para crear: el actor envía `nombre` y `tipoPermiso` (códigos separados por coma) (`POST /api/roles`).
4. El sistema valida que cada código de `tipoPermiso` exista en el enum `Permiso` y que `nombre` sea único.
5. El sistema guarda el rol con sus permisos (ordenados alfabéticamente).
6. Para editar: el actor envía los cambios (`PUT /api/roles/{id}`), incluyendo modificar la lista de permisos.
7. Para eliminar: el actor confirma (`DELETE /api/roles/{id}`), si ningún usuario lo usa.

## Flujos alternativos

- **4a. Código de permiso inexistente:** el sistema rechaza la operación (validación del CSV contra el enum).
- **4b. Rol duplicado por nombre:** el sistema rechaza la creación (409).
- **7a. Rol usado por usuarios:** el sistema impide la eliminación física o exige reasignar los usuarios.
- **Cualquiera. Permiso insuficiente:** el sistema responde 403.

## Endpoints relacionados

| Método | Ruta | Permiso |
|---|---|---|
| GET | `/api/roles` | `ROLES_GESTIONAR` |
| GET | `/api/roles/{id}` | `ROLES_GESTIONAR` |
| POST | `/api/roles` | `ROLES_GESTIONAR` |
| PUT | `/api/roles/{id}` | `ROLES_GESTIONAR` |
| DELETE | `/api/roles/{id}` | `ROLES_GESTIONAR` |

## Reglas de negocio

- `tipoPermiso` almacena los códigos del enum `Permiso` separados por coma, ordenados alfabéticamente (ver ADR-002).
- Los roles básicos **ADMIN** (todos los permisos) y **USER** (consulta y trabajo propio) se siembran de forma idempotente con `RolSeeder`.
- El resto de roles (auditor líder, responsable del programa, auditado, etc.) se crean en runtime desde este caso de uso.
- Al integrar Spring Security, `tipoPermiso` se mapea a `GrantedAuthority` (una autoridad por código).

## Modelo y documentación relacionada

- Modelo existente: `backend/src/main/java/com/bunny/auditoriasinternas/models/Rol.java`
- Catálogo de permisos: `backend/src/main/java/com/bunny/auditoriasinternas/models/Permiso.java`
- Seeder: `backend/src/main/java/com/bunny/auditoriasinternas/RolSeeder.java`
- Controller: `backend/src/main/java/com/bunny/auditoriasinternas/controllers/RolController.java`
- ADR: `docs/adr/002-modelo-autorizacion-permisos-iso-19011.md`
- Se relaciona con: `docs/casos-de-uso/caso-uso-gestionar-usuarios.md`