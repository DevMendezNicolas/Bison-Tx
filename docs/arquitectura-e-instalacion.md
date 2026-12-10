# Guía Técnica: Instalación, Stack y Arquitectura de Bison-tx

Este documento detalla los requisitos técnicos, el procedimiento paso a paso para levantar **Bison-tx** en un entorno local, el stack tecnológico utilizado, la arquitectura del proyecto y el modelo de persistencia versionado.

---

## 1. Stack Tecnológico

Bison-tx es un **monolito web en capas organizado por Feature Folders**, con renderizado del lado del servidor (**SSR**) e interactividad progresiva de solo lectura vía **HTMX**, sin paso de compilación Node.js en frontend.

### Backend y Núcleo
| Capa / Función | Tecnología | Versión / Detalle |
| --- | --- | --- |
| Lenguaje | **Java** | 21 (LTS) — uso de `record` para DTOs e inyección por constructor (sin Lombok) |
| Framework principal | **Spring Boot** | `4.2.0` (`spring-boot-starter-parent`) |
| Web MVC y Validación | **Spring Web MVC + Bean Validation** | `spring-boot-starter-webmvc`, `spring-boot-starter-validation` |
| Seguridad | **Spring Security + JJWT** | `spring-boot-starter-security`, `io.jsonwebtoken` (`0.12.6`, HS256 en cookie `HttpOnly`) |
| Análisis de nulabilidad | **JSpecify** | `org.jspecify.annotations` (`@Nullable`) integrado en Spring Framework 7 / Boot 4 |
| Gestor de dependencias | **Apache Maven Wrapper** | `./mvnw` (Linux/macOS) y `.\mvnw.cmd` (Windows) |
| Desarrollo ágil | **Spring Boot DevTools** | Recarga automática en entorno local |

### Persistencia y Base de Datos
| Componente | Tecnología | Detalle |
| --- | --- | --- |
| Motor relacional | **MySQL** | `8.4` (contenedor Docker `bison-tx-mysql`, BD `BsTx`, `utf8mb4_unicode_ci`, TZ `America/Argentina/Buenos_Aires`) |
| ORM y Repositorios | **Spring Data JPA + Hibernate** | `ddl-auto=validate`, `open-in-view=false`, `CriteriaBuilder` en repositorios custom |
| Migraciones de esquema | **Flyway** | `spring-boot-starter-flyway` + `flyway-mysql` (`V1` a `V5` en `db/migration/`) |
| Auditoría JPA | **Spring Data Auditing** | `EntidadAuditable` (`@CreatedDate`, `@LastModifiedDate`, `@CreatedBy`, `@LastModifiedBy`) |
| Control de concurrencia | **Bloqueo Optimista y Pesimista** | `@Version` en entidades mutables + `PESSIMISTIC_WRITE` sobre `Cancha` y `Turno` en operaciones críticas |

### Frontend (SSR + Interactividad Ligera)
| Componente | Tecnología | Uso en Bison-tx |
| --- | --- | --- |
| Motor de plantillas | **Thymeleaf** | `spring-boot-starter-thymeleaf`, `thymeleaf-layout-dialect` (`3.4.0`), `thymeleaf-extras-springsecurity6` |
| Estilos CSS | **Tailwind CSS (Play CDN)** | Configurado en `static/js/tailwind-config.js` + utilidades y paleta Dark Slate en `static/css/main.css` |
| Actualizaciones parciales | **HTMX `2.0.4`** | Exclusivamente peticiones `GET` (paginación, filtros, autocompletado, preview de disponibilidad y drawers) |
| Iconografía | **Lucide Icons `0.474.0`** | Iconos vectoriales limpios con soporte dinámico tras swaps HTMX |
| Animaciones | **GSAP `3.12.7`** | Transiciones suaves en componentes de interfaz (`static/js/ui.js`) |

---

## 2. Prerrequisitos del Entorno

Antes de levantar el proyecto, asegurarse de contar con:

1. **JDK 21** instalado y configurado en `JAVA_HOME` / `PATH` (`java -version`).
2. **Docker Desktop** (o Docker Engine + Docker Compose v2) en ejecución para levantar el contenedor de MySQL 8.4.
3. **Git** para clonar el repositorio y activar los hooks locales de seguridad.
4. *(Opcional)* **MySQL Workbench** o cualquier cliente SQL conectado al puerto `3306` para inspeccionar la base `BsTx`.
5. **Conexión a Internet en el navegador** durante la ejecución para cargar los assets desde CDN (Tailwind Play CDN, HTMX, Lucide y GSAP).

> **Nota:** No es necesario instalar Maven globalmente ni Node.js/npm; el proyecto incluye Maven Wrapper (`mvnw` / `mvnw.cmd`) y no utiliza bundler JavaScript.

---

## 3. Cómo Levantar el Proyecto Paso a Paso

### Paso 1: Clonar el repositorio y activar el hook de seguridad
```bash
git clone <URL_DEL_REPOSITORIO>
cd Bison-tx
git config core.hooksPath .githooks
```

El hook `.githooks/pre-commit` evita commitear accidentalmente `.env`, archivos sensibles (`.pem`, `.key`, volcados `.sql`) o contraseñas literales en el repositorio.

### Paso 2: Crear y completar el archivo `.env`
El proyecto aplica política **Fail-Fast**: no existen credenciales por defecto hardcodeadas en el código ni en `application.properties`. Spring Boot carga automáticamente `.env` mediante `spring.config.import=optional:file:.env[.properties]`, y Docker Compose lo consume directamente desde la raíz.

Copiar la plantilla versionada `.env.example`:

- **Windows (PowerShell):**
  ```powershell
  Copy-Item .env.example .env
  ```
- **Linux / macOS:**
  ```bash
  cp .env.example .env
  ```

Luego editar `.env` reemplazando todos los placeholders por valores reales. Para generar una clave segura para `JWT_SECRET` (mínimo 256 bits / 32 bytes codificados en Base64):

- **Windows (PowerShell):**
  ```powershell
  [Convert]::ToBase64String((1..48 | ForEach-Object { Get-Random -Maximum 256 }))
  ```
- **Linux / macOS (OpenSSL):**
  ```bash
  openssl rand -base64 48
  ```

#### Referencia de variables de entorno (`.env`)
| Variable | Obligatoria | Propósito / Valor por defecto |
| --- | --- | --- |
| `MYSQL_HOST` | No | Host del servidor MySQL (defecto `localhost`) |
| `MYSQL_PORT` | No | Puerto local expuesto para MySQL (defecto `3306`) |
| `MYSQL_DATABASE` | **Sí** | Nombre de la base de datos (ej. `BsTx`) |
| `MYSQL_USER` | **Sí** | Usuario de aplicación para MySQL |
| `MYSQL_PASSWORD` | **Sí** | Contraseña del usuario de aplicación |
| `MYSQL_ROOT_PASSWORD` | **Sí** | Contraseña del usuario `root` de MySQL en Docker |
| `JWT_SECRET` | **Sí** | Clave secreta en Base64 (≥ 32 bytes decodificados) para firmar JWT con HS256 |
| `JWT_EXPIRATION_MS` | No | Vigencia estándar de sesión en ms (defecto `28800000` = 8 horas) |
| `JWT_REMEMBER_ME_EXPIRATION_MS` | No | Vigencia con "Recuérdame" en ms (defecto `604800000` = 7 días) |
| `JWT_COOKIE_NAME` | No | Nombre de la cookie `HttpOnly` (defecto `BISON_TX_TOKEN`) |
| `JWT_COOKIE_SECURE` | No | `false` en HTTP local; establecer en `true` en producción con HTTPS |
| `SEED_ADMIN_EMAIL` | **Sí** | Correo inicial del usuario `SUPER_ADMIN` |
| `SEED_ADMIN_PASSWORD` | **Sí** | Contraseña inicial del usuario `SUPER_ADMIN` |
| `SEED_ADMIN_NOMBRE` | No | Nombre visible del `SUPER_ADMIN` (defecto `Administrador Principal`) |
| `SEED_ENCARGADO_EMAIL` | No | Si se define junto a su contraseña, crea automáticamente un `ENCARGADO` inicial |
| `SEED_ENCARGADO_PASSWORD` | No | Contraseña inicial del `ENCARGADO` opcional |
| `SEED_ENCARGADO_NOMBRE` | No | Nombre del `ENCARGADO` (defecto `Encargado General`) |
| `SEED_RECEPCIONISTA_EMAIL` | No | Si se define junto a su contraseña, crea automáticamente un `RECEPCIONISTA` inicial |
| `SEED_RECEPCIONISTA_PASSWORD` | No | Contraseña inicial del `RECEPCIONISTA` opcional |
| `SEED_RECEPCIONISTA_NOMBRE` | No | Nombre del `RECEPCIONISTA` (defecto `Recepcionista Principal`) |
| `APP_UPLOADS_DIR` | No | Carpeta local de almacenamiento de imágenes subidas (defecto `uploads`) |

### Paso 3: Levantar la base de datos MySQL 8.4 con Docker
```bash
docker compose up -d
```

Verificar que el contenedor `bison-tx-mysql` alcance estado `healthy`:
```bash
docker compose ps
```

El contenedor crea el volumen persistente `bison_tx_mysql_data`, configura `utf8mb4_unicode_ci` y fija la zona horaria en `-03:00` (`America/Argentina/Buenos_Aires`).

### Paso 4: Compilar y ejecutar la aplicación Spring Boot
- **Windows (PowerShell / CMD):**
  ```powershell
  .\mvnw.cmd spring-boot:run
  ```
- **Linux / macOS:**
  ```bash
  ./mvnw spring-boot:run
  ```

Para verificar únicamente la compilación sin ejecutar la app (los tests están deshabilitados por política de proyecto mediante `<skipTests>true</skipTests>`):
```powershell
.\mvnw.cmd clean compile
```

### Paso 5: Verificación inicial del arranque
Durante el inicio ocurren tres procesos automáticos:
1. **Flyway** aplica las migraciones `V1` a `V5` sobre `BsTx` y Hibernate valida el esquema (`ddl-auto=validate`).
2. **`SeedInicialConfig`** (ejecutado de forma idempotente vía `ApplicationRunner`) crea el `SUPER_ADMIN` (más `ENCARGADO` y `RECEPCIONISTA` si fueron definidos en `.env`) y el registro singleton inicial de `ConfiguracionComplejo` si todavía no existen.
3. **`BisonTxApplication`** (`CommandLineRunner`) asegura la creación de los directorios locales de carga de imágenes (`uploads/complejo`, `uploads/deportes`, `uploads/canchas`).

Una vez iniciado el servidor en el puerto por defecto `8080`, ingresar a:
- **URL de acceso:** `http://localhost:8080/login`
- Iniciar sesión con las credenciales configuradas en `SEED_ADMIN_EMAIL` y `SEED_ADMIN_PASSWORD`.

---

## 4. Estructura Técnica del Proyecto

El código fuente sigue una arquitectura modular por **Feature Folders** bajo `com.bisontx`, separando módulos transversales de infraestructura de los módulos funcionales de negocio.

```text
Bison-tx/
├── .env.example                     # Plantilla versionada de variables de entorno
├── .githooks/pre-commit             # Control anti-secretos previo al commit
├── docker-compose.yml               # Servicio MySQL 8.4 (contenedor bison-tx-mysql)
├── pom.xml                          # Dependencias Maven y configuración de build
├── uploads/                         # Almacenamiento local de imágenes (canchas, deportes, complejo)
├── docs/                            # Documentación técnica del sistema
├── README.md                        # Presentación funcional (no técnica) del proyecto
└── src/main/
    ├── java/com/bisontx/
    │   ├── BisonTxApplication.java  # Punto de entrada e inicialización de carpetas uploads/
    │   ├── config/                  # SecurityConfig, WebMvcConfig, JpaAuditingConfig, SeedInicialConfig, Interceptor
    │   ├── security/                # JwtAuthenticationFilter, JwtProvider, JwtCookieService, CsrfCookieFilter, LoginController
    │   ├── exception/               # ReglaNegocioException y GlobalExceptionHandler (SSR + HTMX)
    │   ├── common/                  # EntidadAuditable (@MappedSuperclass) y AlmacenamientoImagenService
    │   ├── inicio/                  # Tablero de inicio con indicadores rápidos del día
    │   ├── usuario/                 # Entidad Usuario, RolUsuario, PerfilController, PasswordController y tokens SHA-256
    │   ├── complejo/                # Singleton ConfiguracionComplejo y gestión de AliasPago (1:N)
    │   ├── deporte/                 # Catálogo de disciplinas + catálogo rápido de sugeridos
    │   ├── cancha/                  # Espacios físicos, CanchaDeporte (duración/tarifa), HorarioCancha y filtro CriteriaBuilder
    │   ├── cliente/                 # Padrón de clientes, normalización de teléfono/DNI y autocompletado HTMX
    │   ├── turno/                   # Agenda semanal (7 días), disponibilidad, iluminación, series recurrentes y ciclo de vida
    │   └── pago/                    # Libro inmutable de movimientos (INGRESO/EGRESO) y medios de pago
    └── resources/
        ├── application.properties   # Configuración Spring, JPA, Flyway, Multipart, JWT y Seed
        ├── db/migration/            # Migraciones SQL versionadas Flyway (V1__ a V5__)
        ├── static/
        │   ├── css/main.css         # Tokens de paleta Dark Slate, gradientes y utilidades
        │   ├── images/              # Imágenes por defecto (login-hero, cancha-default, deporte-default)
        │   └── js/
        │       ├── tailwind-config.js  # Extensión de colores y tokens Tailwind
        │       └── ui.js               # Manejo de drawers, confirmaciones en línea y re-init Lucide/HTMX
        └── templates/
            ├── layout/base.html     # Layout maestro (Navbar + Sidebar colapsable/off-canvas)
            ├── fragments/           # banner.html y error-htmx.html
            ├── auth/                # login, cambiar-password, restablecer-password
            ├── inicio/              # Tablero principal
            ├── complejo/            # Configuración del complejo y drawer de alias
            ├── deporte/             # Catálogo, sugeridos, listado HTMX y drawer
            ├── cancha/              # Grilla HTMX y formulario completo de cancha
            ├── turno/               # Agenda semanal y fragmentos HTMX (drawers nuevo/detalle, búsqueda cliente, preview)
            ├── usuario/             # Mi perfil
            └── error/               # error/operacion.html y error.html
```

### Estructura interna estándar de cada módulo de negocio
Cada paquete funcional (`complejo`, `usuario`, `cliente`, `deporte`, `cancha`, `turno`, `pago`) respeta la separación en 4 subpaquetes:

- `model/entity/`: Entidades JPA (`@Entity`), relaciones, restricciones físicas (`@UniqueConstraint`, `@Index`), `@Version` y enums de dominio.
- `model/dto/`: `record` de Java 21 (o formularios mutables solo cuando el binding dinámico de listas en Spring MVC lo requiere, como `CanchaForm`) para aislar completamente las entidades de la capa web.
- `repository/`: Interfaces `JpaRepository`. Solo se implementa `XxxRepositoryCustom` + `XxxRepositoryImpl` con `CriteriaBuilder` para filtros dinámicos combinados (`CanchaRepositoryImpl`).
- `service/`: Interfaz `XxxService` e implementación `@Service` + `@Transactional` (`XxxServiceImpl`) donde residen todas las invariantes de negocio.
- `controller/`: `@Controller` MVC que coordina vistas Thymeleaf, fragmentos HTMX (`GET`) y flujos PRG (`POST → Redirect`).

---

## 5. Modelo de Datos y Migraciones Flyway

Todas las modificaciones de esquema viven en `src/main/resources/db/migration/` y se validan estrictamente al iniciar contra las entidades JPA (`spring.jpa.hibernate.ddl-auto=validate`).

| Migración | Tablas / Cambios Principales |
| --- | --- |
| `V1__crear_tabla_usuarios.sql` | Crea `usuarios` con credenciales BCrypt, `rol`, `activo`, `token_version`, `@Version` y columnas de auditoría. |
| `V2__ampliar_usuarios_tokens_y_complejo.sql` | Agrega `apellido`, `telefono`, `debe_cambiar_password`, `ultimo_acceso` a `usuarios`; crea `tokens_recuperacion_password` (hashes SHA-256), `configuracion_complejo` (singleton) y `alias_pago`. |
| `V3__crear_tablas_deportes_y_canchas.sql` | Crea `deportes`, `canchas`, `cancha_deporte` (duración y tarifa fija por deporte en cancha) y `horarios_cancha` (horarios por día de la semana con soporte de cruce de medianoche). |
| `V4__crear_tablas_clientes_turnos_y_pagos.sql` | Crea `clientes` (`telefono_normalizado` único y `dni` único opcional), `turnos` (con `fecha_operativa`, bloques, tarifas, saldos y metadatos de serie semanal) y `pagos` (libro inmutable de `INGRESO`/`EGRESO`). |
| `V5__agregar_iluminacion_canchas_y_turnos.sql` | Agrega `costo_iluminacion` a `canchas`, y `con_iluminacion` + `monto_iluminacion` a `turnos`. |

### Diagrama Entidad-Relación (Estado Actual)
```mermaid
erDiagram
    CONFIGURACION_COMPLEJO ||--o{ ALIAS_PAGO : "posee"
    USUARIOS ||--o{ TOKENS_RECUPERACION_PASSWORD : "recibe"
    USUARIOS ||--o{ PAGOS : "registra"
    CANCHAS ||--o{ CANCHA_DEPORTE : "habilita"
    DEPORTES ||--o{ CANCHA_DEPORTE : "configura"
    CANCHAS ||--o{ HORARIOS_CANCHA : "define"
    CANCHAS ||--o{ TURNOS : "aloja"
    DEPORTES ||--o{ TURNOS : "practica"
    CLIENTES ||--o{ TURNOS : "reserva"
    TURNOS ||--o{ PAGOS : "genera"
    ALIAS_PAGO |o--o{ PAGOS : "recibe_transferencia"
```

---

## 6. Decisiones Transversales de Ingeniería

1. **Auditoría automática (`EntidadAuditable` + `JpaAuditingConfig`):** Todas las entidades registran `fecha_creacion`, `fecha_actualizacion`, `creado_por` y `actualizado_por` leyendo el email del usuario autenticado desde `SecurityContextHolder` (con respaldo `"SISTEMA"` durante el seed inicial).
2. **Almacenamiento seguro de imágenes (`AlmacenamientoImagenService`):**
   - Límite máximo de **5 MB** (`spring.servlet.multipart.max-file-size=5MB`).
   - Validación en tres niveles: extensión permitida, MIME tolerado e inspección de **magic bytes** reales del archivo (acepta únicamente **JPG, PNG y WEBP**; rechaza AVIF/HEIF, GIF, BMP, SVG y archivos renombrados).
   - Nombres aleatorios UUID, prevención de *path traversal* y limpieza automática de imágenes huérfanas ante reemplazo o rollback.
   - Publicación controlada bajo `/uploads/**` mediante `WebMvcConfig` y soporte de `MultipartFilter` ordenado antes de la cadena de seguridad (`SecurityFilterProperties.DEFAULT_FILTER_ORDER - 1`) para validar CSRF en formularios `multipart/form-data`.
3. **Integridad ante concurrencia:**
   - Las reservas, reprogramaciones, extensiones de serie, cobros, cancelaciones y ediciones de canchas adquieren bloqueo pesimista (`PESSIMISTIC_WRITE` / `FOR UPDATE`) sobre `Cancha` (y `Turno` cuando corresponde) dentro de la transacción para eliminar condiciones de carrera y dobles reservas.
   - El `@Version` optimista protege contra ediciones simultáneas y se captura en `GlobalExceptionHandler` devolviendo HTTP `409 Conflict` (o alerta HTMX amigable).
4. **Paginación acotada:** Tamaño por defecto de `10` registros y tope duro de `50` por página tanto en configuración global como en servicios y repositorios.

---

## 7. Solución de Problemas Frecuentes

| Síntoma | Causa probable | Solución |
| --- | --- | --- |
| La app falla al arrancar con `Could not resolve placeholder` | Falta `.env` en la raíz o alguna variable obligatoria quedó vacía | Copiar `.env.example` a `.env` y verificar todas las variables obligatorias de la tabla de la sección 3. |
| Error `JWT_SECRET debe tener al menos 256 bits` | La clave en `JWT_SECRET` es muy corta o no es Base64 válido | Generar una nueva clave Base64 de 48 bytes con PowerShell u OpenSSL. |
| Error de conexión JDBC contra `localhost:3306` | Contenedor Docker detenido o aún inicializando | Ejecutar `docker compose up -d` y esperar a que `docker compose ps` muestre `healthy`. |
| Flyway falla por checksum modificado | Se editó una migración `V*` ya aplicada en MySQL | Nunca modificar migraciones existentes; revertir el cambio y crear una nueva migración `V<N+1>__...sql`. En local, si es necesario recrear desde cero: `docker compose down -v && docker compose up -d`. |
| Imágenes subidas no se ven o da error al subir | Formato no soportado (ej. AVIF/SVG) o peso mayor a 5 MB | Utilizar imágenes JPG, PNG o WEBP de hasta 5 MB. |
