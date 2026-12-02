# Sistema de gestión de tickets de soporte técnico

## Autores

- Huamani Huarca Jose Alexander — Acund01
- Rodriguez Huillca Juan Ronaldo — aldersoneliot112233-bot
- Christian Brayan Choque Avalos — Chrisbrayan
- Fidel Quispesivana Huamani — fidelQhv

## Arquitectura del proyecto

El proyecto utiliza una arquitectura cliente-servidor:

```text
frontend/  →  Angular + TypeScript + Tailwind CSS
                 ↓ HTTP/JSON + JWT
backend/   →  Spring Boot + Spring Security + JPA/Hibernate
                 ↓
             MySQL
```

### Frontend

```text
frontend/src/app/
├── core/          # Autenticación, guards, interceptores, layout y servicios
├── features/      # Login, dashboard, tickets y administración
└── shared/        # Interfaces TypeScript y componentes reutilizables
```

### Backend

```text
backend/src/main/java/com/utp/sistema_tickets/
├── controller/    # Endpoints REST
├── service/       # Reglas de negocio
├── repository/    # Persistencia JPA
├── model/         # Entidades y enumeraciones
├── dto/           # Datos de entrada y salida
├── security/      # JWT y Spring Security
└── config/        # Configuración y datos iniciales
```

## Endpoints principales

La API utiliza la URL base `http://localhost:8080/api`.

### Autenticación

| Método | Endpoint         | Acceso  | Descripción                    |
| ------ | ---------------- | ------- | ------------------------------ |
| `POST` | `/auth/login`    | Público | Iniciar sesión y obtener JWT   |
| `POST` | `/auth/registro` | Público | Registrar un usuario `USUARIO` |

### Tickets

| Método   | Endpoint                      | Acceso             | Descripción                 |
| -------- | ----------------------------- | ------------------ | --------------------------- |
| `GET`    | `/tickets`                    | Autenticado        | Listar tickets según el rol |
| `POST`   | `/tickets`                    | `USUARIO`, `ADMIN` | Crear ticket                |
| `GET`    | `/tickets/{id}`               | Según permisos     | Consultar detalle           |
| `GET`    | `/tickets/{id}/historial`     | Según permisos     | Consultar historial         |
| `PUT`    | `/tickets/{id}`               | `ADMIN`            | Editar ticket               |
| `DELETE` | `/tickets/{id}`               | `ADMIN`            | Eliminar ticket             |
| `GET`    | `/tickets/filtrar`            | `ADMIN`            | Filtrar tickets             |
| `GET`    | `/tickets/mis-asignados`      | `TECNICO`, `ADMIN` | Ver tickets asignados       |
| `GET`    | `/tickets/resumen-por-estado` | `ADMIN`            | Consultar métricas          |
| `PATCH`  | `/tickets/{id}/asignacion`    | `ADMIN`            | Asignar técnico             |
| `PATCH`  | `/tickets/{id}/estado`        | `TECNICO`, `ADMIN` | Cambiar estado              |
| `POST`   | `/tickets/{id}/cerrar`        | Según permisos     | Cerrar ticket               |

### Usuarios y categorías

| Método   | Endpoint             | Acceso             | Descripción                     |
| -------- | -------------------- | ------------------ | ------------------------------- |
| `GET`    | `/usuarios`          | `ADMIN`            | Listar usuarios                 |
| `POST`   | `/usuarios`          | `ADMIN`            | Crear usuario y asignar rol     |
| `GET`    | `/usuarios/catalogo` | `TECNICO`, `ADMIN` | Consultar usuarios del catálogo |
| `GET`    | `/categorias`        | Autenticado        | Listar categorías               |
| `POST`   | `/categorias`        | `ADMIN`            | Crear categoría                 |
| `PUT`    | `/categorias/{id}`   | `ADMIN`            | Editar categoría                |
| `DELETE` | `/categorias/{id}`   | `ADMIN`            | Eliminar categoría              |

Las rutas protegidas utilizan:

```http
Authorization: Bearer <token>
```

## Ejecución del backend y frontend

### Requisitos

- Java 21.
- Node.js y npm.
- MySQL ejecutándose en `localhost:3306`.

### Backend

Configurar la conexión en `backend/src/main/resources/application.properties` y ejecutar:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

El backend estará disponible en `http://localhost:8080`.

### Frontend

En otra terminal ejecutar:

```powershell
cd frontend
npm install
npm start
```

El frontend estará disponible en `http://localhost:4200`.

La URL del backend se configura en `frontend/src/environments/environment.ts`.

## Credenciales demo

| Rol       | Email                  | Contraseña   |
| --------- | ---------------------- | ------------ |
| `ADMIN`   | `admin@soporte.com`    | `admin123`   |
| `TECNICO` | `tecnico@soporte.com`  | `tecnico123` |
| `TECNICO` | `tecnico2@soporte.com` | `tecnico123` |
| `USUARIO` | `usuario@soporte.com`  | `usuario123` |
| `USUARIO` | `sofia@soporte.com`    | `usuario123` |

Estas cuentas son para desarrollo y demostración. Las contraseñas se almacenan cifradas con BCrypt.

## Decisiones técnicas

- Se utilizó Angular con componentes standalone y TypeScript.
- El frontend se separó en `core`, `features` y `shared`.
- Se utilizaron servicios Angular para consumir la API REST mediante `HttpClient`.
- Se utilizaron Reactive Forms para validar login, registro, tickets y administración.
- Se utilizaron guards para proteger rutas y restringir funcionalidades según el rol.
- Se utilizaron interceptores para agregar automáticamente el JWT y centralizar errores HTTP.
- Spring Boot mantiene la autorización definitiva mediante Spring Security.
- El backend utiliza JPA/Hibernate y MySQL para la persistencia.
- El historial de tickets se registra junto con las operaciones importantes mediante transacciones.
- Se utilizó Tailwind CSS para el diseño responsive; no se utilizó SCSS.
- Se configuró CORS para permitir la comunicación entre `http://localhost:4200` y `http://localhost:8080`.
