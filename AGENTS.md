# AGENTS.md

Guía para agentes de código en este repositorio.

## Proyecto

**BunnyAuditoriasInternas** — Sistema de auditorías internas de Bunny. Monorepo con dos proyectos:

- `backend/` — API Spring Boot 4.2.0 (Java 21, PostgreSQL 17, Maven)
- `frontend/` — Cliente web Vite + React + TypeScript + Tailwind CSS 4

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
| Desarrollo | `npm run dev` (puerto 5173) |
| Compilar | `npm run build` |
| Verificar | `npm run lint` |

## Configuración

- `backend/src/main/resources/application.properties` → configuración general (versionada).
- `backend/src/main/resources/application-local.properties` → URL/usuario/contraseña de BD (NO versionada, excluida por `.gitignore`).

**AVISO: Nunca** incluyas credenciales, tokens ni contraseñas en archivos versionados. Si necesitas nuevas variables de entorno, referencialas en `application.properties` con `${NOMBRE_VARIABLE}` y documenta su valor en el README.

## Convenciones

- Clases y paquetes del backend en español (nombre de dominio), nombres de clases en PascalCase, métodos/variables en minúsculas.
- Mantener pruebas al añadir lógica de negocio.
- Commits con prefijos semánticos: `feat:`, `fix:`, `docs:`, `refactor:`, `test:`.
- Push a `main` directamente (no hay ramas protegidas ni PRs obligatorios por ahora).

## Verificación antes de subir cambios

1. Backend: `mvn test` debe pasar sin errores.
2. Frontend: `npm run build` debe compilar sin errores.
3. Revisar `git status`: no debe haber archivos de configuración local ni credenciales staged.
4. Push solo tras verificar.