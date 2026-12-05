# VitraGlass — Frontend y Backend (vitraglass)

[![CI/CD Pipeline](https://github.com/Arelizoyarce/front_end_vitraglass/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/Arelizoyarce/front_end_vitraglass/actions/workflows/ci.yml)
[![Vercel Deployment](https://img.shields.io/badge/Vercel-Deployed-000000?style=flat&logo=vercel&logoColor=white)](https://front-end-vitraglass.vercel.app)
[![Release](https://img.shields.io/badge/Release-v1.0.0-2563EB?style=flat&logo=git&logoColor=white)](https://github.com/Arelizoyarce/front_end_vitraglass/releases)
[![Vitest Tests](https://img.shields.io/badge/Vitest-15%2F15%20Passing-6E9F18?style=flat&logo=vitest&logoColor=white)](https://vitest.dev/)
[![React](https://img.shields.io/badge/React-19-61DAFB?style=flat&logo=react&logoColor=black)](https://react.dev/)
[![Vite](https://img.shields.io/badge/Vite-8-646CFF?style=flat&logo=vite&logoColor=white)](https://vitejs.dev/)

**VitraGlass** es un sistema web para administrar el proceso comercial de una vidriería. Combina una interfaz en React, una API REST en Spring Boot y una base de datos MySQL para gestionar clientes, usuarios, tipos de vidrio, cotizaciones y pedidos. También permite generar documentos PDF y solicitar su envío por correo con SMTP configurado.

**Enlaces:** [Repositorio](https://github.com/Arelizoyarce/front_end_vitraglass) · [Aplicación web](https://front-end-vitraglass.vercel.app) · [Salud de la API](https://backend-production-32d9f226.up.railway.app/actuator/health) · [Ejecuciones de CI](https://github.com/Arelizoyarce/front_end_vitraglass/actions) · [Incidencias](https://github.com/Arelizoyarce/front_end_vitraglass/issues)

## 1. Tecnologías

| Capa | Tecnología |
|---|---|
| Framework | React (Vite) |
| UI | Material UI |
| HTTP client | Axios (con interceptor global para el token JWT) |
| Autenticación | JWT + Context API (`AuthContext`) |
| Backend consumido | Spring Boot (puerto `8080`) |
| Versiones actuales del frontend | React 19, Vite 8, React Router 7 y Material UI 9 |
| Backend | Java 17, Spring Boot 4.0.6, Spring MVC y Spring Security |
| Persistencia | MySQL 8, Spring Data JPA e Hibernate |
| Autorización y seguridad | JJWT 0.12.6, BCrypt y configuración CORS |
| Documentos y correo | OpenPDF 2.0.3 y Spring Mail |
| Pruebas | Vitest, React Testing Library, JUnit, Spring Boot Test y H2 |
| Contenedores | Docker, Docker Compose, Nginx 1.27 Alpine y construcción multi-stage |
| Integración continua | GitHub Actions: pruebas, compilación y construcción de imágenes |
| Despliegue | Vercel para el frontend y Railway para la API |

## 2. Estructura del proyecto

```
.
├── .github/
│   └── workflows/
│       └── ci.yml                         # Pruebas y compilaciones automatizadas
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/vitroglass/backend/
│   │   │   │   ├── config/                # Seguridad JWT e inicialización de datos
│   │   │   │   │   ├── DataInitializer.java       # Carga datos iniciales en una BD vacía
│   │   │   │   │   ├── JwtFilter.java             # Valida el JWT de las solicitudes
│   │   │   │   │   ├── JwtUtil.java               # Crea y valida tokens JWT
│   │   │   │   │   ├── SecurityConfig.java        # Configura autenticación y permisos
│   │   │   │   │   └── UsuarioDetailsService.java # Carga usuarios para Spring Security
│   │   │   │   ├── controller/            # Endpoints REST de la aplicación
│   │   │   │   │   ├── AuthController.java         # Inicio de sesión
│   │   │   │   │   ├── ClienteController.java      # Búsqueda y registro de clientes
│   │   │   │   │   ├── CotizacionController.java   # Operaciones de cotización y documentos
│   │   │   │   │   ├── PedidoController.java       # Consultas y dashboard de pedidos
│   │   │   │   │   ├── RootStatusController.java   # Estado informativo de la API
│   │   │   │   │   ├── TipoVidrioController.java   # Consulta y administración de vidrios
│   │   │   │   │   └── UsuarioController.java      # Administración de usuarios
│   │   │   │   ├── dto/                    # Datos de entrada y salida de la API
│   │   │   │   │   ├── CotizacionRequestDTO.java   # Datos recibidos al crear cotizaciones
│   │   │   │   │   ├── CotizacionResponseDTO.java  # Respuesta de cotización
│   │   │   │   │   ├── DashboardItemDTO.java       # Elemento resumido del dashboard
│   │   │   │   │   ├── DetalleRequestDTO.java      # Datos de cada pieza cotizada
│   │   │   │   │   ├── LoginRequest.java           # Credenciales de inicio de sesión
│   │   │   │   │   └── LoginResponse.java          # Token y datos de sesión
│   │   │   │   ├── model/                  # Entidades persistidas en la base de datos
│   │   │   │   │   ├── Cliente.java                # Información del cliente
│   │   │   │   │   ├── Cotizacion.java             # Cabecera de una cotización
│   │   │   │   │   ├── DetalleCotizacion.java      # Piezas incluidas en una cotización
│   │   │   │   │   ├── EstadoPedido.java           # Catálogo de estados de pedido
│   │   │   │   │   ├── Pedido.java                 # Pedido asociado a una cotización
│   │   │   │   │   ├── TipoVidrio.java             # Tipo, grosor y precio del vidrio
│   │   │   │   │   └── Usuario.java                # Cuenta, rol y estado del usuario
│   │   │   │   ├── repository/             # Acceso a datos mediante Spring Data JPA
│   │   │   │   │   ├── ClienteRepository.java       # Consultas de clientes
│   │   │   │   │   ├── CotizacionRepository.java    # Consultas de cotizaciones
│   │   │   │   │   ├── DetalleCotizacionRepository.java # Consultas de detalles
│   │   │   │   │   ├── EstadoPedidoRepository.java  # Consultas de estados
│   │   │   │   │   ├── PedidoRepository.java        # Consultas de pedidos
│   │   │   │   │   ├── TipoVidrioRepository.java    # Consultas del catálogo de vidrios
│   │   │   │   │   └── UsuarioRepository.java       # Consultas de usuarios
│   │   │   │   ├── service/                # Reglas de negocio y procesos
│   │   │   │   │   ├── AuthService.java             # Autenticación de usuarios
│   │   │   │   │   ├── BoletaService.java           # Preparación de boletas de venta
│   │   │   │   │   ├── ClienteService.java          # Operaciones de clientes
│   │   │   │   │   ├── CotizacionService.java       # Creación y gestión de cotizaciones
│   │   │   │   │   ├── EmailService.java            # Envío de documentos por correo
│   │   │   │   │   ├── PdfService.java              # Generación de archivos PDF
│   │   │   │   │   ├── PedidoService.java           # Gestión de pedidos y estados
│   │   │   │   │   ├── TipoVidrioService.java       # Gestión del catálogo de vidrios
│   │   │   │   │   └── UsuarioService.java          # Administración de usuarios
│   │   │   │   └── BackendApplication.java # Punto de entrada de Spring Boot
│   │   │   └── resources/
│   │   │       └── application.properties # Configuración del backend por ambiente
│   │   └── test/
│   │       ├── java/com/vitroglass/backend/BackendApplicationTests.java # Prueba de contexto
│   │       └── resources/application.properties   # Configuración para pruebas
│   ├── .env.example                  # Plantilla de variables para el backend
│   ├── Dockerfile                    # Construcción de la imagen del backend
│   ├── mvnw                          # Maven Wrapper para Linux y macOS
│   ├── mvnw.cmd                      # Maven Wrapper para Windows
│   └── pom.xml                       # Dependencias y configuración de Maven
├── deploy/
│   ├── docker/
│   │   ├── Dockerfile.backend          # Imagen Docker del backend
│   │   ├── Dockerfile.frontend         # Build y servidor Nginx del frontend
│   │   └── nginx.conf                  # Rutas SPA, caché y healthcheck frontend
│   └── README.md                       # Guía de ejecución y despliegue
├── public/
│   ├── favicon.svg                     # Icono de la aplicación en el navegador
│   └── icons.svg                       # Recursos SVG públicos
├── scripts/
│   └── test_e2e_rbac_credentials.py   # Prueba auxiliar de acceso por roles
├── src/
│   ├── assets/
│   │   ├── background_login.png        # Imagen de fondo del inicio de sesión
│   │   ├── hero.png                    # Imagen principal de la interfaz
│   │   ├── react.svg                   # Recurso SVG de React
│   │   └── vite.svg                    # Recurso SVG de Vite
│   ├── components/
│   │   ├── ActionButtons.jsx           # Acciones disponibles para pedidos
│   │   ├── OrderDetails.jsx            # Detalle de un pedido o cotización
│   │   ├── OrdersTable.jsx             # Tabla de pedidos y cotizaciones
│   │   ├── ProtectedRoute.jsx          # Protege rutas por autenticación y rol
│   │   ├── ProtectedRoute.test.jsx     # Pruebas de acceso a rutas protegidas
│   │   ├── QuoteInfo.jsx               # Resumen de información de cotización
│   │   ├── Sidebar.jsx                 # Navegación lateral de la aplicación
│   │   └── UserMenu.jsx                # Menú de usuario y cierre de sesión
│   ├── context/
│   │   ├── AuthContext.jsx             # Estado global de sesión y autenticación
│   │   └── AuthContext.test.jsx        # Pruebas del contexto de autenticación
│   ├── pages/
│   │   ├── admin/
│   │   │   ├── AdminUsuarios.jsx       # Gestión de usuarios para administradores
│   │   │   └── AdminVidrios.jsx        # Gestión del catálogo de vidrios
│   │   ├── Dashboard.jsx               # Vista de pedidos y cotizaciones
│   │   ├── Login.jsx                   # Formulario de inicio de sesión
│   │   └── NewQuote.jsx                # Creación y edición de cotizaciones
│   ├── services/
│   │   ├── mocks/
│   │   │   ├── mockData.js             # Datos en memoria para modo simulación
│   │   │   └── mockHelpers.js          # Utilidades y retardo para servicios mock
│   │   ├── apiConfig.js                # URL base de la API
│   │   ├── auth.service.js             # Inicio y cierre de sesión
│   │   ├── axiosConfig.js              # Cliente Axios e interceptor JWT
│   │   ├── axiosConfig.test.js         # Pruebas del interceptor Axios
│   │   ├── cliente.service.js          # Solicitudes de clientes
│   │   ├── cotizacion.service.js       # Cotizaciones, estados, PDF y correo
│   │   ├── cotizacion.service.test.js  # Pruebas del servicio de cotización
│   │   ├── index.js                    # Exportaciones comunes de servicios
│   │   ├── pedido.service.js           # Solicitudes de pedidos y dashboard
│   │   ├── usuario.service.js          # Solicitudes de administración de usuarios
│   │   └── vidrio.service.js           # Solicitudes del catálogo de vidrios
│   ├── App.css                         # Estilos de la aplicación
│   ├── App.jsx                         # Rutas y composición principal de pantallas
│   ├── index.css                       # Estilos globales
│   ├── main.jsx                        # Inicializa React y monta la aplicación
│   └── setupTests.js                   # Configuración común de pruebas frontend
├── .dockerignore                       # Archivos excluidos del contexto Docker
├── .gitignore                          # Archivos excluidos del control de versiones
├── docker-compose.yml                  # Orquestación de frontend, API y MySQL
├── eslint.config.js                    # Reglas de análisis estático del frontend
├── index.html                          # Documento HTML de entrada de Vite
├── package-lock.json                   # Versiones exactas de dependencias npm
├── package.json                        # Dependencias y comandos npm
├── README.md                           # Documentación principal del proyecto
├── vercel.json                         # Reescritura de rutas para la SPA en Vercel
└── vite.config.js                      # Configuración de Vite, alias y Vitest
```

## 3. Funcionalidades

- **Login** (`Login.jsx`): autenticación contra el backend vía JWT; el token se guarda en `AuthContext` y se adjunta automáticamente a cada request con el interceptor de Axios.
- **Rutas protegidas** (`ProtectedRoute.jsx`): restringe el acceso a pantallas según el rol del usuario autenticado (`ADMIN` / `VENDEDOR`), redirigiendo si no corresponde.
- **Dashboard** (`Dashboard.jsx` + `OrdersTable.jsx`): listado de cotizaciones/pedidos — el vendedor ve solo los suyos, el administrador ve todos.
- **Nueva cotización** (`NewQuote.jsx` + `QuoteInfo.jsx`): registro de cliente y detalle de vidrios (tipo, medidas, cantidad), cálculo y visualización del total.
- **Detalle de pedido** (`OrderDetails.jsx` + `ActionButtons.jsx`): visualización del detalle de una cotización/pedido y acciones sobre su estado.
- **Módulo administrador**:
  - `AdminUsuarios.jsx`: CRUD de usuarios (crear, editar, desactivar).
  - `AdminVidrios.jsx`: CRUD del catálogo de tipos de vidrio.
- **Navegación**: `Sidebar.jsx` y `UserMenu.jsx` muestran el menú y los datos del usuario según su rol activo.
- **Gestión de clientes**: búsqueda y registro de clientes asociados a cotizaciones.
- **Documentos comerciales**: generación y descarga de proformas y boletas en PDF; envío por correo disponible al configurar SMTP.
- **API REST**: endpoints para autenticación, clientes, cotizaciones, pedidos, usuarios y catálogo de tipos de vidrio.

## 4. Instalación y ejecución local

### Requisitos previos

| Requisito | Uso |
|---|---|
| Node.js 22 o superior y npm | Desarrollo, pruebas y compilación del frontend. |
| Java 17 | Ejecución y pruebas locales del backend mediante Maven Wrapper. |
| Docker Engine y Docker Compose v2 | Forma recomendada de ejecutar frontend, backend y MySQL juntos. |
| MySQL 8 | Necesario solo si ejecutas el backend directamente fuera de Docker Compose. |
| SMTP | Opcional; necesario para enviar cotizaciones y boletas por correo. |

### Opción recomendada: iniciar el sistema completo con Docker Compose

Desde la raíz del repositorio:

```bash
docker compose config
docker compose up -d --build
docker compose ps
```

La interfaz queda disponible en `http://localhost`, la API en `http://localhost:8080/api` y MySQL en el puerto `3306`. El servicio de base de datos conserva sus datos en un volumen de Docker.

Para consultar los registros y detener los servicios:

```bash
docker compose logs -f
docker compose down
```

`docker compose down` conserva el volumen de MySQL. `docker compose down -v` también elimina los datos persistidos.

### Ejecución manual en desarrollo

```bash
# Clonar el repositorio
git clone https://github.com/Arelizoyarce/front_end_vitraglass.git
cd front_end_vitraglass

# Instalar dependencias del frontend
npm ci

# Levantar el servidor de desarrollo
npm run dev
```

La interfaz de desarrollo estará en `http://localhost:5173`. Para conectarla a la API, inicia MySQL y el backend Spring Boot en otra terminal:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

En Linux o macOS, usa `./mvnw spring-boot:run` desde `backend`. El backend necesita que MySQL esté iniciado y que sus variables de conexión estén configuradas en el entorno. Consulta [`backend/.env.example`](backend/.env.example) como referencia; Spring Boot no carga automáticamente ese archivo.

### Variables de entorno

Para el frontend local, crear un archivo `.env` en la raíz:

```
VITE_API_URL=http://localhost:8080/api
VITE_USE_MOCKS=false
```

`VITE_USE_MOCKS=true` permite probar la interfaz sin API usando datos simulados en memoria; esos cambios no se guardan y el modo mock no valida contraseñas.

Docker Compose permite configurar puertos, credenciales de MySQL, el secreto JWT y correo SMTP mediante variables de entorno. Cambia las credenciales y secretos predeterminados antes de exponer el sistema fuera de un entorno local. No publiques archivos `.env` ni secretos reales.

## 5. Flujo de trabajo con Git

- `main`: rama principal, siempre estable.
- `feat/<funcionalidad>`: una rama por funcionalidad, creada a partir de `main`.
- Commits descriptivos por cada avance individual.
- Al terminar una funcionalidad, se abre PR / se hace merge a `main` (resolviendo conflictos si los hubiera).

```bash
git checkout main
git pull origin main
git checkout -b feat/nombre-funcionalidad
# ... trabajo y commits ...
git push origin feat/nombre-funcionalidad
# merge a main vía Pull Request o merge local
```

## 6. Equipo

| Integrante | Código UTP | Usuario GitHub | Rol Técnico Principal |
|---|:---:|---|---|
| **More Manrique, Renzo José** | `U22228363` | [`@Aryi-MM`](https://github.com/Aryi-MM) | Control de Versiones, Ramas & Seguridad Spring |
| **Oyarce Franco, Cynthia Areliz** | `U23208307` | [`@Arelizoyarce`](https://github.com/Arelizoyarce) | Frontend Architect, Code Reviewer & Release Lead |
| **Silva Saavedra, Joseph Gabriel** | `U22219400` | [`@SugaAG`](https://github.com/SugaAG) | Business Logic, Catálogo de Vidrios & Rutas RBAC |
| **Vargas Huamán, Frank Emiliano** | `U23243651` | [`@frankitoromas-tech`](https://github.com/frankitoromas-tech) | CI/CD Pipeline Architect, Vitest Suite & QA Lead |
| **Juárez Huarcaya, Jhair Luis Ángel** | `U22224474` | [`@jhair78`](https://github.com/jhair78) | CD Cloud Deployment, Issues Trazabilidad & Vercel |

---

## 7. Integración Continua con GitHub Actions (Práctica N.° 13 - Semana 13)

### 7.1. Propósito del Flujo Automatizado
Garantizar la estabilidad, integridad y calidad del frontend de **VitraGlass** ante cada cambio propuesto. Dado que el aplicativo gestiona autenticación JWT, control de roles (`ADMIN` y `VENDEDOR`), cotizaciones dinámicas y comunicación asíncrona mediante Axios, el pipeline asegura de manera automática que ningún commit o Pull Request rompa la lógica central antes de integrarse a la rama principal `main`.

### 7.2. Trazabilidad y Enlace a las Ejecuciones
* **Historial de Ejecuciones (GitHub Actions):** [https://github.com/Arelizoyarce/front_end_vitraglass/actions](https://github.com/Arelizoyarce/front_end_vitraglass/actions)
* **Archivo de Configuración:** [`.github/workflows/ci.yml`](.github/workflows/ci.yml)

### 7.3. Procedimiento Técnico Realizado por el Equipo
1. **Definición del Pipeline:** Se configuró el runner `ubuntu-latest` con Node.js 22 para dispararse ante eventos de `push` y `pull_request`.
2. **Instalación Limpia:** Se ejecuta `npm ci` para garantizar que las dependencias coincidan exactamente con `package-lock.json`.
3. **Suite de Pruebas Unitarias:** Ejecución automática de `npm test` con **Vitest** y **React Testing Library**:
   * `src/components/ProtectedRoute.test.jsx`: Verificación de control de acceso según roles y redirección.
   * `src/context/AuthContext.test.jsx`: Verificación de login, logout, persistencia y limpieza de tokens en `localStorage`.
   * `src/services/axiosConfig.test.js`: Verificación de inyección de encabezados `Authorization: Bearer <token>`.
4. **Validación de Compilación:** Ejecución de `npm run build` con Vite para descartar errores de empaquetado y sintaxis.

### 7.4. Respuestas Técnicas a la Actividad 6 de la Guía
* **1. ¿Qué evento activa el workflow?**  
  El workflow está configurado para activarse automáticamente ante dos eventos de GitHub: cualquier `push` enviado hacia la rama `main` y ante la apertura o sincronización de un `pull_request` dirigido a `main`. Esto asegura validación continua tanto en el desarrollo sobre ramas aisladas como en la fase de integración previa a la rama principal.
* **2. ¿Qué verifica la prueba automatizada?**  
  Verifica de forma aislada y determinista las reglas fundamentales del frontend:
  1. Que las rutas protegidas no sean accesibles para usuarios sin autenticación o con rol insuficiente.
  2. Que el contexto global de autenticación almacene, propague y elimine correctamente las credenciales JWT en el navegador.
  3. Que el interceptor de Axios inyecte el Bearer token en las peticiones salientes.
  4. Que la compilación de producción de Vite termine sin fallos de bundling ni dependencias rotas.
* **3. ¿Qué diferencia existe entre un commit y una ejecución de Actions?**  
  Un **commit** es una confirmación estática que registra una instantánea de cambios en el historial de Git (código fuente y metadatos del autor). Una **ejecución de Actions** es un proceso dinámico de cómputo en la nube: GitHub levanta una máquina virtual efímera (Ubuntu), clona el repositorio en el estado de ese commit, descarga dependencias, compila y ejecuta las pruebas de forma aislada para emitir un veredicto de éxito (`Success`) o fracaso (`Failure`).
* **4. ¿Qué ventaja ofrece detectar un error antes de integrar más cambios?**  
  Permite aislar la causa raíz de inmediato con un costo de corrección mínimo (*shift-left testing*). Si se integra un cambio defectuoso a `main`, se contamina la base compartida, afectando a los demás integrantes del equipo e incrementando drásticamente el tiempo de depuración. La detección temprana garantiza que solo código probado y estable forme parte del producto entregable.

## 8. Entrega Continua (CD), Despliegue en la Nube y Versión de Producción (APF3 - Semana 15)

### 8.1. Propósito, Estado de Versión y Entorno en la Nube
Para el hito **APF3 (Semana 15)** de la asignatura *Herramientas de Desarrollo*, el equipo consolidó la integración continua y configuró la **Entrega Continua (CD)** hacia la plataforma en la nube **Vercel** conectada al backend en **Railway**, dejando disponible una versión estable (`v1.0.0`) para auditoría técnica, pruebas funcionales por roles y evaluación académica.

* **URL Oficial de Producción en Vercel:** [https://front-end-vitraglass.vercel.app](https://front-end-vitraglass.vercel.app)
* **API Backend en Railway:** [https://backend-production-32d9f226.up.railway.app](https://backend-production-32d9f226.up.railway.app)
* **Plataforma de Despliegue (CD):** Vercel Edge Network
* **Estado de la Versión:** `v1.0.0` (Rama `main` consolidada — Releases: [`front_end_vitraglass/releases`](https://github.com/Arelizoyarce/front_end_vitraglass/releases))
* **Mecanismo de Despliegue Continuo (CD):** Vercel se encuentra enlazado al repositorio de GitHub mediante webhooks automáticos. Cada commit o Pull Request validado e integrado en la rama `main` dispara de forma inmediata el proceso de construcción (*bundling*) y propagación global de artefactos estáticos en la red perimetral de Vercel en ~23 segundos, garantizando *Zero-Downtime Deployment*.

```
[ Desarrollador ] ──> git push / PR ──> [ GitHub Actions (CI) ]
                                                │ (npm ci, test, build)
                                                ▼
                                         [ Rama `main` ]
                                                │ (Webhook CD)
                                                ▼
                                       [ Vercel Cloud (CD) ] ──> https://front-end-vitraglass.vercel.app ──> [ Railway API ]
```

### 8.2. Matriz de Trazabilidad de Incidencias (Issues APF3 - Criterio 8.2 Rúbrica)
En cumplimiento estricto del acápite **8.2 (Evidencias obligatorias)** de los lineamientos del proyecto, a continuación se detalla la relación bidireccional entre las incidencias (*Issues*), los responsables, los commits/PRs de resolución y el resultado funcional obtenido:

| Issue # | Título / Requerimiento Técnico | Tipo | Responsable | Commit / PR Vinculado | Estado | Resultado / Criterio de Aceptación |
|:---:|---|:---:|:---:|:---:|:---:|---|
| **#45** | Configurar entrega continua (CD) y despliegue en la nube | DevOps / CD | Jhair Juárez (`@jhair78`) | Commit [`1c9605f`](https://github.com/Arelizoyarce/front_end_vitraglass/commit/1c9605fc4ec290a4ff728caf14a6bc42e03f1d01) | **Cerrado** (Done) | Workflow `.github/workflows/ci.yml` actualizado con job `Pruebas, compilación y versión candidata (CI/CD)`. Se habilitó la vinculación con Vercel para despliegue automatizado ante cada integración en `main`. |
| **#46** | Actualizar `README.md` con URL de entorno en nube y estado de versión | Documentación | Jhair Juárez (`@jhair78`) / Frank Vargas (`@frankitoromas-tech`) | Commit [`b0df8b9`](https://github.com/Arelizoyarce/front_end_vitraglass/commit/b0df8b95c4b8ad8d65f16f64acd5c192a18a4801) / PR [#48](https://github.com/Arelizoyarce/front_end_vitraglass/pull/48) | **Cerrado** (Done) | Documentación técnica enriquecida con badges de estado, matriz de incidencias, enlace al entorno cloud en Vercel, credenciales de prueba y arquitectura de ejecución. |
| **#47** | Validar flujo de autenticación JWT y cotizaciones en el entorno de nube | QA / Pruebas Cloud | Jhair Juárez (`@jhair78`) | Validación en Vercel [`front-end-vitraglass.vercel.app`](https://front-end-vitraglass.vercel.app) | **Cerrado** (Done) | Verificación exitosa en navegador: carga de la SPA en nube, inicio de sesión por roles (`ADMIN` y `VENDEDOR`), almacenamiento del token en `localStorage` y ruteo protegido sin caídas de servidor. |
| **#19** | Servicio de cálculo de cotizaciones y endpoints REST | Backend / Feature | Frank Vargas (`@frankitoromas-tech`) | PR [#21](https://github.com/Arelizoyarce/front_end_vitraglass/pull/21) / Commit `863d29d` | **Cerrado** (Merged) | Algoritmo de cálculo de área ($m^2$), recargos por acabados y persistencia relacional de cotizaciones y detalles en MySQL. |
| **#17** | Endpoints REST para catálogo y administración de vidrios | Backend / Feature | Joseph Silva (`@SugaAG`) | PR [#20](https://github.com/Arelizoyarce/front_end_vitraglass/pull/20) / Commit `a521420` | **Cerrado** (Merged) | Capa CRUD completa para gestión de vidrios (precios por metro cuadrado, grosor en mm y activación lógica). |
| **#24** | Endpoints REST y capa de servicios de clientes | Backend / Feature | Cynthia Oyarce (`@Arelizoyarce`) | PR [#29](https://github.com/Arelizoyarce/front_end_vitraglass/pull/29) / Commit `b17856b` | **Cerrado** (Merged) | Servicios de consulta y registro de clientes comerciales con validación de datos de contacto. |
| **#7, #8** | Seguridad Spring Security, JwtFilter y controladores de usuarios | Backend / Security | Renzo More (`@Aryi-MM`) | PR [#22](https://github.com/Arelizoyarce/front_end_vitraglass/pull/22) / Commit `0252859` | **Cerrado** (Merged) | Interceptor de seguridad HTTP, validación de firmas JWT y endpoints de autenticación y roles de usuario. |
| **#1, #2** | Modelo entidad-relación y servicio de gestión de pedidos | Backend / Feature | Jhair Juárez (`@jhair78`) | PR [#27](https://github.com/Arelizoyarce/front_end_vitraglass/pull/27), PR [#30](https://github.com/Arelizoyarce/front_end_vitraglass/pull/30) | **Cerrado** (Merged) | Entidades JPA de pedidos, trazabilidad de estados (`COTIZADO`, `EN_PROCESO`, `ENTREGADO`) y repositorio de auditoría. |
| **#3, #4** | Generación de boletas en PDF y despacho automatizado por correo | Backend / Integración | Frank Vargas (`@frankitoromas-tech`) | PR [#31](https://github.com/Arelizoyarce/front_end_vitraglass/pull/31), PR [#33](https://github.com/Arelizoyarce/front_end_vitraglass/pull/33) | **Cerrado** (Merged) | Pipeline de renderizado de boletas PDF comerciales y motor SMTP asíncrono para notificación al cliente. |

### 8.3. Credenciales y Guía de Validación en el Entorno Cloud

Para facilitar la revisión por parte del docente y la comunidad académica, el despliegue en Vercel conectado a la API de Railway cuenta con cuentas de prueba preconfiguradas que permiten auditar los dos perfiles principales del sistema:

| Perfil / Rol | Correo Electrónico | Contraseña de Prueba | Permisos y Vistas Accesibles | Restricciones de Seguridad |
|---|---|:---:|---|---|
| **Administrador (`ADMIN`)** | `admin@vitroglass.com` | `Admin123!` | • Acceso global al sistema.<br>• Visualización consolidada de **todas** las cotizaciones y pedidos en `/dashboard`.<br>• CRUD completo de usuarios en `/admin/usuarios`.<br>• Catálogo maestro de vidrios en `/admin/vidrios`. | Sin restricciones. Control total sobre el catálogo y usuarios. |
| **Vendedor (`VENDEDOR`)** | `sofia@vitroglass.com`<br>*(o `carlos@vitroglass.com`)* | `Vendedor123!` | • Acceso exclusivo al Dashboard personal (`/dashboard`).<br>• Registro dinámico de cotizaciones en `/nueva-cotizacion`.<br>• Cálculo en tiempo real de áreas y presupuestos. | **Bloqueo estricto por `ProtectedRoute.jsx`:** Cualquier intento de acceder a `/admin/usuarios` o `/admin/vidrios` es interceptado y redirigido al Dashboard. |

#### Arquitectura de Ejecución de la Previsualización (Dual-Engine)
El frontend desplegado en Vercel opera bajo una arquitectura desacoplada de alto rendimiento:
1. **Modo Producción Conectado (Full Backend API en Railway):**  
   Al configurar las variables de entorno en Vercel:
   ```env
   VITE_API_URL=https://backend-production-32d9f226.up.railway.app/api
   VITE_USE_MOCKS=false
   ```
   El interceptor global de Axios redirige el 100% de las peticiones HTTP hacia el backend Spring Boot en Railway, inyectando de forma automática la cabecera `Authorization: Bearer <token>` para validar tokens criptográficos emitidos por el servidor.
2. **Modo Previsualización Cloud Autónoma (Mock Engine):**  
   Para entornos sin conexión a la base de datos, el frontend incorpora una capa de servicios desacoplada (`src/services/mocks/`) con mutaciones en memoria y latencia simulada (`delay()`). Esta capa valida de forma determinista el ciclo completo de autenticación JWT, persistencia de sesión en `localStorage`, control de roles mediante `ProtectedRoute.jsx` y operaciones sobre el catálogo de vidrios y cotizaciones.

### 8.4. Evidencias de Ejecución del Pipeline y Auditoría de Calidad
* **Historial de Ejecuciones CI/CD en GitHub:** [https://github.com/Arelizoyarce/front_end_vitraglass/actions](https://github.com/Arelizoyarce/front_end_vitraglass/actions)
* **Despliegue Activo en Vercel:** [https://front-end-vitraglass.vercel.app](https://front-end-vitraglass.vercel.app)
* **Comandos de Auditoría Local:**
  ```bash
  # Ejecutar suite de pruebas unitarias
  npm test

  # Verificar compilación de producción
  npm run build
  ```

---

## 9. Documentación y Entregables del Proyecto

El proyecto **VitraGlass** implementa un modelo de gobernanza técnica y documentación viva acorde a los estándares de evaluación de la Universidad Tecnológica del Perú (UTP) para la asignatura **Herramientas de Desarrollo** (Sección 57524).

### 9.1. Documentación y recursos disponibles

| Entregable | Formato | Ubicación / Enlace | Descripción y Contenido Clave |
| :--- | :---: | :--- | :--- |
| **Guía de despliegue** | Markdown | [`deploy/README.md`](deploy/README.md) | Arquitectura de contenedores y comandos de ejecución. |
| **Plantilla de configuración del backend** | ENV | [`backend/.env.example`](backend/.env.example) | Variables de entorno de referencia para base de datos, JWT, CORS y correo. |
| **Integración continua** | YAML | [`.github/workflows/ci.yml`](.github/workflows/ci.yml) | Pruebas y builds automatizados del frontend y backend, validación de Compose y construcción de imágenes. |
| **Ejecuciones del pipeline** | GitHub Actions | [Historial de Actions](https://github.com/Arelizoyarce/front_end_vitraglass/actions) | Historial de ejecuciones de integración continua. |
| **Aplicación web** | Vercel | [front-end-vitraglass.vercel.app](https://front-end-vitraglass.vercel.app) | Acceso al frontend oficial publicado que consume Railway. |
| **Estado de la API** | Railway | [Endpoint de salud](https://backend-production-32d9f226.up.railway.app/actuator/health) | Verificación del estado del servicio backend. |
| **Seguimiento de incidencias** | GitHub | [Issues del repositorio](https://github.com/Arelizoyarce/front_end_vitraglass/issues) | Registro y seguimiento de incidencias del proyecto. |

### 9.2. Runbooks de Ejecución y Validación Rápida

#### A. Verificación del Pipeline de Integración Continua (Local)
Para ejecutar localmente la misma suite de validación que corre en el runner de GitHub Actions:
```bash
# 1. Instalación determinista
npm ci

# 2. Ejecución de pruebas unitarias
npm test

# 3. Verificación de compilación de producción
npm run build
```

#### B. Validación de la Aplicación en la Nube
1. Ingrese a la URL oficial de producción: [https://front-end-vitraglass.vercel.app](https://front-end-vitraglass.vercel.app).
2. Utilice las siguientes credenciales válidas contra Railway para auditar el control de acceso basado en roles:
   - **Administrador (`ADMIN`):** `admin@vitroglass.com` | Clave: `Admin123!` (Acceso total: gestión de usuarios en `/admin/usuarios`, catálogo de vidrios en `/admin/vidrios` y visión global de cotizaciones en `/dashboard`).
   - **Vendedor (`VENDEDOR`):** `sofia@vitroglass.com` *(o `carlos@vitroglass.com`)* | Clave: `Vendedor123!` (Acceso exclusivo a cotizaciones y pedidos propios; redirección forzada y bloqueo por `ProtectedRoute.jsx` ante cualquier intento de acceso a rutas administrativas).

---

### 9.5. Matriz de Roles y Responsabilidades del Equipo (Grupo 6)

| Integrante | Código UTP | Usuario GitHub | Rama / Módulo | Responsabilidad Asignada |
|---|:---:|---|---|---|
| **More Manrique, Renzo José** | `U22228363` | [`@Aryi-MM`](https://github.com/Aryi-MM) | `fix/security-props` | Saneamiento de propiedades y variables de entorno. |
| **Oyarce Franco, Cynthia Areliz** | `U23208307` | [`@Arelizoyarce`](https://github.com/Arelizoyarce) | `feat/apf3-readme` | Arquitectura frontend, revisión de PRs y releases. |
| **Silva Saavedra, Joseph Gabriel** | `U22219400` | [`@SugaAG`](https://github.com/SugaAG) | `fix/admin-routes` | Rutas RBAC, catálogo de vidrios y componentes UI. |
| **Vargas Huamán, Frank Emiliano** | `U23243651` | [`@frankitoromas-tech`](https://github.com/frankitoromas-tech) | `feat/ci-pipeline` | Pipeline CI/CD, suite Vitest y calidad de código. |
| **Juárez Huarcaya, Jhair Luis Ángel** | `U22224474` | [`@jhair78`](https://github.com/jhair78) | `feat/cd-vercel` | Despliegue CD en Vercel, issues #45-#47 y validación. |

---

## 10. Contenedores y despliegue de la solución

Esta sección complementa la documentación anterior con los componentes incorporados para empaquetar y ejecutar la solución completa. Se mantienen los apartados previos del README y se documentan aquí los cambios de esta etapa.

### 10.1. Componentes añadidos

| Componente | Archivo o ubicación | Propósito |
|---|---|---|
| Docker Compose | [`docker-compose.yml`](docker-compose.yml) | Orquesta frontend, backend y MySQL en una red privada; define puertos, variables, healthchecks y persistencia de datos. |
| Imagen del frontend | [`deploy/docker/Dockerfile.frontend`](deploy/docker/Dockerfile.frontend) | Construcción multi-stage con Node.js 22 y servicio de archivos estáticos mediante Nginx Alpine. |
| Configuración Nginx | [`deploy/docker/nginx.conf`](deploy/docker/nginx.conf) | Enrutamiento SPA, compresión, caché de assets, cabeceras HTTP y endpoint `/healthz`. |
| Imagen del backend | [`backend/Dockerfile`](backend/Dockerfile) | Construcción multi-stage con Maven y Java 17; la imagen de ejecución utiliza un usuario no privilegiado. |
| Configuración de despliegue | [`deploy/README.md`](deploy/README.md) | Detalle de arquitectura de contenedores y procedimientos de ejecución. |
| Variables de backend | [`backend/.env.example`](backend/.env.example) | Plantilla de parámetros para conexión a base de datos, JWT, CORS y correo. |
| CI ampliada | [`.github/workflows/ci.yml`](.github/workflows/ci.yml) | Comprueba frontend y backend, valida Compose, construye ambas imágenes y realiza verificaciones remotas de disponibilidad. |

### 10.2. Arquitectura y flujo de ejecución

Docker Compose define tres servicios:

1. **Frontend:** aplicación React compilada y servida con Nginx en el puerto `80`; incluye fallback de React Router y endpoint de salud `/healthz`.
2. **Backend:** API Spring Boot con Java 17 en el puerto `8080`; depende de la disponibilidad de MySQL y expone `/actuator/health`.
3. **MySQL:** base de datos MySQL 8 en el puerto `3306`, con volumen nombrado para conservar información entre reinicios.

El backend responde en `http://localhost:8080/api` y el frontend se abre en `http://localhost` al usar los puertos predeterminados.

### 10.3. Inicio, verificación y detención

Desde la raíz del proyecto:

```bash
# Revisar la configuración antes de iniciar los contenedores
docker compose config

# Construir las imágenes y levantar los servicios
docker compose up -d --build

# Revisar estado y healthchecks
docker compose ps

# Consultar logs
docker compose logs -f

# Detener los servicios y conservar los datos de MySQL
docker compose down
```

Para eliminar también el volumen persistente de la base de datos se puede ejecutar `docker compose down -v`. Esta operación borra los datos locales de MySQL.

### 10.4. Integración continua y despliegue

El workflow de GitHub Actions contiene verificaciones para el frontend (instalación, pruebas Vitest y build de Vite), backend (pruebas y empaquetado Maven), sintaxis de Docker Compose y construcción de las imágenes de frontend y backend. También incluye sondas HTTP para las direcciones configuradas de Railway y Vercel; el job de comprobación del despliegue remoto está definido como no bloqueante (`continue-on-error`).

La aplicación frontend se encuentra publicada en [Vercel](https://front-end-vitraglass.vercel.app) y la API configurada en [Railway](https://backend-production-32d9f226.up.railway.app/actuator/health). La sonda de salud de la API responde `UP` al momento de preparar esta documentación. La disponibilidad de servicios externos puede variar.

### 10.5. Configuración de entorno y seguridad

- El archivo [`backend/.env.example`](backend/.env.example) sirve de referencia para configurar conexión a base de datos, secreto JWT, CORS y SMTP.
- Docker Compose admite la personalización de puertos y parámetros de MySQL mediante variables de entorno; para despliegues distintos del entorno local, configura valores propios.
- No publiques contraseñas, archivos `.env` ni secretos reales. Reemplaza cualquier valor predeterminado de desarrollo, en particular `JWT_SECRET` y las credenciales de MySQL, antes de exponer los servicios.
- El sembrado inicial del backend crea estados de pedido, tipos de vidrio y cuentas de demostración cuando las tablas están vacías. Desactiva o configura adecuadamente esta opción para entornos compartidos.
- El correo requiere credenciales SMTP válidas; sin ellas, las funciones de envío de documentos no quedan configuradas para su uso.
