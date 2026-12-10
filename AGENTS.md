# AGENTS.md

Guía para agentes de código en **BunnyAuditoriasInternas** — monorepo pnpm + Turborepo.

## Proyectos

| Ruta | Stack |
|---|---|
| `backend/` | Spring Boot 4.2.0 · Java 21 · PostgreSQL 17 · Maven · Apache POI `poi-ooxml` 5.4.1 (siempre `poi-ooxml`, nunca solo `poi`) |
| `frontend/` | Vite · React · TypeScript · Tailwind CSS 4 · Lucide React (iconos) |

Scripts raíz con prefijo `turbo:` (evitan colisión con tareas). Caché Turborepo en `.turbo/` (ignorada); lockfile `pnpm-lock.yaml` versionado.

## Comandos

| Acción | Comando |
|---|---|
| Backend | `mvn test` · `mvn package -DskipTests` · `mvn spring-boot:run` (puerto 8080) · `mvn package` (JAR) |
| Frontend | `pnpm run dev` (puerto 5173) · `pnpm run build` · `pnpm run lint` |
| Todo (raíz) | `pnpm run turbo:dev` · `turbo:build` · `turbo:lint` · `turbo:test` |

## Configuración y secretos

- `application.properties` (versionada) → configuración general. Nuevas env vars como `${NOMBRE_VARIABLE}` y documentar en README.
- `application-local.properties` (NO versionada) → credenciales de BD. **Nunca** versionar credenciales, tokens ni contraseñas.
- BD ya configurada: PostgreSQL 17 en `localhost:5432`, DB `auditorias_internas`, conectada por perfil `local`. Solo verificar que PostgreSQL corre antes de arrancar la app.

## Convenciones

- Backend: paquetes por responsabilidad, en plural y español (`models/`, `dtos/`, `controllers/`, `repositories/`); clases PascalCase, métodos/variables minúsculas.
- DTOs: `record` + Jakarta Validation; entidad→DTO con fábrica estática `desdeEntity`.
- Iconos: `lucide-react`; importación directa del icono (`import { Search } from "lucide-react"`) para tree-shaking.
- Mantener pruebas al añadir lógica de negocio.
- Un commit = un cambio lógico atómico; prefijo semántico (`feat:`/`fix:`/`docs:`/`refactor:`/`test:`), imperativo.
- No subir `node_modules/`, `target/`, `.turbo/`, `application-local.properties` ni credenciales.

## Ramas y verificación

- `dev` → desarrollo diario (se corta desde ella). `features` → features probadas y con verificaciones superadas; se crea con `git checkout -b features dev`. `main` → producción; no commitear directamente.
- Antes de subir: 1) `mvn test` sin errores; 2) `pnpm run build` sin errores; 3) `git status` sin config local ni credenciales staged; 4) push solo tras verificar.

## Herramientas (Windows, no WSL)

- Java: `C:\Program Files\Java\jdk-21.0.11\bin\java.exe` · Maven: `D:\Programas\maven-mvnd-1.0.5-windows-amd64\maven-mvnd-1.0.5-windows-amd64\mvn\bin\mvn.cmd`. En WSL: mismo prefijo `/mnt/c`, `/mnt/d`; Maven vía `cmd.exe /c "mvn ..."`.
- Git: `E:\Programas\Git\cmd\git.exe` (en WSL: `/mnt/e/Programas/Git/cmd/git.exe`). Identidad y credenciales ya configuradas; no modificar.

## Índice MCP y ADRs

- Proyecto MCP: `D-Proyectos-BunnyAuditoriasInternas`. Consultar el índice (`search_graph`, `query_graph`, `trace_path`, `get_architecture`) antes de cambios relevantes; reindexar (`index_repository` full) ante cambios estructurales o índice desactualizado.
- ADRs: `docs/adr/` + memoria MCP (`manage_adr`). ADR nuevo solo por decisiones de arquitectura no triviales.
- Estas acciones solo cuando el usuario las pida explícitamente; nunca por iniciativa propia.