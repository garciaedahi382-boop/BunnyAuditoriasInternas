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

## 📁 Estructura del proyecto

```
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