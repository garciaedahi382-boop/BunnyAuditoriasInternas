# 🐰 BunnyAuditoriasInternas

Sistema de auditorías internas de Bunny. 📋

Monorepo con dos proyectos:

| Proyecto | Ruta | Stack |
|---|---|---|
| Backend | `backend/` | ☕ Spring Boot 4.2.0 · Java 21 · PostgreSQL 17 · Maven |
| Frontend | `frontend/` | ⚛️ Vite · React · TypeScript · 🎨 Tailwind CSS 4 |

## 🛠️ Requisitos

- JDK 21 ☕
- Maven 📦
- Node.js 20+ ⚛️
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

Backend (puerto 8080) — desde `backend/`:

```bash
cd backend
mvn spring-boot:run
```

Frontend (puerto 5173) — desde `frontend/`:

```bash
cd frontend
npm install
npm run dev
```

## 🧪 Pruebas

```bash
cd backend && mvn test
cd frontend && npm run build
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
```