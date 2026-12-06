# AGENTS.md

Guía para agentes de código en este repositorio.

## Proyecto

**BunnyAuditoriasInternas** — Sistema de auditorías internas de Bunny. Monorepo con dos proyectos:

- `backend/` — API Spring Boot 4.2.0 (Java 21, PostgreSQL 17, Maven)
- `frontend/` — Cliente web Vite + React + TypeScript + Tailwind CSS 4

### Dependencias del backend

- **Apache POI 5.4.1** (`poi-ooxml`) - Generación/lectura de archivos Excel (.xlsx). Usar siempre el paquete `poi-ooxml` (no solo `poi`) para soportar formato OOXML moderno.

## Comandos

### Backend (desde `backend/`)

| Acción | Comando |
|---|---|
| Compilar y probar | `mvn test` |
| Compilar sin pruebas | `mvn package -DskipTests` |
| Ejecutar la app | `mvn spring-boot:run` (puerto 8080) |
| Empaquetar JAR | `mvn package` |

### Frontend (desde `frontend/`)

| Acción | Comando |
|---|---|
| Desarrollo | `pnpm run dev` (puerto 5173) |
| Compilar | `pnpm run build` |
| Verificar | `pnpm run lint` |

### Turborepo (desde la raíz del repositorio)

| Acción | Comando |
|---|---|
| Desarrollo (todo) | `pnpm run turbo:dev` |
| Compilar (todo) | `pnpm run turbo:build` |
| Lint (todo) | `pnpm run turbo:lint` |
| Pruebas (todo) | `pnpm run turbo:test` |

El monorepo usa **pnpm** (workspaces declaradas en `pnpm-workspace.yaml`) y Turborepo para orquestar tareas. Los scripts raíz usan el prefijo `turbo:` porque los nombres planos (`build`, `lint`, …) entrarían en conflicto con las tareas de Turborepo. La caché de Turborepo se guarda en `.turbo/` (ignorada por git). El lockfile `pnpm-lock.yaml` se versiona.

## Configuración

- `backend/src/main/resources/application.properties` → configuración general (versionada).
- `backend/src/main/resources/application-local.properties` → URL/usuario/contraseña de BD (NO versionada, excluida por `.gitignore`).
- La base de datos ya está configurada y lista: PostgreSQL 17 en `localhost:5432`, BD `auditorias_internas` creada y conectada desde `application-local.properties` (perfil `local`). No hace falta recrearla ni volver a ejecutar `createdb`; solo verifica que PostgreSQL esté corriendo antes de arrancar la app.

**AVISO: Nunca** incluyas credenciales, tokens ni contraseñas en archivos versionados. Si necesitas nuevas variables de entorno, referencialas en `application.properties` con `${NOMBRE_VARIABLE}` y documenta su valor en el README.

## Convenciones

- Clases y paquetes del backend en español (nombre de dominio), nombres de clases en PascalCase, métodos/variables en minúsculas.
- Mantener pruebas al añadir lógica de negocio.
- El trabajo se hace en `dev` y `features`; los cambios solo llegan a `main` (producción) después de pasar todas las verificaciones.

## Índice de código y ADRs (MCP)

El repositorio está indexado con una herramienta MCP de código (proyecto `D-Proyectos-BunnyAuditoriasInternas`) y con memoria de ADRs (`docs/adr/` + almacenamiento MCP).

- **Consultar el índice**: antes de cambios relevantes, usar las herramientas de búsqueda/trazabilidad (`search_graph`, `query_graph`, `trace_path`, `get_architecture`) para entender dependencias, impacto y arquitectura.
- **Reindexar**: relanzar el indexado completo cuando haya cambios estructurales (nuevos paquetes, módulos) o cuando el index esté desactualizado.
- **Crear un ADR nuevo**: cuando se tome una decisión de arquitectura no trivial, registrarla en `docs/adr/` (y persistirla en la memoria MCP con `manage_adr`).

Estas acciones (consultar/reindexar el índice, crear ADRs) se hacen **siempre cuando el usuario las pida explícitamente**; no se ejecutan por iniciativa propia.

## Java / Maven

- El Java (JDK 21) y Maven usados son los instalados en Windows, no los del WSL (que no tienen Java): `java` → `C:\Program Files\Java\jdk-21.0.11\bin\java.exe` (en WSL/bash: `/mnt/c/Program Files/Java/jdk-21.0.11/bin/java.exe`) y `mvn` → `D:\Programas\maven-mvnd-1.0.5-windows-amd64\maven-mvnd-1.0.5-windows-amd64\mvn\bin\mvn.cmd` (en WSL/bash: `/mnt/d/Programas/maven-mvnd-1.0.5-windows-amd64/maven-mvnd-1.0.5-windows-amd64/mvn/bin/mvn.cmd`).
- Al ejecutarse en WSL, correr los comandos Maven vía `cmd.exe` (`cmd.exe /c "mvn ..."`), no en bash del WSL.

## Git

- El git usado es el instalado en Windows: `E:\Programas\Git\cmd\git.exe` (en WSL/bash: `/mnt/e/Programas/Git/cmd/git.exe`). La identidad (`user.name`/`user.email`) y las credenciales (GitHub CLI como helper) ya están configuradas en el perfil de Windows; no las modifiques.
- Un commit = un cambio lógico atómico (no mezclar configuración, código y docs en el mismo commit salvo que pertenezcan al mismo cambio).
- Mensajes de commit en inglés o español con prefijo semántico (`feat:`, `fix:`, `docs:`, `refactor:`, `test:`), en imperativo y describiendo el qué.
- Flujo de ramas:
  - `dev` → donde se desarrolla cada feature (rama de trabajo diaria; se corta desde ella).
  - `features` → para features ya probadas y con todas las verificaciones superadas; se crea desde `dev` con `git checkout -b features dev`.
  - `main` → producción; no se commitea directamente.
  - Push solo tras pasar la verificación (sección anterior).
- No subir `node_modules/`, `target/`, `.turbo/`, `application-local.properties` ni ninguna credencial.

## Verificación antes de subir cambios

1. Backend: `mvn test` debe pasar sin errores.
2. Frontend: `pnpm run build` debe compilar sin errores.
3. Revisar `git status`: no debe haber archivos de configuración local ni credenciales staged.
4. Push solo tras verificar.