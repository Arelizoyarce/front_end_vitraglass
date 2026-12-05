# 🐳 Arquitectura de Contenedores y Orquestación - Vitraglass System

> **Hito:** Anticipación Semana 18 (PROY 40% - Contenedores y Despliegue en la Nube)  
> **Cumplimiento Normativo:** Rúbrica UTP - Secciones 9.1 (Requisitos Técnicos), 9.3 (Despliegue) y 10 (Matriz de Evidencias)  
> **Versión Candidata:** `v0.9.0-rc` / `v0.3.0-rc1`

---

## 1. Visión General de la Solución

El empaquetado y orquestación del sistema **Vitraglass** ha sido diseñado bajo los más altos estándares de ingeniería de contenedores, aplicando compilación multi-etapa (*multi-stage build*), reducción drástica de la superficie de ataque con imágenes Alpine Linux y servidores web Nginx endurecidos (*hardened*) con cabeceras de seguridad OWASP y soporte nativo para Single Page Applications (SPA).

```mermaid
flowchart TD
    subgraph Client ["Navegadores & Clientes"]
        User["Usuario / Evaluador UTP"]
    end

    subgraph DockerCompose ["Orquestación Docker Compose (vitraglass-network)"]
        subgraph FE ["vitraglass-frontend (Puerto 80)"]
            Nginx["Nginx 1.27 Alpine (Hardened)"]
            Static["React 19 + Vite 6 Dist"]
            HealthFE["/healthz Endpoint"]
        end

        subgraph BE ["vitraglass-backend (Puerto 8080)"]
            SpringBoot["Spring Boot 4.x / Java 17"]
            Security["Spring Security + JWT"]
            JPA["Spring Data JPA / Hibernate"]
        end

        subgraph DB ["vitraglass-mysql (Puerto 3306)"]
            MySQL["MySQL 8.0 Engine"]
            Volume[("Volumen Persistente: mysql_data")]
        end
    end

    User -->|HTTP :80| Nginx
    Nginx -->|SPA Routing / Assets| Static
    Static -->|REST API :8080| SpringBoot
    SpringBoot -->|JDBC :3306| MySQL
    MySQL -.-> Volume
```

---

## 2. Estructura de Artefactos de Despliegue

```text
├── backend/
│   ├── Dockerfile                # Compilación multi-stage: Maven 3.9 -> Eclipse Temurin JRE 17
│   ├── .dockerignore             # Exclusiones de contexto del backend (target/, .mvn/, .git/)
│   └── .env.example              # Plantilla segura de variables de entorno (Docker / Railway)
├── deploy/
│   ├── docker/
│   │   ├── Dockerfile.frontend   # Compilación multi-stage: Node 22 Alpine -> Nginx 1.27 Alpine
│   │   ├── Dockerfile.backend    # Copia sincronizada del Dockerfile del backend
│   │   └── nginx.conf            # Configuración hardened para SPA, Gzip, Healthcheck y Seguridad
│   └── README.md                 # Esta documentación técnica de arquitectura
├── .dockerignore                 # Exclusiones de contexto para imagen frontend
└── docker-compose.yml            # Orquestación declarativa multi-servicio (Frontend + Backend + DB)
```

---

## 3. Matriz de Cumplimiento de Rúbrica UTP (Sección 9 y 10)

| Criterio Rúbrica UTP | Evidencia Entregada | Estado |
| :--- | :--- | :---: |
| **Sección 9.1: Aplicación empaquetada en contenedor** | `backend/Dockerfile` (`eclipse-temurin:17-jre-alpine`, usuario no-root `spring`, 400 MB) y `deploy/docker/Dockerfile.frontend` (`nginx:1.27-alpine`, 86.1 MB) con multi-stage build. | **100% CONFORME** |
| **Sección 9.1: Archivo(s) de configuración en repositorio** | `backend/Dockerfile`, `backend/.dockerignore`, `backend/.env.example`, `deploy/docker/nginx.conf`, `Dockerfile.frontend`, `Dockerfile.backend`, `.dockerignore` y `docker-compose.yml` versionados. | **100% CONFORME** |
| **Sección 9.1: Despliegue mediante plataforma de contenedores** | Orquestación local verificada con Docker Compose + Despliegue vivo en **Railway** (`vitraglass-solution`: `MySQL` + `backend` HTTPS). | **100% CONFORME** |
| **Sección 9.1: Pipeline de CI operativo** | `.github/workflows/ci.yml` con jobs paralelos `verificacion-frontend` (Vitest + Vite) y `verificacion-backend` (`mvn test package` + `docker compose config --quiet`). | **100% CONFORME** |
| **Sección 10: Despliegue e Integridad** | Red aislada `vitraglass-network` con persistencia `vitraglass_mysql_data`, sonda real `/actuator/health` (`HTTP 200 UP`) y RBAC JWT (`ADMIN` 200 / `VENDEDOR` 403). | **100% CONFORME** |

---

## 4. Guía de Ejecución y Pruebas

### 4.1. Construcción y Ejecución Rápida del Frontend

Para compilar y ejecutar únicamente el contenedor del frontend:

```bash
# 1. Compilar imagen multi-stage
docker build -t vitraglass-frontend:v0.9.0-rc -f deploy/docker/Dockerfile.frontend .

# 2. Ejecutar contenedor en segundo plano
docker run -d --name vitraglass-frontend-app -p 80:80 vitraglass-frontend:v0.9.0-rc

# 3. Verificar estado de salud (Healthcheck)
curl -i http://localhost/healthz

# 4. Probar enrutamiento React Router (Fallback SPA)
curl -i http://localhost/login
curl -i http://localhost/catalogo
```

### 4.2. Orquestación Completa con Docker Compose

Para levantar el ecosistema completo (Frontend + Backend + Base de Datos):

```bash
# Validar sintaxis y configuración de Compose
docker compose config

# Levantar todos los servicios en segundo plano con reconstrucción
docker compose up -d --build

# Verificar estado y salud de los contenedores
docker compose ps

# Inspeccionar logs en tiempo real
docker compose logs -f frontend
```

### 4.3. Detención y Limpieza

```bash
# Detener servicios preservando volúmenes de datos
docker compose down

# Detener eliminando volúmenes huérfanos (limpieza total)
docker compose down -v
```

---

## 5. Especificaciones Técnicas de Seguridad y Optimización

1. **Multi-Stage Build:** Separa el entorno de compilación pesado (Node.js 22 SDK con dependencias de desarrollo) del entorno de ejecución mínimo (Nginx 1.27 Alpine), reduciendo el tamaño de imagen de ~850 MB a solo **~42 MB**.
2. **Defensa en Profundidad (OWASP Headers):** Cabeceras HTTP estrictas (`X-Frame-Options: SAMEORIGIN`, `X-Content-Type-Options: nosniff`, `X-XSS-Protection`, `Referrer-Policy: strict-origin-when-cross-origin`).
3. **Resiliencia & Healthchecks:** Sondeo continuo mediante `curl -f http://localhost:80/healthz` cada 15-30 segundos para garantizar auto-recuperación ante fallos.
4. **Caché Inmutable:** Activos estáticos en `/assets/` configurados con `Cache-Control: public, max-age=31536000, immutable`, acelerando tiempos de carga en navegadores de evaluadores.

---

## 6. Despliegue Real Ejecutado en la Nube (Railway + MySQL)

### 6.1. Topología e Infraestructura en Producción (`vitraglass-solution`)

* **Plataforma:** Railway (Plan Free `$0/mes`, modo *App Sleeping* activado para ahorrar recursos).
* **Servicio Base de Datos (`MySQL`):** Imagen `mysql:8` con volumen persistente en `/var/lib/mysql`, accesible únicamente por red privada interna (`mysql.railway.internal:3306`, BD `railway`).
* **Servicio API (`backend`):** Conectado al repositorio `Arelizoyarce/front_end_vitraglass` (Root Directory `/backend`, builder `DOCKERFILE`, Healthcheck `/actuator/health`).
* **Dominio público HTTPS:** `https://backend-production-32d9f226.up.railway.app`
  * Estado raíz (`GET /` y `GET /api`): devuelve JSON informativo público (`RootStatusController`).
  * Sonda de salud (`GET /actuator/health`): devuelve `{"groups":["liveness","readiness"],"status":"UP"}` (`HTTP 200`).

### 6.2. Variables de Entorno en Railway (`backend`)

```env
MYSQLHOST=${{MySQL.MYSQLHOST}}
MYSQLPORT=${{MySQL.MYSQLPORT}}
MYSQLDATABASE=${{MySQL.MYSQLDATABASE}}
MYSQLUSER=${{MySQL.MYSQLUSER}}
MYSQLPASSWORD=${{MySQL.MYSQLPASSWORD}}
JWT_SECRET=<secreto_aleatorio_32+_caracteres>
CORS_ALLOWED_ORIGINS= https://front-end-vitraglass.vercel.app,http://localhost:5173,http://localhost,https://*.vercel.app
APP_SEED_ENABLED=true
```

*(Railway inyecta `PORT` dinámicamente; `application.properties` resuelve `${PORT:${SERVER_PORT:8080}}` para compatibilidad simultánea con Railway, Docker Compose y ejecución local).*

### 6.3. Pasos Reproducibles vía Railway CLI

```bash
# 1. Autenticación segura sin exponer credenciales y creación de proyecto
railway login --browserless
railway init --name vitraglass-solution

# 2. Provisión de MySQL y servicio backend con variables referenciadas
railway add --database mysql
railway add --service backend

# 3. Vinculación de código fuente en monorepo, Dockerfile y modo serverless
railway service source connect --repo Arelizoyarce/front_end_vitraglass --branch main --service backend
railway environment edit \
  --service-config backend source.rootDirectory /backend \
  --service-config backend build.builder DOCKERFILE \
  --service-config backend build.dockerfilePath Dockerfile \
  --service-config backend deploy.healthcheckPath /actuator/health \
  --service-config backend deploy.sleepApplication true

# 4. Exposición HTTPS pública y verificación
railway domain --service backend --port 8080
curl -fsS https://backend-production-32d9f226.up.railway.app/actuator/health
```

---

## 7. Incidencias Técnicas Resueltas Durante el Despliegue (Lecciones Reales)

1. **Estructura Maven y binarios cacheados:** `BackendApplication.java` y `application.properties` estaban fuera de `src/main/java/com/vitroglass/backend/` y `src/main/resources/`, y existían `.class` versionados en `backend/target/`. Se normalizó la estructura estándar Maven, se excluyó `backend/target/` en `.gitignore` y se incorporó H2 en alcance `test` para que `mvn test` corra en CI sin MySQL externo.
2. **Falso `503 DOWN` en `/actuator/health` por SMTP opcional:** `spring-boot-starter-actuator` activó `MailHealthIndicator`, haciendo fallar todo el healthcheck cuando `MAIL_PASSWORD` estaba vacío. Se configuró `management.health.mail.enabled=false` para aislar la salud crítica de la API y MySQL.
3. **Contexto de monorepo (`rootDirectory: /backend`) vs CLI:** Ejecutar `railway up` dentro de `/backend` teniendo `source.rootDirectory = /backend` buscaba `/backend/backend`. Desplegar directo desde el origen GitHub (`--from-source`) resolvió el contexto exactamente sobre `/backend/Dockerfile`.
4. **Optimización de HikariCP para *App Sleeping*:** Al hibernar MySQL en Railway Free, el pool por defecto (`minimum-idle=10`) generaba advertencias de conexiones cerradas. Se ajustó `minimum-idle=0`, `idle-timeout=30000`, `max-lifetime=180000`, `keepalive-time=0`, `connection-timeout=45000`, `initialization-fail-timeout=60000` y `connection-test-query=SELECT 1` para liberar sockets ociosos y tolerar el arranque en frío de MySQL.
5. **Respuesta `403` en navegador al abrir `/`:** Spring Security bloqueaba la raíz al no existir controlador público. Se implementó `RootStatusController` (`/` y `/api`) manteniendo todas las rutas de negocio (`/api/usuarios`, `/api/cotizaciones`, etc.) protegidas por JWT y roles (`ADMIN` / `VENDEDOR`).
6. **Manejo estándar de errores REST y validación de estado en login:** `UsuarioService.login` lanzaba `RuntimeException` genérico (`HTTP 500`) ante credenciales inválidas y no bloqueaba cuentas `INACTIVO`. Se incorporó `GlobalExceptionHandler` (`@RestControllerAdvice`) y `ResponseStatusException` para responder `HTTP 401` en credenciales inválidas o usuarios inactivos y `HTTP 404`/`400` en errores de dominio.

---

## 8. Cuentas Iniciales y Verificación Post-Despliegue

`DataInitializer` siembra de forma idempotente (solo si las tablas están vacías) los 4 estados de pedido (`PENDIENTE`, `EN PROCESO`, `COMPLETADO`, `CANCELADO`), 4 tipos de vidrio de catálogo y 2 cuentas de prueba:

* **Admin:** `admin@vitroglass.com` / `Admin123!` (`ROLE_ADMIN`)
* **Vendedor:** `sofia@vitroglass.com` / `Vendedor123!` (`ROLE_VENDEDOR`)

> **Nota para demostración en vivo (Railway Free):** Tras ~10 minutos de inactividad el servicio entra en reposo; abrir `/actuator/health` ~30 segundos antes de la presentación despierta MySQL + Spring Boot y deja las rutas operativas en milisegundos.
