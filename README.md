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

## Base de datos local

1. Copia `.env.example` como `.env` y define las contraseñas locales de PostgreSQL y de las cuentas iniciales. `.env` está excluido de Git.
2. Genera la clave JWT en PowerShell y asigna el resultado a `JWT_SECRET_BASE64` en `.env`:

   ```powershell
   $jwtBytes = New-Object byte[] 32
   $jwtRng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
   $jwtRng.GetBytes($jwtBytes)
   [Convert]::ToBase64String($jwtBytes)
   $jwtRng.Dispose()
   ```
3. Inicia PostgreSQL con `docker compose up -d`.
4. Ejecuta la API con `./mvnw spring-boot:run` (Windows: `.\mvnw.cmd spring-boot:run`).

Compose mantiene los datos en el volumen persistente `postgres_data`. La aplicación carga `.env` y conecta a `localhost:5432` por defecto. Si cambias el puerto, actualiza `POSTGRES_PORT` y `DB_URL`; si cambias la base, actualiza `POSTGRES_DB` y el nombre de la base en `DB_URL`.

Para detener PostgreSQL sin borrar los datos, ejecuta `docker compose down`. El volumen se conserva.

## Seguridad y cuentas iniciales

El único endpoint de la API pública es `POST /api/auth/login`. Swagger UI y OpenAPI también son públicos para consultar la documentación. Las demás rutas requieren `Authorization: Bearer <token>`; Spring Security no crea ni utiliza sesiones.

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
