# ADR-002: Modelo de autorización y catálogo de permisos (ISO 19011)

- **Estado**: Aceptado
- **Fecha**: 2026-12-27
- **Decisores**: equipo del proyecto
- **Relaciona**: ADR-001 (decisiones de arquitectura iniciales)

## Contexto

El sistema requiere control de acceso por roles para el proceso de auditoría interna. La referencia normativa es **ISO 19011** (Directrices para la auditoría de sistemas de gestión), que define los participantes del proceso (responsable del programa, auditor líder, auditor, auditado) y las fases (planificación, ejecución, informe, seguimiento).

El modelo inicial `Rol` ya existía con dos campos (`nombre`, `tipoPermiso`), y se buscaba no reinventar componentes genéricos de autenticación/validación.

## Decisiones

### 1. Catálogo de permisos como enum

- Los permisos se definen en el enum `models/Permiso.java`, derivado de ISO 19011 y agrupados por fase del proceso: gestión del programa, planificación, ejecución, informe y cierre, seguimiento/mejora y administración (26 permisos).
- El **nombre de la constante es el código** del permiso; cada uno lleva una descripción en español.
- No se crea una tabla `permiso` por ahora: el catálogo vive en código y se valida en compilación.

### 2. Almacenamiento de permisos por rol

- `Rol.tipoPermiso` almacena los códigos separados por comas, ordenados alfabéticamente (p. ej. `AUDITORIA_VER,PLAN_VER,...`).
- La columna se amplía a **1000 caracteres** para admitir la lista completa (ADMIN lleva los 26 códigos).
- Este formato mapea directamente a `GrantedAuthority` cuando se integre Spring Security (una autoridad por código), sin cambiar el modelo.

### 3. Roles básicos sembrados al iniciar

- Un `CommandLineRunner` (`RolSeeder`) siembra de forma **idempotente** (solo si no existe por nombre) los roles básicos:
  - **ADMIN**: todos los permisos del catálogo.
  - **USER**: permisos de consulta y trabajo propio (ver auditorías/planes/informes, subir evidencias, crear/editar hallazgos, gestionar sus acciones correctivas).
- Los demás roles (auditor líder, responsable del programa, auditado, etc.) se crean en runtime desde `POST /rol`.

### 4. Validación en el frontend con zod

- Se adopta **zod** (v4) como esquema de validación del frontend, en `frontend/src/validators/`.
- Los esquemas reflejan las restricciones del DTO backend (`RolDto`): `nombre` obligatorio ≤ 100, `tipoPermiso` obligatorio ≤ 1000.
- Regla general: el frontend valida para UX; el backend valida en la frontera HTTP (fuente de verdad).

### 5. Autenticación (decisión diferida)

- Se usará `spring-boot-starter-security` cuando se implemente el login.
- Si la organización dispone de un Identity Provider (Keycloak, Azure AD, etc.), se preferirá `oauth2-resource-server`/`oauth2-login` antes que login propio.

## Consecuencias

- El catálogo en código da tipos seguros y refactorización asistida; el costo es que añadir un permiso requiere desplegar (aceptable en fase inicial).
- El string CSV en `tipo_permiso` evita joins y tablas intermedias, pero la validación de códigos debe hacerse al leer (o mapear a `Permiso` en la capa de servicio).
- El seeder idempotente evita duplicados en reinicios y permite evolucionar los permisos de ADMIN/USER sin migraciones manuales.
- Mantener zod y Jakarta Validation alineados exige actualizar ambos lados cuando cambie un límite (como ocurrió con el paso de 100 → 1000 en `tipoPermiso`).