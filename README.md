# 🐰 BunnyAuditoriasInternas

Sistema de auditorías internas de Bunny. 📋

Monorepo con dos proyectos, orquestado con **pnpm** (workspaces) y **Turborepo** (caché y pipeline de tareas):

| Proyecto | Ruta | Stack |
|---|---|---|
| Backend | `backend/` | ☕ Spring Boot 4.2.0 · Java 21 · PostgreSQL 17 · Maven · Apache POI 5.4.1 (`poi-ooxml`) |
| Frontend | `frontend/` | ⚛️ Vite · React · TypeScript · 🎨 Tailwind CSS 4 |
| Raíz | `package.json`, `turbo.json`, `pnpm-workspace.yaml` | 🚀 Turborepo |

## 📦 Dependencias del backend

- **Apache POI 5.4.1** (`poi-ooxml`) — generación y lectura de archivos Excel (.xlsx). Usar siempre `poi-ooxml` y no solo `poi` para soportar el formato OOXML.

## 🛠️ Requisitos

- JDK 21 ☕
- Maven 📦
- Node.js 20+ ⚛️
- pnpm 10+ 📦
- PostgreSQL 17 corriendo en `localhost:5432` 🐘

## ⚙️ Configuración del backend

La configuración de base de datos está en `backend/src/main/resources/application-local.properties`
(excluido del repositorio por `.gitignore`) 🔒. Crea ese archivo si aún no existe:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/auditorias_internas
spring.datasource.username=postgres
spring.datasource.password=TU_PASSWORD
```

El perfil `local` se activa automáticamente desde `application.properties`.

Para crear la base de datos si aún no existe: 🗄️

```bash
createdb auditorias_internas
```

## 🚀 Ejecución

Instalar dependencias (raíz del monorepo): 📦

```bash
pnpm install
```

Backend (puerto 8080) — desde `backend/`:

```bash
cd backend
mvn spring-boot:run
```

Frontend (puerto 5173) — desde `frontend/`:

```bash
cd frontend
pnpm run dev
```

O ambos a la vez desde la raíz con Turborepo:

```bash
pnpm run turbo:dev
```

## 🧪 Pruebas y verificación

```bash
pnpm run turbo:test    # mvn test en el backend
pnpm run turbo:build   # compila backend y frontend
pnpm run turbo:lint    # lint del frontend (oxlint)
```

## 🌳 Flujo de trabajo (Git/GitHub)

El proyecto usa tres ramas con roles distintos:

| Rama | Rol |
|---|---|
| `dev` | 🛠️ Desarrollo diario. Donde se trabaja cada feature; se corta desde ella. |
| `features` | ✅ Features ya probadas y con todas las verificaciones superadas. Se crea desde `dev`. |
| `main` | 🚀 Producción. No se commitea directamente. |

```mermaid
flowchart LR
    dev["🛠️ dev<br/>Desarrollo diario<br/>(rama de trabajo)"] -->|feature probada<br/>y con verificaciones OK| features["✅ features<br/>Feature verificada<br/>lista para producción"]
    features -->|todas las verificaciones<br/>superadas| main["🚀 main<br/>Producción"]
```

### Cómo contribuir

1. Trabaja en `dev` (o corta tu propia rama desde `dev`: `git checkout -b mi-feature dev`).
2. Antes de subir cambios, verifica: `mvn test` (backend), `pnpm run turbo:build` (compilación) y `pnpm run turbo:lint` (frontend).
3. Un commit = un cambio lógico atómico, con prefijo semántico (`feat:`, `fix:`, `docs:`, `refactor:`, `test:`) y mensaje en imperativo.
4. Cuando la feature esté probada y todas las verificaciones pasen, se refleja en `features` (creada desde `dev` con `git checkout -b features dev`).
5. Los cambios solo llegan a `main` (producción) tras pasar todas las verificaciones.

📄 El detalle completo está en [`AGENTS.md`](AGENTS.md).

## 🔍 Índice de código y ADRs (MCP)

El proyecto está indexado con una herramienta MCP de código (proyecto `D-Proyectos-BunnyAuditoriasInternas`) que permite consultar la arquitectura, rastrear llamadas y analizar impacto.

Las decisiones de arquitectura importantes se registran como ADRs en [`docs/adr/`](docs/adr/):

| ADR | Tema |
|---|---|
| [ADR-001](docs/adr/001-decisiones-arquitectura-iniciales.md) | Decisiones de arquitectura iniciales (stack, paquetes, DTOs, POI, ramas) |

📄 Las acciones con el índice (consultar, reindexar) y la creación de ADRs se hacen solo cuando el usuario las pida explícitamente. El detalle completo está en [`AGENTS.md`](AGENTS.md).

## 📁 Estructura del proyecto

```
docs/adr/   📋 ADRs de arquitectura (decisiones importantes)
backend/    💻 API Spring Boot
  src/main/java/...        Código fuente (paquete base)
  src/main/resources/      Configuración (application-local.properties NO versionada)
  src/test/java/...        Pruebas
frontend/   🌐 Cliente web
  src/                     Componentes React
  public/                  Estáticos
package.json           🚀 Scripts raíz (prefijo turbo:)
turbo.json             ⚡ Tareas y caché de Turborepo
pnpm-workspace.yaml    📦 Workspaces del monorepo
```