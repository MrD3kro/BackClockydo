# Clockydo — Backend

API REST del planificador de tareas **Clockydo**, construida con **Spring Boot 4**, **Spring Data JPA**,
**PostgreSQL** y autenticación **JWT**.

## Requisitos

- JDK 25 (`java.version` del `pom.xml`)
- PostgreSQL con la base de datos `tasks_db`
- Maven Wrapper incluido (`mvnw.cmd` en Windows)

> La configuración por defecto espera PostgreSQL en `localhost:5432`, usuario `postgres` y contraseña `leo123`.
> Puedes cambiarla en `src/main/resources/application.properties` o con variables de entorno.

## Configuración

Archivo: `src/main/resources/application.properties`

| Propiedad | Variable de entorno | Valor por defecto |
| --- | --- | --- |
| `spring.datasource.url` | `DB_URL` | `jdbc:postgresql://localhost:5432/tasks_db` |
| `spring.datasource.username` | `DB_USER` | `postgres` |
| `spring.datasource.password` | `DB_PASSWORD` | `leo123` |
| `jwt.secreto` | `JWT_SECRETO` | Clave HMAC de Clockydo |
| `jwt.minutos` | `JWT_MINUTOS` | `60` |
| `cors.origenes` | `CORS_ORIGENES` | `localhost`/`127.0.0.1` en 5500, 5501, 5503, 8765 y el GitHub Pages del proyecto |

Las tablas se crean automáticamente gracias a `spring.jpa.hibernate.ddl-auto=update`.

## Ejecutar

Desde IntelliJ IDEA: configura el SDK del proyecto en **JDK 25** y ejecuta `ClockydoApplication`.

Desde la terminal (Windows), si `JAVA_HOME` no apunta a un JDK 25:

```powershell
$env:JAVA_HOME = "D:\Dekro\javaSE"
.\mvnw.cmd spring-boot:run
```

La API queda en `http://localhost:8080`.

## Documentación interactiva

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Endpoints

### Cuentas (públicos)

| Método | Ruta | Descripción |
| --- | --- | --- |
| `POST` | `/api/auth/registro` | Crea una cuenta y devuelve un token JWT |
| `POST` | `/api/auth/login` | Inicia sesión y devuelve un token JWT |
| `GET` | `/api/usuarios/yo` | Devuelve la cuenta dueña del token (requiere `Authorization`) |

Cuerpo de registro:

```json
{
  "nombreCompleto": "Leoneider Gonzalez",
  "correo": "leo@clockydo.com",
  "contrasena": "123456"
}
```

### Tareas (requieren `Authorization: Bearer <token>`)

| Método | Ruta | Descripción |
| --- | --- | --- |
| `GET` | `/api/tasks` | Lista las tareas del usuario autenticado |
| `GET` | `/api/tasks?status=DONE` | Filtra por estado |
| `GET` | `/api/tasks/{id}` | Obtiene una tarea por ID |
| `POST` | `/api/tasks` | Crea una tarea |
| `PUT` | `/api/tasks/{id}` | Actualiza una tarea o su estado |
| `DELETE` | `/api/tasks/{id}` | Elimina una tarea |

Cuerpo de tarea:

```json
{
  "name": "Terminar el backend",
  "description": "CRUD con PostgreSQL y JWT",
  "dueDate": "2026-12-20",
  "status": "POR HACER",
  "focusSessions": 0,
  "focusSeconds": 0
}
```

Estados aceptados y normalizados: `POR HACER` / `PENDING` → `POR HACER`; `EN PROGRESO` / `IN_PROGRESS` → `EN PROGRESO`;
`DONE` / `HECHA` / `COMPLETADA` → `DONE`.

## Estructura

```
src/main/java/com/tasks/clockydo
├── config/       SecurityConfig (JWT + CORS), OpenApiConfig
├── controller/   AuthController, UsuarioController, TareaController
├── dto/          Requests, responses y ErrorResponse
├── exception/    Excepciones y ManejadorDeErrores
├── model/        Usuario, Tarea, RolUsuario
├── repository/   UsuarioRepository, TareaRepository
└── service/      AuthService, TokenService, SesionService, TareaService
```

Cada tarea pertenece a la cuenta autenticada: el `id_usuario` se toma del token, nunca del cuerpo de la petición.

## Integración con el frontend

El frontend (`Planificador-tareas`) usa `js/api.js` para consumir esta API y `js/auth.js` para el login.
Guarda el token en `localStorage`, envía `Authorization: Bearer <token>` en cada petición y permite cambiar la URL
del backend desde la pantalla de inicio de sesión (útil para desplegar en Render).
