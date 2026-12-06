# ADR-001: Decisiones de arquitectura iniciales de BunnyAuditoriasInternas

- **Estado**: Aceptado
- **Fecha**: 2026-12-05
- **Decisores**: equipo del proyecto

## Contexto

Sistema de auditorías internas de Bunny. Monorepo con dos proyectos que deben crecer de forma coordinada (API de auditorías + cliente web), con necesidad de generar/leer reportes Excel, y un equipo pequeño que trabaja con agentes de código.

## Decisiones

### 1. Stack

- **Backend**: Spring Boot 4.2.0 · Java 21 · PostgreSQL 17 · Maven.
- **Frontend**: Vite + React + TypeScript + Tailwind CSS 4.
- **Monorepo**: pnpm (workspaces) + Turborepo (caché y pipeline). Scripts raíz con prefijo `turbo:` para evitar colisión de nombres.

### 2. Estructura de paquetes del backend

Paquetes por responsabilidad, en plural y en español:

- `models/` → entidades JPA.
- `dtos/` → objetos de transferencia (validados en la frontera HTTP).
- `controllers/` → `@RestController` (API REST).
- `repositories/` → `JpaRepository`.

Nombres de clases en PascalCase; métodos/variables en minúsculas.

### 3. DTOs y validación

- Los DTOs son `record` inmutables (Java 21).
- Validación con Jakarta Validation (`@NotBlank`, `@Size`, etc.) reflejando las restricciones de la entidad.
- Conversión entidad → DTO mediante método de fábrica estático `desdeEntity(Rol)`, sin mappers extra por ahora.

### 4. Reportes Excel

- **Apache POI 5.4.1**, siempre el artefacto `poi-ooxml` (nunca solo `poi`) para soportar OOXML moderno (.xlsx).

### 5. Configuración y secretos

- Configuración general versionada en `application.properties`.
- Credenciales/BD exclusivas de `application-local.properties`, NO versionada (`.gitignore`).
- Nuevas variables de entorno se referencian como `${NOMBRE_VARIABLE}` en `application.properties` y se documentan en el README.

### 6. Flujo de ramas

- `dev` → desarrollo diario (se corta desde ella).
- `features` → features ya probadas y con verificaciones superadas; se crea desde `dev`.
- `main` → producción; no se commitea directamente.
- Push solo tras verificación (`mvn test`, `pnpm run turbo:build`, `pnpm run turbo:lint`).

### 7. Pruebas

- Mantener pruebas al añadir lógica de negocio.
- Un commit = un cambio lógico atómico, con prefijo semántico y mensaje en imperativo.

## Consecuencias

- La separación por responsabilidad facilita añadir nuevas entidades sin acoplarlas.
- Los `record` con validación reducen código repetido y hacen explícitas las reglas en la frontera HTTP.
- Las restricciones de credenciales evitan filtrar secretos al repositorio.
- El flujo de ramas protege `main` y da trazabilidad feature → producción.