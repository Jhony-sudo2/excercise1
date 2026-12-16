# API de Gestión Académica

API REST para registrar estudiantes y cursos, asignar cursos con control transaccional de cupos y consultar estudiantes asignados por intervalo de fechas.

## Tecnologías y arquitectura

- Java 21, Spring Boot 4.2, Spring Web MVC y Spring Data JPA.
- PostgreSQL como base de datos de ejecución; H2 solo para pruebas.
- Flyway administra el esquema. `ddl-auto` está configurado como `validate`.
- Springdoc publica OpenAPI y Swagger UI.
- El paquete raíz es `com.sa.excercise1`. Los módulos son `students`, `courses` y `enrollments`; los endpoints usan REPR y los casos de uso reciben Commands o Queries.

La asignación bloquea la fila del curso con `PESSIMISTIC_WRITE`, descuenta un asiento mediante una actualización condicional y registra la asignación dentro de la misma transacción. La migración añade una restricción `CHECK` que impide cupos negativos. Las consultas por fecha enlazan los valores `from` y `to` como parámetros de repositorio.

## Base de datos local

1. Copia `.env.example` como `.env` y reemplaza `POSTGRES_PASSWORD` y `DB_PASSWORD` por una contraseña local. `.env` está excluido de Git.
2. Inicia PostgreSQL con `docker compose up -d`.
3. Ejecuta la API con `./mvnw spring-boot:run` (Windows: `.\mvnw.cmd spring-boot:run`).

Compose mantiene los datos en el volumen persistente `postgres_data`. La aplicación carga `.env` y conecta a `localhost:5432` por defecto. Si cambias el puerto, actualiza `POSTGRES_PORT` y `DB_URL`; si cambias la base, actualiza `POSTGRES_DB` y el nombre de la base en `DB_URL`.

Para detener PostgreSQL sin borrar los datos, ejecuta `docker compose down`. El volumen se conserva.

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/students` | Registra estudiante; carné único. |
| POST | `/api/courses` | Registra curso; código único. Devuelve cupo total y disponible. |
| POST | `/api/students/{studentId}/courses` | Asigna un curso, registra `assignedAt` y descuenta un asiento atómicamente. |
| GET | `/api/students/{studentId}/courses` | Lista cursos asignados y asientos disponibles. |
| GET | `/api/courses/{code}/students?from=...&to=...` | Lista estudiantes por fecha de asignación, con fechas inclusivas. Usa fechas RFC 3339, por ejemplo `2026-12-01T00:00:00Z`. |

La asignación rechaza estudiantes o cursos inexistentes, duplicados y cursos sin cupo. Si no hay cupo, no inserta la asignación ni modifica el contador. Los errores siguen Problem Details (RFC 9457).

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

Las pruebas usan H2 con las mismas migraciones. Swagger UI está disponible en `http://localhost:8080/swagger-ui.html`; OpenAPI JSON en `http://localhost:8080/v3/api-docs`.
