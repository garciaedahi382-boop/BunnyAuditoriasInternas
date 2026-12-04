# 🐰 BunnyAuditoriasInternas

Sistema de auditorías internas de Bunny. 📋

## 🛠️ Tecnologías

| Tecnología | Versión |
|---|---|
| ☕ Java | 21 |
| 🍃 Spring Boot | 4.2.0 |
| 🐘 PostgreSQL | 17 |
| 📦 Maven | — |

## 📌 Requisitos

- JDK 21 ☕
- Maven 📦
- PostgreSQL 17 corriendo en `localhost:5432` 🐘

## ⚙️ Configuración local

La configuración de base de datos está en `src/main/resources/application-local.properties`
(excluido del repositorio por `.gitignore`) 🔒. Crea ese archivo si aún no existe:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/auditorias_internas
spring.datasource.username=postgres
spring.datasource.password=TU_PASSWORD
```

El perfil `local` se activa automáticamente desde `application.properties` ✨

Para crear la base de datos si aún no existe: 🗄️

```bash
createdb auditorias_internas
```

## 🚀 Ejecución

```bash
mvn spring-boot:run
```

La aplicación corre en `http://localhost:8080` 🌐

## 🧪 Pruebas

```bash
mvn test
```

## 📁 Estructura del proyecto

```
src/main/java/com/bunny/auditoriasinternas/     💻 Código fuente
src/main/resources/application.properties        ⚙️ Configuración general (versionada)
src/main/resources/application-local.properties 🔑 Configuración local (NO versionada)
src/test/java/...                               ✅ Pruebas
```