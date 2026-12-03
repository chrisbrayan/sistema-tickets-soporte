## **Autores**

* **Huamani Huarca Jose Alexander** — `Acund01`
* **Rodriguez Huillca Juan Ronaldo** — `aldersoneliot112233-bot`
* **Christian Brayan Choque Avalos** — `Chrisbrayan`
* **Fidel Quispesivana Huamani** — `fidelQhv`

---

## Resumen ejecutivo de la rama `deployment`

Esta rama contiene la versión desplegada del **Sistema de gestión de tickets de soporte técnico**, una aplicación web para registrar solicitudes de soporte y dar seguimiento a su atención. El frontend está desarrollado con Angular y se integra con una API REST construida con Spring Boot, que persiste la información en MySQL. La autenticación utiliza JWT y los permisos se controlan mediante roles.

El sistema contempla los perfiles **USUARIO**, **TECNICO** y **ADMIN**. Incluye registro e inicio de sesión, creación y consulta de tickets, asignación de técnicos, actualización de estados, observaciones e historial, filtros y administración de usuarios y categorías según los permisos correspondientes.

**Estado:** desplegado para su revisión en [http://162.243.29.80](http://162.243.29.80).

## Acceso para la revisión docente

No hay registro público. El administrador es el único que puede crear cuentas y asignarles los roles `USUARIO`, `TECNICO` o `ADMIN`.

Para revisar el sistema, se debe proporcionar al docente una cuenta de demostración creada por el administrador y el rol asignado. Las credenciales administrativas de producción se configuran en el servidor y no deben publicarse en este README.
# Sistema de gestión de tickets de soporte técnico

## APF3 — Frontend Angular integrado con Spring Boot

En este avance se implementó una interfaz Angular conectada a la API REST del backend Spring Boot. El sistema permite gestionar tickets desde una interfaz web, con autenticación JWT, navegación protegida, validaciones, control por roles y persistencia en MySQL.

## Funcionalidades implementadas

- **Proyecto Angular organizado:** el frontend se separa en `core`, `features` y `shared`. `core` contiene autenticación, guards, interceptores, layout y servicios; `features` contiene las pantallas funcionales; y `shared` contiene modelos TypeScript y componentes visuales reutilizables.
- **Rutas principales:** se implementaron las pantallas de login, registro, dashboard, listado de tickets, tickets asignados, creación, detalle, edición, usuarios y categorías. Las rutas protegidas requieren una sesión válida y las rutas administrativas requieren el rol `ADMIN`.
- **Formularios con validación:** se usan formularios reactivos para login, registro, tickets, usuarios y categorías. Se validan campos obligatorios, email, longitudes mínimas y máximas, contraseña, prioridad, categoría y roles permitidos antes de enviar información al backend.
- **Mensajes de validación visibles:** los errores aparecen debajo del campo correspondiente después de intentar enviar el formulario. Además, los botones se deshabilitan mientras el formulario es inválido o una operación se encuentra en proceso.
- **Consumo real de API REST:** los servicios Angular utilizan `HttpClient` para conectarse a Spring Boot. Se consumen endpoints de autenticación, tickets, historial, categorías, usuarios, filtros, resumen y operaciones de asignación, estado y cierre.
- **CRUD visible desde frontend:** un usuario puede crear y consultar sus tickets; el administrador puede listar, filtrar, editar y eliminar tickets; y el técnico puede consultar sus tickets asignados, cambiar estados, agregar observaciones y cerrar la atención cuando corresponde.
- **Manejo de errores HTTP:** los interceptores y el servicio de notificaciones presentan mensajes comprensibles para errores como datos inválidos (`400`), sesión ausente o expirada (`401`), permisos insuficientes (`403`), recurso inexistente (`404`), conflictos (`409`) y errores de conexión.
- **Autenticación desde Angular:** el login consume `POST /api/auth/login`, guarda el JWT y la información básica del usuario en `sessionStorage`, y permite cerrar sesión limpiando esos datos. El interceptor agrega `Authorization: Bearer <token>` a las peticiones protegidas.
- **Autorización por rol:** la interfaz muestra u oculta acciones según `USUARIO`, `TECNICO` y `ADMIN`, pero la autorización definitiva permanece en Spring Security.
- **Estados de experiencia de usuario:** las pantallas muestran indicadores de carga, mensajes de operación exitosa, estados vacíos y errores.
- **Evidencia end-to-end:** el flujo se puede comprobar creando o modificando un ticket desde Angular, observando la petición en Network, verificando la respuesta de Spring Boot y confirmando el cambio persistido en MySQL.

## Documentación detallada del APF3

### 1. Proyecto Angular organizado

El frontend se estructuró por responsabilidades:

- `core/`: funcionalidades transversales.
  - `auth/`: sesión, login, logout, usuario autenticado y JWT.
  - `guards/`: protección de rutas por autenticación y rol.
  - `http/`: interceptores y manejo de errores.
  - `layout/`: navegación y diseño de la aplicación.
  - `services/`: comunicación con los recursos del backend.
- `features/`: funcionalidades visibles.
  - `auth/`: login y registro.
  - `dashboard/`: métricas y actividad reciente.
  - `tickets/`: listado, filtros, creación, edición y detalle.
  - `admin/`: gestión de usuarios y categorías.
- `shared/`: modelos TypeScript y componentes visuales reutilizables.

Archivos principales:

```text
frontend/src/app/core/auth/auth.service.ts
frontend/src/app/core/services/ticket.service.ts
frontend/src/app/core/layout/app-shell.component.ts
frontend/src/app/features/tickets/ticket-list.component.ts
frontend/src/app/features/tickets/ticket-form.component.ts
frontend/src/app/features/tickets/ticket-detail.component.ts
frontend/src/app/shared/models/ticket.model.ts
```

### 2. Rutas principales y navegación

Las rutas se configuran en `frontend/src/app/app.routes.ts`.

| Ruta | Funcionalidad | Acceso |
|---|---|---|
| `/login` | Autenticación | Público |
| `/registro` | Registro con rol `USUARIO` | Público |
| `/dashboard` | Resumen de tickets y actividad | Usuario autenticado |
| `/tickets` | Listado y filtros | Usuario autenticado |
| `/tickets/mis-asignados` | Tickets asignados | `TECNICO` |
| `/tickets/nuevo` | Crear ticket | `USUARIO`, `ADMIN` |
| `/tickets/:id` | Detalle, historial y acciones | Según permisos |
| `/tickets/:id/editar` | Editar ticket | `ADMIN` |
| `/admin/usuarios` | Gestionar usuarios | `ADMIN` |
| `/admin/categorias` | Gestionar categorías | `ADMIN` |

El `authGuard` verifica que exista una sesión válida. El `roleGuard` comprueba que el usuario tenga el rol requerido por la ruta.

Archivos relacionados:

```text
frontend/src/app/app.routes.ts
frontend/src/app/core/guards/auth.guard.ts
frontend/src/app/core/guards/role.guard.ts
frontend/src/app/core/layout/app-shell.component.ts
```

### 3. Formularios con validación

Se utiliza `ReactiveFormsModule` para definir los controles y validadores de los formularios.

#### Login

`frontend/src/app/features/auth/login.component.ts` valida:

- Correo obligatorio y con formato válido.
- Contraseña obligatoria.

#### Registro

`frontend/src/app/features/auth/register.component.ts` valida nombre, correo, contraseña y confirmación. El registro público no permite elegir un rol elevado: el backend crea el usuario con rol `USUARIO`.

#### Tickets

`frontend/src/app/features/tickets/ticket-form.component.ts` valida:

- Título y descripción obligatorios.
- Longitudes mínimas y máximas.
- Prioridad válida: `BAJA`, `MEDIA`, `ALTA` o `URGENTE`.
- Categoría existente.
- Usuario solicitante válido.

#### Usuarios y categorías

Los componentes administrativos validan nombre, correo, contraseña, rol, nombre de categoría y descripción antes de enviar la petición.

### 4. Consumo de API REST

La URL base del frontend se configura en `frontend/src/environments/environment.ts`. En producción se utiliza la ruta relativa `/api`, que Nginx redirige al backend.

#### Operaciones de tickets

| Método Angular | Petición HTTP | Uso |
|---|---|---|
| `listar()` | `GET /api/tickets` | Listado según rol |
| `obtener(id)` | `GET /api/tickets/{id}` | Ver detalle |
| `historial(id)` | `GET /api/tickets/{id}/historial` | Ver historial |
| `crear()` | `POST /api/tickets` | Crear ticket |
| `actualizar()` | `PUT /api/tickets/{id}` | Editar ticket |
| `eliminar()` | `DELETE /api/tickets/{id}` | Eliminar ticket |
| `asignarTecnico()` | `PATCH /api/tickets/{id}/asignacion` | Asignar técnico |
| `cambiarEstado()` | `PATCH /api/tickets/{id}/estado` | Cambiar estado |
| `cerrar()` | `POST /api/tickets/{id}/cerrar` | Cerrar atención |
| `filtrar()` | `GET /api/tickets/filtrar` | Filtrar tickets |
| `misAsignados()` | `GET /api/tickets/mis-asignados` | Ver tickets asignados |
| `resumenPorEstado()` | `GET /api/tickets/resumen-por-estado` | Métricas del dashboard |

También se utilizan `AuthService`, `CategoriaService` y `UsuarioService`.

### 5. Funciones según rol

#### Usuario

- Crea tickets desde `/tickets/nuevo`.
- Consulta sus propios tickets.
- Revisa estado, categoría, técnico e historial.
- Puede cerrar su solicitud cuando ya no necesita atención.

#### Técnico

- Accede a `/tickets/mis-asignados`.
- Consulta el detalle de tickets asignados.
- Cambia el estado y registra observaciones.
- Consulta el historial y cierra la atención.

#### Administrador

- Consulta y filtra todos los tickets.
- Asigna técnicos.
- Edita y elimina tickets.
- Administra usuarios y categorías.
- Consulta estadísticas e historial.

La interfaz oculta o deshabilita acciones según el rol, y la restricción final se aplica en `SecurityConfig` y en los controladores del backend.

### 6. Manejo de errores HTTP

El frontend registra `authInterceptor` y `errorInterceptor` en `frontend/src/app/app.config.ts`.

| Código | Tratamiento en la interfaz | Ejemplo de prueba |
|---:|---|---|
| `400` | Muestra errores de datos o validación | Crear ticket sin título |
| `401` | Limpia la sesión y redirige al login | Consultar una ruta protegida sin token |
| `403` | Muestra acceso denegado | Abrir administración con rol `USUARIO` |
| `404` | Muestra recurso no encontrado | Consultar un ticket inexistente |
| `409` | Muestra conflicto | Ejecutar una operación no permitida por el estado |
| `0` | Muestra error de conexión | Detener el backend y recargar |

El backend utiliza `ApiExceptionHandler` para devolver respuestas con `timestamp`, `status`, `error`, `message` y `path`.

### 7. Autenticación JWT

1. `LoginComponent` valida el formulario.
2. `AuthService` envía `POST /api/auth/login`.
3. Spring Boot autentica el correo y la contraseña.
4. El backend genera un JWT con sujeto, rol y expiración.
5. Angular guarda el token y los datos básicos de sesión en `sessionStorage`.
6. `authInterceptor` agrega el token a las peticiones protegidas.
7. `JwtAuthenticationFilter` valida el token.
8. `SecurityConfig` autoriza la operación según el rol.

Archivos principales:

```text
frontend/src/app/features/auth/login.component.ts
frontend/src/app/core/auth/auth.service.ts
frontend/src/app/core/http/auth.interceptor.ts
backend/src/main/java/com/utp/sistema_tickets/controller/AuthController.java
backend/src/main/java/com/utp/sistema_tickets/security/JwtService.java
backend/src/main/java/com/utp/sistema_tickets/security/JwtAuthenticationFilter.java
backend/src/main/java/com/utp/sistema_tickets/security/SecurityConfig.java
```

## Despliegue y herramientas utilizadas

### Herramientas

- **VPS con Ubuntu Server:** aloja los contenedores y expone la aplicación mediante la IP pública.
- **SSH:** permite conectarse remotamente al servidor para configurar y administrar el despliegue.
- **Git y GitHub:** almacenan el código fuente; se despliega el contenido de la rama `deployment`.
- **Docker Engine y Docker Compose:** construyen y ejecutan los contenedores del sistema.
- **Dockerfile de backend:** construye la API con Maven y Java 21.
- **Dockerfile de frontend:** compila Angular con Node.js 22 y sirve los archivos mediante Nginx.
- **Nginx:** entrega la aplicación Angular y redirige las peticiones `/api/` al backend.
- **MySQL 8.4:** almacena usuarios, tickets, categorías e historial en un volumen persistente.
- **Archivo `.env`:** mantiene las contraseñas y claves fuera del repositorio.

### Arquitectura desplegada

```text
Navegador del usuario
        │
        ▼
VPS Ubuntu: puerto 80
        │
        ▼
Nginx (contenedor frontend)
   ├── entrega Angular
   └── /api/* → backend:8080
                    │
                    ▼
              MySQL:3306
```

Los servicios se definen en el `docker-compose.yml` ubicado en la raíz del proyecto. El backend y MySQL se comunican dentro de la red privada de Docker. El frontend publica el puerto 80 del servidor.

### Configuración en el servidor

1. Conectarse al VPS por SSH.
2. Instalar y habilitar Docker Engine y el complemento Docker Compose.
3. Clonar el repositorio y cambiar a la rama de despliegue:

```bash
git clone https://github.com/chrisbrayan/sistema-tickets-soporte.git
cd sistema-tickets-soporte
git switch deployment
```

4. Crear el archivo de variables de entorno a partir de la plantilla:

```bash
cp .env.example .env
nano .env
```

5. Completar las variables en `.env`:

```dotenv
MYSQL_ROOT_PASSWORD=una_clave_segura_para_root
MYSQL_PASSWORD=una_clave_segura_para_la_base_de_datos
JWT_SECRET=una_clave_secreta_larga_y_aleatoria
ADMIN_EMAIL=correo_del_administrador
ADMIN_PASSWORD=una_clave_de_administrador_de_12_caracteres_o_mas
FRONTEND_URL=http://162.243.29.80
```

`ADMIN_EMAIL` y `ADMIN_PASSWORD` se usan para inicializar la cuenta administradora cuando aún no existe un administrador en la base de datos. No publiques el archivo `.env` ni sus valores en GitHub.

Restringir el acceso al archivo:

```bash
chmod 600 .env
```

6. Construir las imágenes e iniciar los servicios:

```bash
docker compose up -d --build
```

7. Revisar el estado de los contenedores:

```bash
docker compose ps
```

8. Revisar los registros del backend, frontend o base de datos:

```bash
docker compose logs -f backend
docker compose logs -f frontend
docker compose logs -f mysql
```

La aplicación queda disponible en:

```text
http://162.243.29.80
```

El volumen `mysql_data` conserva los datos de MySQL aunque se reconstruyan o reinicien los contenedores.

### Actualizar una versión desplegada

Desde el directorio del repositorio en el servidor:

```bash
git pull origin deployment
docker compose up -d --build
docker compose ps
```

Para detener los servicios sin borrar el volumen de datos:

```bash
docker compose down
```

## Arquitectura del frontend

```text
frontend/src/app/
├── core/
│   ├── auth/       # Sesión y JWT
│   ├── guards/     # Autenticación y roles
│   ├── http/       # Interceptores y errores
│   ├── layout/     # Shell y navegación
│   └── services/   # Consumo de la API
├── features/
│   ├── auth/       # Login y registro
│   ├── dashboard/  # Métricas y actividad
│   ├── tickets/    # CRUD y detalle
│   └── admin/      # Usuarios y categorías
└── shared/
    ├── models/     # Interfaces TypeScript
    └── ui/         # Componentes reutilizables
```

## Rutas principales

| Ruta | Funcionalidad | Acceso |
|---|---|---|
| `/login` | Iniciar sesión | Público |
| `/registro` | Registrar usuario | Público |
| `/dashboard` | Resumen de soporte | Autenticado |
| `/tickets` | Listar y filtrar tickets | Autenticado |
| `/tickets/nuevo` | Crear ticket | `USUARIO`, `ADMIN` |
| `/tickets/:id` | Detalle, historial y acciones | Según permisos |
| `/tickets/:id/editar` | Editar ticket | `ADMIN` |
| `/tickets/mis-asignados` | Tickets asignados | `TECNICO` |
| `/admin/usuarios` | Gestionar usuarios | `ADMIN` |
| `/admin/categorias` | Gestionar categorías | `ADMIN` |

## Requisitos para ejecución local

- Java 21.
- MySQL 8.4 o compatible.
- Node.js y npm.
- Maven Wrapper incluido en `backend/`.
- Docker Engine y Docker Compose para ejecutar el despliegue con contenedores.

## Ejecución local

### Base de datos

Desde la carpeta `backend/`, se puede iniciar MySQL con:

```bash
docker compose up -d mysql
```

### Backend

En macOS o Linux:

```bash
cd backend
./mvnw spring-boot:run
```

En Windows:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

La API estará disponible en `http://localhost:8080`.

### Frontend

Desde otra terminal:

```bash
cd frontend
npm install
npm start
```

La aplicación estará disponible en `http://localhost:4200`. La URL de la API se configura en `frontend/src/environments/environment.ts`.

## Pruebas

Compilar el frontend:

```bash
cd frontend
npm run build
```

Ejecutar las pruebas del backend en macOS o Linux:

```bash
cd backend
./mvnw test
```

En Windows:

```powershell
cd backend
.\mvnw.cmd test
```
