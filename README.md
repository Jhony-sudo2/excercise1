# API de Gestión Académica

API REST para registrar estudiantes y cursos, asignar cursos con control transaccional de cupos y consultar estudiantes asignados por intervalo de fechas.

## Tecnologías y arquitectura

- Java 21, Spring Boot 4.2, Spring Web MVC y Spring Data JPA.
- PostgreSQL como base de datos de ejecución; H2 solo para pruebas.
- Flyway administra el esquema. `ddl-auto` está configurado como `validate`.
- Springdoc publica OpenAPI y Swagger UI.
- El paquete raíz es `com.sa.excercise1`. Los módulos son `students`, `courses` y `enrollments`; los endpoints usan REPR y los casos de uso reciben Commands o Queries.
- Spring Security protege la API con JWT Bearer sin estado. El inicio de sesión propio compara contraseñas usando BCrypt.

La asignación bloquea la fila del curso con `PESSIMISTIC_WRITE`, descuenta un asiento mediante una actualización condicional y registra la asignación dentro de la misma transacción. La migración añade una restricción `CHECK` que impide cupos negativos. Las consultas por fecha enlazan los valores `from` y `to` como parámetros de repositorio.

## Ejecutar desde la imagen publicada

| | |
|---|---|
| Imagen | [`jhony19/excercise1`](https://hub.docker.com/r/jhony19/excercise1) |
| Etiqueta | `1.0.0` |

Solo se necesita Docker; no hace falta Java, Maven ni compilar el código.

```powershell
Copy-Item .env.example .env      # reemplaza los valores replace_with_*
docker compose pull
docker compose up -d --wait      # espera a que PostgreSQL y la API estén saludables
docker compose ps
curl.exe -i http://localhost:8080/actuator/health
docker compose logs --no-log-prefix api
docker compose down              # conserva los datos
```

La sección siguiente explica cómo generar `JWT_SECRET_BASE64`. Si los puertos 8080 o 5432 están ocupados, cambia `API_PORT` o `POSTGRES_PORT` en `.env`. PostgreSQL solo toma la contraseña de `.env` al crear el volumen.

[`compose.yaml`](compose.yaml) usa únicamente `image:`. La API arranca cuando el health check de PostgreSQL (`pg_isready`) responde. El [`Dockerfile`](Dockerfile) es multi-stage: compila con Maven y ejecuta sobre un JRE con el usuario no root `app` (UID 10001).

Para publicar una versión nueva:

```powershell
docker build -t jhony19/excercise1:1.0.1 .
docker push jhony19/excercise1:1.0.1
```

## Diagnóstico

### Health check

`GET /actuator/health` es público y solo informa el estado global. El resto de `/actuator/**` está deshabilitado y se rechaza con 401 o 403, incluso para `ADMIN`.

```http
HTTP/1.1 200
Content-Type: application/vnd.spring-boot.actuator.v3+json
X-Correlation-Id: ad71da92-7820-4318-8151-39f24a7653c9

{"status":"UP"}
```

Con PostgreSQL detenido responde `503` y `{"status":"DOWN"}`; puede tardar hasta 30 segundos, que es la espera del pool de conexiones.

### Log JSON

El perfil `json` emite un objeto JSON por línea. Compose lo activa por defecto; con `SPRING_PROFILES_ACTIVE=` vacío el log es de texto. Fuera de Docker:

```powershell
$env:SPRING_PROFILES_ACTIVE = "json"; .\mvnw.cmd spring-boot:run
```

Cada petición lleva un `correlationId`, que se devuelve en la cabecera `X-Correlation-Id`. El cliente puede enviar el suyo (hasta 64 letras, dígitos, `.`, `_` o `-`); si falta o no es válido, se genera un UUID. Para seguir una petición:

```powershell
docker compose logs --no-log-prefix api | Select-String "demo-login-001"
```

Fragmento real, ejecutado desde el contenedor:

```json
{"@timestamp":"2026-12-30T00:51:08.188539378Z","@version":"1","message":"POST /api/auth/login -> 200","logger_name":"com.sa.excercise1.shared.observability.CorrelationIdFilter","thread_name":"http-nio-8080-exec-4","level":"INFO","level_value":20000,"correlationId":"demo-login-001","method":"POST","path":"/api/auth/login","status":200,"durationMs":215}
{"@timestamp":"2026-12-30T00:51:08.825822403Z","@version":"1","message":"GET /api/students/1/courses -> 401","logger_name":"com.sa.excercise1.shared.observability.CorrelationIdFilter","thread_name":"http-nio-8080-exec-4","level":"INFO","level_value":20000,"correlationId":"demo-401","method":"GET","path":"/api/students/1/courses","status":401,"durationMs":3}
```

No se registran cuerpos, cabeceras, tokens, contraseñas ni query string. `logServerErrorDetail=false` en la URL JDBC evita que PostgreSQL incluya valores de las filas en sus errores. Los sondeos de salud correctos se omiten para no llenar el log.

## Desarrollo local

1. Copia `.env.example` como `.env` y define las contraseñas locales de PostgreSQL y de las cuentas iniciales. `.env` está excluido de Git.
2. Genera la clave JWT en PowerShell y asigna el resultado a `JWT_SECRET_BASE64` en `.env`:

   ```powershell
   $jwtBytes = New-Object byte[] 32
   $jwtRng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
   $jwtRng.GetBytes($jwtBytes)
   [Convert]::ToBase64String($jwtBytes)
   $jwtRng.Dispose()
   ```
3. Inicia solo PostgreSQL con `docker compose up -d postgres`.
4. Ejecuta la API con `./mvnw spring-boot:run` (Windows: `.\mvnw.cmd spring-boot:run`).

Compose mantiene los datos en el volumen persistente `postgres_data`. La aplicación carga `.env` y conecta a `localhost:5432` por defecto. Si cambias el puerto, actualiza `POSTGRES_PORT` y `DB_URL`; si cambias la base, actualiza `POSTGRES_DB` y el nombre de la base en `DB_URL`.

Para detener PostgreSQL sin borrar los datos, ejecuta `docker compose down`. El volumen se conserva.

## Seguridad y cuentas iniciales

El único endpoint de la API pública es `POST /api/auth/login`. Swagger UI y OpenAPI también son públicos para consultar la documentación, igual que `GET /actuator/health`. Las demás rutas requieren `Authorization: Bearer <token>`; Spring Security no crea ni utiliza sesiones.

Configura en `.env` las variables `AUTH_ADMIN_USERNAME`, `AUTH_ADMIN_PASSWORD`, `AUTH_STUDENT_USERNAME` y `AUTH_STUDENT_PASSWORD`. La aplicación crea estas dos cuentas al iniciar y codifica sus contraseñas con BCrypt. La cuenta administrativa tiene el rol `ADMIN` y los permisos de escritura y lectura. La cuenta de estudiante tiene el rol `STUDENT` y permisos de lectura. Son cuentas iniciales de la API, independientes de los registros de estudiantes.

Para obtener un token, envía las credenciales configuradas:

```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{"username":"<AUTH_ADMIN_USERNAME>","password":"<AUTH_ADMIN_PASSWORD>"}
```

La respuesta contiene `accessToken`, `tokenType` (`Bearer`) y `expiresAt`. Envía el token en las siguientes operaciones protegidas. Los tokens se firman con `JWT_SECRET_BASE64` y la API valida firma, expiración y emisor (`JWT_ISSUER`).

El registro de estudiantes requiere el rol `ADMIN`. La creación de cursos y las asignaciones usan permisos explícitos `courses:write` y `enrollments:write`; las lecturas usan `enrollments:read` o `courses:read`. Una cuenta autenticada sin el rol o permiso requerido recibe 403. Tanto 401 como 403 usan Problem Details (`application/problem+json`).

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/auth/login` | Autentica credenciales y devuelve un JWT Bearer. |
| POST | `/api/students` | Registra estudiante; carné único. |
| POST | `/api/courses` | Registra curso; código único. Devuelve cupo total y disponible. |
| POST | `/api/students/{studentId}/courses` | Asigna un curso, registra `assignedAt` y descuenta un asiento atómicamente. |
| GET | `/api/students/{studentId}/courses` | Lista cursos asignados y asientos disponibles. |
| GET | `/api/courses/{code}/students?from=...&to=...` | Lista estudiantes por fecha de asignación, con fechas inclusivas. Usa fechas RFC 3339, por ejemplo `2026-12-01T00:00:00Z`. |

La asignación rechaza estudiantes o cursos inexistentes, duplicados y cursos sin cupo. Si no hay cupo, no inserta la asignación ni modifica el contador. Los errores siguen Problem Details (RFC 9457).

Los ejemplos verificables de inicio de sesión y respuestas 200, 401 y 403 están en [`docs/security.http`](docs/security.http). Las pruebas de integración ejercitan el acceso válido, token ausente, permiso insuficiente, emisor incorrecto, expiración e inicio de sesión inválido.

## Ejemplos

```http
POST /api/students
Content-Type: application/json

{"studentCard":"20210001","name":"Juan Pérez","email":"juan@example.com"}
```

```http
POST /api/courses
Content-Type: application/json

{"code":"PROG101","name":"Programación I","capacity":30}
```

```http
POST /api/students/1/courses
Content-Type: application/json

{"courseId":1}
```

```http
GET /api/courses/PROG101/students?from=2026-12-01T00:00:00Z&to=2026-12-31T23:59:59Z
```

## Migraciones y pruebas

`V1` conserva el esquema inicial; `V2` agrega cupos disponibles, fecha de asignación y el índice para consultar por curso y fecha.

```powershell
.\mvnw.cmd clean verify
```

Para ejecutar solo las pruebas de seguridad:

```powershell
.\mvnw.cmd -Dtest=SecurityIntegrationTests test
```

Las pruebas usan H2 con las mismas migraciones. Swagger UI está disponible en `http://localhost:8080/swagger-ui.html`; OpenAPI JSON en `http://localhost:8080/v3/api-docs`.
