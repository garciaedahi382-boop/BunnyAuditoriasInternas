# ADR-003: Bootstrap del SUPERUSER con token de un solo uso

- **Estado**: Aceptado
- **Fecha**: 2026-12-28
- **Decisores**: equipo del proyecto
- **Relaciona**: ADR-002 (modelo de autorización y catálogo de permisos)

## Contexto

El sistema arranca sin credenciales: el primer usuario con poder total (SUPERUSER) no puede crearse mediante un flujo normal de registro porque no existe aún un administrador que lo autorice. Se necesita un mecanismo seguro de bootstrap que resuelva el "huevo y la gallina" sin dejar un endpoint abierto ni credenciales fijas en el código.

## Decisiones

### 1. Detección al arrancar

Al iniciar, `RolSeeder` comprueba si existe el rol `SUPERUSER`. Si no existe, genera un token y muestra en el log una URL de registro lista para copiar a un cliente HTTP. Si ya existe, no hace nada.

### 2. Token de un solo uso

- **Origen**: `SecureRandom`, 32 bytes codificados en Base64URL (256 bits de entropía).
- **Vida**: 15 minutos desde la generación.
- **Uso único**: se consume al registrarse con éxito; no puede reutilizarse.
- **Almacenamiento**: solo en memoria (`AtomicReference`), nunca en base de datos ni en archivos.
- **Comparación**: `MessageDigest.isEqual` para evitar ataques de timing.

### 3. Endpoint de registro restringido

`GET /superuser/registro?token=<TOKEN>&password=<CONTRASEÑA>[&usuario=<NOMBRE>]`:

- **Solo localhost**: se rechaza (403) cualquier petición cuya IP remota no sea `127.0.0.1`, `::1` o su equivalente IPv6. Nadie externo puede registrarse ni siquiera con la URL copiada.
- **Sin secretos persistentes**: al no haber SUPERUSER, no hay forma de autenticar al llamante; la combinación localhost + token impredecible + un solo uso es el control de acceso.
- **Validación Jakarta** en `SuperUserRegistroRequest`: token obligatorio, contraseña obligatoria de 8 a 100 caracteres, usuario de 3 a 50 caracteres (opcional, default `admin`).

### 4. Qué crea el registro

En una sola operación atómica:

- El **rol SUPERUSER** con todos los permisos del catálogo ISO 19011 (ADR-002).
- El **usuario** indicado (default `admin`) con la contraseña enviada por el cliente.

### 5. Manejo de la contraseña

- La contraseña la **envía el cliente** en el registro (obligatoria, 8 a 100 caracteres); el sistema no genera ni devuelve contraseñas.
- Se persiste hasheada con **BCrypt** (`spring-security-crypto`, sin activar todavía la cadena de filtros de Spring Security).
- La respuesta del registro solo confirma el usuario creado; nunca expone la contraseña.
- Pendiente: cuando exista el resto del sistema, el SUPERUSER deberá poder cambiar su contraseña y gestionar usuarios.

## Consecuencias

- El bootstrap no requiere credenciales hardcodeadas ni scripts manuales de BD.
- Si el token expira o se pierde, basta reiniciar la aplicación para generar uno nuevo (el rol SUPERUSER solo se crea si no existe).
- La restricción a localhost hace seguro el desarrollo local; para despliegues reales se deberá evaluar HTTPS y/o reemplazar este flujo por el proveedor de identidad corporativo (ver ADR-002, punto 5).
- La contraseña viaja en la query string por HTTP en localhost; aceptable solo en desarrollo (en un despliegue real se exigirá HTTPS o paso por cuerpo POST).