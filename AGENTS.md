# AGENTS.md

Guía para agentes de código en este repositorio.

## Proyecto

**BunnyAuditoriasInternas** — Sistema de auditorías internas de Bunny.

- **Java:** 21
- **Spring Boot:** 4.2.0
- **Base de datos:** PostgreSQL 17 (`localhost:5432`, BD `auditorias_internas`)
- **Build:** Maven (MVND disponible en el entorno)

## Comandos

| Acción | Comando |
|---|---|
| Compilar y probar | `mvn test` |
| Compilar sin pruebas | `mvn package -DskipTests` |
| Ejecutar la app | `mvn spring-boot:run` (puerto 8080) |
| Empaquetar JAR | `mvn package` |

## Configuración

- `src/main/resources/application.properties` → configuración general (versionada).
- `src/main/resources/application-local.properties` → URL/usuario/contraseña de BD (NO versionada, excluida por `.gitignore`).

**AVISO: Nunca** incluyas credenciales, tokens ni contraseñas en archivos versionados. Si necesitas nuevas variables de entorno, referencialas en `application.properties` con `${NOMBRE_VARIABLE}` y documenta su valor en el README.

## Estructura

```
src/main/java/com/bunny/auditoriasinternas/   Código fuente (paquete base)
src/main/resources/                           Configuración
src/test/java/com/bunny/auditoriasinternas/  Pruebas
```

## Convenciones

- Clases y paquetes en español (nombre de dominio), nombres de clases en PascalCase, métodos/variables en minúsculas.
- Mantener pruebas unitarias al añadir lógica de negocio (`src/test`).
- Commits con prefijos semánticos: `feat:`, `fix:`, `docs:`, `refactor:`, `test:`.
- Push a `main` directamente (no hay ramas protegidas ni PRs obligatorios por ahora).

## Verificación antes de subir cambios

1. `mvn test` debe pasar sin errores.
2. Revisar `git status`: no debe haber archivos de configuración local ni credenciales staged.
3. Push solo tras verificar.