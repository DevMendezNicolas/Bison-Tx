# AGENTS.md — Guía de Arquitectura y Reglas de Desarrollo para Bison-tx

Este documento establece las convenciones técnicas, arquitectónicas, de seguridad, negocio y diseño visual obligatorias para cualquier agente o desarrollador que trabaje sobre **Bison-tx**.

---

## 1. Identidad, Stack y Política de Proyecto

- **Nombre del sistema:** Bison-tx (Gestión administrativa integral para un complejo deportivo único).
- **Lenguaje y Framework:** Java 21 + Spring Boot 4.2.0 con Apache Maven (`./mvnw` / `./mvnw.cmd`).
- **Arquitectura:** Monolito web en capas organizado por **Feature Folders**, con renderizado del lado del servidor (**Spring MVC + Thymeleaf**).
- **Persistencia:** Spring Data JPA + Hibernate sobre **MySQL 8.4** (contenedor Docker, base de datos `BsTx`).
- **Paquete raíz obligatorio:** `com.bisontx` (toda clase Java debe residir bajo `src/main/java/com/bisontx`).

### Dependencias Aprobadas en `pom.xml`
- Base existente: `spring-boot-starter-webmvc`, `spring-boot-starter-thymeleaf`, `spring-boot-starter-data-jpa`, `com.mysql:mysql-connector-j`, `spring-boot-starter-validation`, `spring-boot-devtools`.
- Extensiones aprobadas:
  - `org.springframework.boot:spring-boot-starter-security`
  - `org.thymeleaf.extras:thymeleaf-extras-springsecurity6`
  - `nz.net.ultraq.thymeleaf:thymeleaf-layout-dialect` (`3.4.0`)
  - `io.jsonwebtoken:jjwt-api`, `io.jsonwebtoken:jjwt-impl`, `io.jsonwebtoken:jjwt-jackson` (`0.12.6`)
  - `org.springframework.boot:spring-boot-starter-flyway`, `org.flywaydb:flyway-mysql` (gestionadas por el BOM de Spring Boot `4.2.0`)

### Prohibiciones Técnicas de Proyecto
- **No incorporar nuevas dependencias al `pom.xml`** sin auditoría técnica y aprobación explícita previa del propietario.
- **No escribir ni mantener tests automatizados** en `src/test` para priorizar velocidad de desarrollo. Mantener `<skipTests>true</skipTests>` en `maven-surefire-plugin`.
- **No usar Lombok** ni generación de código oculta; utilizar `record` de Java 21 para DTOs inmutables e inyección de dependencias por constructor en beans de Spring.

---

## 2. Estructura de Carpetas y Convenciones de Capas

El código fuente se organiza en paquetes transversales base y paquetes por funcionalidad (*feature folders*) dentro de `com.bisontx`:

```text
src/main/java/com/bisontx/
├── BisonTxApplication.java
├── config/                  # Configuración Security, WebMvc, JPA Auditing, Seed inicial SuperAdmin/Complejo
├── security/                # Filtro JWT en Cookie HttpOnly, JwtProvider, CustomUserDetails, Claims
├── exception/               # Excepciones de dominio y @ControllerAdvice global (SSR + HX-Redirect)
├── common/                  # EntidadAuditable (@MappedSuperclass), constantes, paginación y validadores
├── complejo/                # Configuración singleton del complejo deportivo, políticas y alias de cobro
├── usuario/                 # Gestión de Super Admin, empleados, roles y credenciales
├── cliente/                 # Padrón de clientes habituales, búsqueda rápida e historial de turnos
├── deporte/                 # Catálogo de deportes/disciplinas del complejo
├── cancha/                  # Espacios físicos, horarios por día, tarifas por deporte y bloqueos
├── turno/                   # Reservas individuales/recurrentes, solapamientos y estados operativos
├── pago/                    # Libro inmutable de movimientos (INGRESO/EGRESO), saldos y SesionCaja
└── cupon/                   # Cupones de descuento, vigencia, límites atómicos de uso y aplicación
```

### Estructura Interna Obligatoria de Cada Feature
Dentro de cada módulo funcional (`complejo`, `usuario`, `cliente`, `deporte`, `cancha`, `turno`, `pago`, `cupon`):

```text
<feature>/
├── model/
│   ├── entity/              # Entidades JPA (@Entity) y Enums propios de la feature
│   └── dto/                 # Java records para Request/Form, Response/View y filtros
├── repository/
│   ├── XxxRepository.java   # Interfaz que extiende JpaRepository (regla general)
│   └── ...                  # XxxRepositoryCustom + XxxRepositoryImpl SOLO para filtros dinámicos complejos
├── service/
│   ├── XxxService.java      # Interfaz con el contrato de casos de uso
│   └── XxxServiceImpl.java  # Implementación transaccional (@Service, @Transactional)
└── controller/
    └── XxxController.java   # @Controller MVC (retorna vistas Thymeleaf o fragmentos HTMX)
```

### Reglas Estrictas de Código
1. **Capa `Repository` limpia:** Utilizar interfaces que extiendan `JpaRepository`. Crear `XxxRepositoryCustom` + `XxxRepositoryImpl` (usando `CriteriaBuilder`) **únicamente** en consultas con múltiples filtros dinámicos opcionales (por ejemplo, búsqueda paginada de turnos por fecha operativa, cancha, deporte, cliente y estado de pago).
2. **Aislamiento de Entidades:** Nunca exponer `@Entity` directamente a las vistas Thymeleaf ni recibir entidades en `@Controller`. Mapear siempre mediante `record` DTOs.
3. **Paginación obligatoria:** Toda consulta de listado en `Repository` y `Service` debe aceptar `Pageable` y devolver `Page<Dto>`. En controladores, aplicar `@PageableDefault(size = 10)` y limitar el tamaño máximo de página a `50` para evitar consultas masivas.
4. **Auditoría y Concurrencia (`EntidadAuditable`):**
   - Definir en `common/` la superclase `@MappedSuperclass` `EntidadAuditable` con `@EntityListeners(AuditingEntityListener.class)` (`@CreatedDate`, `@LastModifiedDate`, `@CreatedBy`, `@LastModifiedBy`).
   - Configurar `AuditorAware<String>` en `config/` obteniendo el usuario autenticado desde el `SecurityContextHolder` (con respaldo `"SISTEMA"` para el seed inicial).
   - Aplicar `@Version` (bloqueo optimista) en entidades mutables críticas (`Turno`, `Cupon`, `SesionCaja`) para detectar ediciones concurrentes entre operadores.
5. **Nulabilidad:** El proyecto tiene análisis estático de nulos habilitado en JDT usando **JSpecify** (`org.jspecify.annotations.Nullable` / `NonNull` / `NullMarked`, estándar nativo de Spring Boot 4 / Spring Framework 7). Anotar parámetros y retornos opcionales con `@Nullable` y evitar referencias nulas no controladas.
6. **Idioma:** Nombres de clases, métodos, variables, tablas/columnas SQL, validaciones y textos de interfaz en **español claro y consistente**.

---

## 3. Base de Datos y Entorno Docker (`BsTx`)

- **Motor:** MySQL 8.4 ejecutándose en contenedor Docker (`docker-compose.yml` en la raíz del proyecto).
- **Base de datos:** `BsTx` (cotejamiento `utf8mb4_unicode_ci`, zona horaria `America/Argentina/Buenos_Aires`).
- **Administración:** Puerto `3306` expuesto localmente para conexión directa desde **MySQL Workbench**.
- **Migraciones versionadas (Flyway) y validación estricta:** Toda evolución del esquema se gestiona exclusivamente mediante migraciones SQL incrementales en `src/main/resources/db/migration/` con formato `V<N>__<descripcion>.sql` (ej. `V1__crear_tabla_usuarios.sql`), manteniendo `spring.jpa.hibernate.ddl-auto=validate` y `spring.flyway.baseline-on-migrate=true`. **Nunca editar ni reescribir una migración `V*` ya aplicada**: para modificar tablas o columnas existentes, crear siempre una nueva migración incremental.
- **Integridad física:** Declarar explícitamente en las entidades `@UniqueConstraint` (`uk_*`) e `@Index` (`idx_*`) en correspondencia exacta con los scripts de Flyway, además de validar duplicados previamente en la capa de servicio.
- **Borrado lógico:** No eliminar físicamente registros con historial operativo o financiero (`Usuario`, `Cliente`, `Cancha`, `Deporte`, `Turno`, `Pago`, `Cupon`, `SesionCaja`); utilizar bandera `activo` o estados de cancelación.

---

## 4. Seguridad, Tokens JWT + Claims, CSRF y HTMX

1. **Autenticación basada en JWT + Claims vía Cookie `HttpOnly`:**
   - Al iniciar sesión, generar un JWT firmado (`HS256`) y enviarlo en una cookie `HttpOnly`, `SameSite=Strict` (`Secure` configurable mediante `app.jwt.cookie-secure`). Nunca almacenar tokens en `localStorage` ni `sessionStorage`.
   - Si el operador marca **"Recuérdame"** en el login, extender la vigencia del JWT y de la cookie `HttpOnly` (por defecto `8 h` estándar vs `7 días` con "Recuérdame").
   - Claims obligatorios en el payload del JWT: `sub` (email/username), `userId`, `rol`, `nombre`, `tokenVersion`.
   - Un filtro `OncePerRequestFilter` extrae y valida el token de la cookie en cada petición SSR, comprobando que el usuario siga `activo` y que el `tokenVersion` coincida con el valor persistido en `Usuario` (incrementar `tokenVersion` al desactivar un empleado, cambiar su rol o cerrar sesión invalida el token al instante).
2. **Protección CSRF y Contrato con HTMX:**
   - Mantener CSRF activo en Spring Security.
   - **HTMX se utiliza exclusivamente para peticiones `GET` de solo lectura** (paginación, filtros dinámicos, autocompletado de clientes, cálculo en vivo de tarifas/cupones y carga de contenido en *drawers*).
   - **Todas las mutaciones (`POST`, `PUT`, `DELETE`) se envían mediante formularios Thymeleaf tradicionales (`th:action`)** con token CSRF automático y patrón **Post-Redirect-Get (PRG)** usando `RedirectAttributes` para mostrar el banner de resultado.
   - Si una petición `GET` con header `HX-Request: true` recibe un `401` (sesión expirada/inválida), responder con el header `HX-Redirect: /login` para evitar inyectar la pantalla de login dentro de un fragmento.
3. **Contraseñas, Tokens de Recuperación y Seed Inicial:**
   - Almacenar exclusivamente hashes generados con `BCryptPasswordEncoder`.
   - `Usuario` mantiene un único rol jerárquico (`RolUsuario` en `usuarios`, sin tabla pivot N:M), incorporando `nombre`, `apellido`, `email`, `documento`, `telefono`, `debeCambiarPassword`, `tokenVersion` y `ultimoAcceso`. Si `debeCambiarPassword == true`, `CambioPasswordObligatorioInterceptor` redirige toda navegación protegida hacia `/cambiar-password`.
   - Los enlaces de activación o recuperación (`tokens_recuperacion_password` / `TokenRecuperacionPassword`, tipos `ACTIVACION` y `RESET_PASSWORD`) guardan **únicamente el hash SHA-256** del token, con expiración de 30 minutos y un solo uso (`/restablecer-password`).
   - Mantener un único seeder de núcleo en Java (`SeedInicialConfig` en `config/` como `@Component` que implementa `ApplicationRunner` con `@Transactional` en `run(...)`), estrictamente idempotente, para crear únicamente el `SUPER_ADMIN` inicial (leyendo credenciales desde `.env`) y el registro singleton `ConfiguracionComplejo` si aún no existen. No cargar datos ficticios/demo de forma automática ni guardar contraseñas en migraciones SQL.
4. **Control de Acceso por Roles (`@EnableMethodSecurity` + `@PreAuthorize`):**
   - `SUPER_ADMIN`: Acceso irrestricto. Único rol autorizado para editar datos sensibles y políticas del complejo, administrar `AliasPago`, gestionar empleados y roles, crear/editar canchas, bloqueos, horarios y `CanchaDeporte`, y crear/desactivar cupones.
   - `ENCARGADO`: Operación diaria completa de turnos (individuales y recurrentes), gestión de clientes, cobro de señas/saldos, aplicación de cupones vigentes, cancelaciones con reembolso/contra-asiento, apertura/cierre de `SesionCaja` y consulta de caja diaria. Sin acceso a configuración sensible del complejo, alias bancarios ni gestión de usuarios.
   - `RECEPCIONISTA`: Consulta de disponibilidad, alta rápida de clientes, reserva/reprogramación de turnos, aplicación de cupones vigentes al reservar y cobro de señas/saldos pendientes. Sin permiso para anular/reembolsar pagos confirmados, cerrar caja general ni administrar cupones o usuarios.

---

## 5. Reglas de Negocio Invariantes

1. **Configuración única del complejo (`ConfiguracionComplejo`) y múltiples alias (`AliasPago`):**
   - Existe un único registro maestro singleton en `configuracion_complejo` (sin FK `complejo_id` en `usuarios`, `canchas` ni `turnos` por tratarse de un complejo único) con datos institucionales/fiscales (`nombre`, `razonSocial`, `cuit`, `direccion`, `telefono`, `emailContacto`, `logoRuta`) y políticas operativas (`porcentajeSenaSugerido`, `toleranciaNoShowMinutos`, `horasAnticipacionCancelacion`, `politicasCancelacion`), editable solo por `SUPER_ADMIN` y vinculado en `1:N` con `alias_pago` (`AliasPago` activos para recibir transferencias).
2. **Padrón de Clientes (`Cliente`):**
   - Toda reserva se vincula a un `Cliente` (`nombre`, `telefono` obligatorio, `email` opcional, `dni` opcional único cuando se informa, observaciones y bandera `activo`).
   - El *drawer* de reserva debe permitir buscar/autocompletar clientes existentes (vía HTMX `GET`) o crear uno nuevo de forma rápida sin abandonar el flujo de reserva.
3. **Canchas interdisciplinarias (`Cancha` + `CanchaDeporte` + `BloqueoCancha`):**
   - Una `Cancha` representa un espacio físico específico (cancha, salón deportivo, pileta, etc.) y puede habilitar múltiples `Deporte`s mediante `CanchaDeporte`, definiendo por cada combinación su **duración fija de turno en minutos** (`duracionTurnoMinutos`), el **precio fijo por turno** (`precioTurno`) y su estado `activo`.
   - `BloqueoCancha` permite inhabilitar temporalmente una cancha (mantenimiento, lluvia, evento interno) en un rango `LocalDateTime inicio` / `LocalDateTime fin` con motivo; impide crear o reprogramar turnos que se solapen con un bloqueo activo.
4. **Horarios individuales por cancha y cruce de medianoche (`HorarioCancha`):**
   - **No existe un horario global del complejo:** cada `Cancha` define su propia grilla horaria por día de la semana (`DayOfWeek`), pudiendo tener días cerrados (`cerrado = true`) mientras otras canchas operan con normalidad.
   - La lógica de validación soporta **cierres posteriores a la medianoche** (por ejemplo, apertura `09:00` y cierre `01:30` del día siguiente).
   - Cada `Turno` persiste `LocalDateTime inicio`, `LocalDateTime fin` y `LocalDate fechaOperativa` (fecha de la jornada a la que pertenece el turno, p. ej. un turno de `00:15` a `01:15` dentro de la jornada nocturna del viernes conserva la `fechaOperativa` del viernes).
   - Al validar un intervalo `[inicio, fin)`, el servicio debe verificar tanto la franja operativa del día de `inicio` como el remanente post-medianoche de la jornada del día anterior.
5. **Cálculo de tarifa base (`precioLista`):**
   - El `precioLista` base corresponde al `precioTurno` fijo vigente definido en `CanchaDeporte` para el bloque `duracionTurnoMinutos` configurado (o su múltiplo exacto cuando se reservan bloques consecutivos, redondeado con `RoundingMode.HALF_UP` a 2 decimales).
6. **Prevención estricta de duplicados:**
   - Prohibido registrar dos canchas con el mismo nombre, dos deportes con el mismo nombre, dos usuarios con el mismo email o documento, dos clientes con el mismo DNI (cuando no es nulo) o teléfono principal duplicado si así se define único, dos alias idénticos o dos cupones con el mismo código (normalizado en mayúsculas).
7. **Prevención estricta de turnos solapados y Turnos Recurrentes:**
   - El solapamiento se valida sobre el **espacio físico (`cancha_id`)** independientemente del deporte reservado (`inicioA < finB && finA > inicioB`), frente a otros turnos no cancelados/no liberados (`EstadoTurno` distinto de `CANCELADO`) y frente a `BloqueoCancha` activos.
   - Toda creación, reprogramación o generación de serie recurrente debe adquirir bloqueo pesimista (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) sobre la entidad `Cancha` dentro de la transacción para impedir reservas simultáneas sobre la misma franja.
   - **Turnos recurrentes ("turno fijo"):** Se soportan reservas semanales por `N` semanas compartiendo un `serieId` (UUID/código de serie). Antes de persistir, se valida la disponibilidad completa de todas las fechas de la serie (rechazando o informando conflictos de forma atómica).
8. **Ciclo de vida del Turno (`EstadoTurno`), Cancelaciones y No-Show:**
   - Estados de `Turno`: `RESERVADO`, `CONFIRMADO`, `EN_CURSO`, `COMPLETADO`, `CANCELADO`, `NO_SHOW`.
   - Solo `CANCELADO` libera el espacio físico en la grilla horaria (`NO_SHOW` conserva el registro histórico de la franja ocupada).
   - Al cancelar un turno con pagos previos (`SENADO` o `PAGADO`), el operador autorizado (`ENCARGADO` o `SUPER_ADMIN`) debe elegir explícitamente entre:
     1. **Retener monto / cancelar sin reembolso:** El turno pasa a `CANCELADO` y los ingresos previos permanecen en caja.
     2. **Cancelar con reembolso:** El turno pasa a `CANCELADO`, su `EstadoPago` pasa a `REEMBOLSADO` y se inserta un contra-movimiento inmutable de tipo `EGRESO` en `Pago` por el monto devuelto.
   - Si un turno cancelado tenía un `Cupon` aplicado, su contador `usosActuales` debe decrementarse de forma segura.
9. **Gestión de señas, pagos inmutables y Arqueo de Caja (`Turno` + `Pago` + `SesionCaja`):**
   - Cada `Turno` registra `precioLista`, `descuentoAplicado`, `precioFinal`, `montoPagado` y `saldoPendiente`.
   - Estados de pago (`EstadoPago`): `PENDIENTE` (`montoPagado == 0`), `SENADO` (`0 < montoPagado < precioFinal`), `PAGADO` (`montoPagado == precioFinal`) y `REEMBOLSADO`.
   - `Pago` es un libro mayor **inmutable** (nunca se edita ni borra un registro): cada movimiento registra `tipoMovimiento` (`INGRESO` o `EGRESO`), `monto`, `medioPago` (`EFECTIVO`, `TRANSFERENCIA`, `TARJETA`, `QR`), `AliasPago` destino (obligatorio cuando corresponde a transferencia), `usuario` operador, `sesionCaja` y `motivo`/`observacion`.
   - **`SesionCaja` (Arqueo diario):** Permite abrir una caja con `montoInicial`, consultar en vivo los totales acumulados por medio de pago y `AliasPago`, y realizar el cierre declarando el `efectivoContado` físico para calcular automáticamente el `efectivoEsperado` y la `diferencia`.
10. **Cupones de descuento (`Cupon`):**
    - Soportan tipo `PORCENTAJE` o `MONTO_FIJO`, rango de vigencia (`fechaDesde` / `fechaHasta`), estado `activo`, restricción opcional a un `Deporte` específico (`null` = válido para todo el complejo) y límite opcional de usos (`usosMaximos`).
    - Se permite como máximo **1 cupón por turno**, aplicable al crear la reserva o posteriormente mientras el turno no esté `COMPLETADO`, `CANCELADO` ni totalmente `PAGADO` (recalculando `descuentoAplicado`, `precioFinal` y `saldoPendiente`, asegurando que el descuento nunca supere a `precioLista` ni deje `precioFinal < montoPagado`).
    - El consumo de cupos con `usosMaximos` debe realizarse mediante actualización condicional atómica en base de datos (`UPDATE Cupon c SET c.usosActuales = c.usosActuales + 1 WHERE c.id = :id AND (c.usosMaximos IS NULL OR c.usosActuales < c.usosMaximos)`).

---

## 6. Diseño Frontend, Navegación, Paleta y Prohibiciones

### Stack Visual y Assets
- **Plantillas:** Thymeleaf + `thymeleaf-layout-dialect` (`templates/layout/base.html` y fragmentos en `templates/fragments/`).
- **Estilos e interacción:**
  - **Tailwind CSS** vía Play CDN configurado mediante `static/js/tailwind-config.js` con los tokens exactos de la paleta Bison-tx, complementado con `static/css/main.css` para variables, gradientes y utilidades de estado, y `static/js/ui.js` para drawers, confirmaciones en línea y controles compartidos (sin paso de compilación Node.js).
  - **HTMX** (vía CDN unpkg/jsdelivr) exclusivamente para actualizaciones parciales `GET`.
  - **Motion o GSAP** y **Lucide Icons** (vía CDN unpkg/jsdelivr).

### Estructura de Navegación y Disposición
1. **Navbar superior:** Barra fija con acciones críticas globales (botón de menú para abrir Sidebar en mobile/tablet, botón para colapsar/expandir Sidebar en desktop, acceso a Inicio/Tablero, indicador de usuario y rol activo, botón de Cerrar Sesión).
2. **Sidebar lateral:** Navegación principal entre módulos del sistema (Inicio, Turnos, Canchas, Deportes, Config. del Complejo, Mi Perfil y módulos próximos según permisos del rol). Fijo y colapsable en desktop (`lg+`, `256px` expandido / `76px` compacto) y *off-canvas* deslizable en mobile/tablet.
3. **Menús / paneles laterales deslizables (*slide-over drawers*):** Permitidos para acciones operativas rápidas sin abandonar el contexto actual (por ejemplo, crear o editar un turno desde la vista de agenda, buscar/crear cliente o registrar un cobro parcial).

### Diseño Responsive Obligatorio (Mobile, Tablet y Desktop)
Toda vista, fragmento HTMX y componente nuevo debe diseñarse con enfoque **Mobile-First** usando los breakpoints estándar de Tailwind (`sm: 640px`, `md: 768px`, `lg: 1024px`, `xl: 1280px`), garantizando usabilidad real en las tres plataformas sin scroll horizontal accidental (`overflow-x-hidden` en el contenedor raíz):
1. **Mobile (`< 768px`, base / `sm`):**
   - Sidebar oculto por defecto y accesible como menú lateral deslizable (*off-canvas*) desde el Navbar superior.
   - *Slide-over drawers* ocupando el `100%` de ancho (`w-full`).
   - Grids en `1` columna y formularios apilados verticalmente.
   - **Tablas operativas transformadas en tarjetas apiladas** con borde lateral izquierdo de `4px` según estado (reservando `overflow-x-auto` únicamente para grillas horarias/calendarios).
   - Áreas táctiles mínimas de `44px × 44px` (`min-h-[44px]`) en botones, inputs y enlaces interactivos.
2. **Tablet (`768px – 1023px`, `md`):**
   - Sidebar en modo *off-canvas* desde el Navbar superior; grids de `2` columnas y *drawers* con ancho máximo controlado (`max-w-lg` / `max-w-xl`).
   - Listados en tarjetas de `2` columnas o tablas compactas con `overflow-x-auto` según densidad de datos.
3. **Desktop (`>= 1024px`, `lg+`):**
   - Sidebar fijo lateral (`w-64` expandido / `76px` colapsado), Navbar superior fijo, área de trabajo fluida al 100% del ancho útil (`w-full`, sin márgenes restrictivos) y *drawers* laterales amplios (`512px` en catálogos/alias y hasta `672px` en gestión de turnos).
   - Grids de `3` a `4` columnas y pantallas divididas (*split-screen*, como `/login`, ocultando el panel visual secundario en mobile/tablet).
   - Escala tipográfica legible sobre tema oscuro: mínimo `13px` en metadatos/errores, `14px` (`text-sm`) en cuerpo, etiquetas y celdas operativas, y `15px` en inputs/selects.

### Paleta de Colores Obligatoria (Uso Estricto — Dark Slate Uniforme)
No utilizar colores fuera de esta paleta y sus gradientes definidos, manteniendo bajo contraste tonal entre el fondo general (`#2C394B`) y las superficies principales (`#334756`):
- **`#082032` (Abismo):** Inicio del gradiente de Navbar superior, Sidebar lateral y *overlays* visuales, y *backdrop* de *drawers* / menú *off-canvas*.
- **`#2C394B` (Pizarra):** Fondo general de pantallas (`body` / `<main>`), fin del gradiente de Navbar/Sidebar, fondo de *inputs* (`.input-uniforme`) y sub-paneles internos integrados.
- **`#334756` (Acero):** Superficie uniforme de tarjetas (`.superficie-card`), barras de filtro, paginación, banners y paneles laterales deslizables (*drawers*), con borde sutil (`rgba(210, 210, 210, 0.14)`).
- **`#D2D2D2` (Niebla):** Texto principal de lectura, etiquetas, divisores sutiles (`#D2D2D2` con baja opacidad) e iconos secundarios.
- **`#FF4C29` (Coral):** Botones de acción primaria (CTA con gradiente `#FF4C29 → #E03E1E` y texto `#FFFFFF`), indicador de ítem activo en navegación, foco destacado, errores, estado inactivo/cerrado y alertas críticas.
- **`#FFFFFF` (Blanco):** Títulos principales (`h1`–`h3`), valores numéricos de alto énfasis y contraste legible sobre acentos/superficies oscuras.
- **Tonos semánticos discretos (exclusivos para bordes laterales de `4px` y puntos indicadores de estado):**
  - **`#34D399` (Esmeralda discreto):** Estado positivo (`• Activo`, `• Abierto`, `• Pagado`, `• Principal`, confirmación positiva).
  - **`#FBBF24` (Ámbar discreto):** Estado de aviso (`• Señado`, `• No asignado`, paneles informativos y advertencias).
- **Gradientes obligatorios:** Navbar superior y Sidebar lateral utilizan gradiente `#082032 → #2C394B` (`.bg-chrome-gradiente` / `.bg-sidebar-gradiente`); los *overlays* visuales sobre imágenes utilizan gradientes desde `#082032` / `#2C394B` hacia `#FF4C29` con baja opacidad.

### Prohibiciones Absolutas de Interfaz (Cero Tolerancia)
1. **PROHIBIDOS los Modales centrados y Popups:** No usar `<dialog>` centrados, modales clásicos de Bootstrap/Tailwind, SweetAlert ni `window.alert()` / `window.confirm()`. Resolver acciones mediante vistas dedicadas, paneles laterales deslizables (*drawers*) o contenedores expandibles en línea.
2. **PROHIBIDOS los Toasts:** No usar notificaciones flotantes temporizadas. Todo mensaje de éxito, advertencia o error debe renderizarse en un banner estático integrado en la parte superior del área principal de trabajo mediante `RedirectAttributes`.
3. **PROHIBIDOS los Badges:** No usar etiquetas o píldoras redondeadas (`badge`, `pill`, `chip`) para mostrar estados. Indicar estados mediante tipografía limpia con punto indicador (`• Señado`, `• Pagado`, `• Disponible`) y un borde lateral izquierdo de `4px` en la tarjeta o fila de tabla (`#34D399`, `#FBBF24` o `#FF4C29`).
4. **Minimalismo guiado por imágenes:** Evitar bloques extensos de texto. Emplear tarjetas visuales con imágenes representativas en `static/images/` (por disciplina y por cancha) para orientar la navegación de manera limpia e intuitiva.

---

## 7. Seguridad en GitHub, Secretos y Flujo de Versionado

Este repositorio es **público en GitHub**. Todo desarrollador o agente debe garantizar cero exposición de credenciales, datos sensibles o archivos locales de entorno.

### Gestión de Secretos y Variables de Entorno (`.env`)
1. **Única fuente local de secretos (`.env`):**
   - Utilizar un único archivo `.env` en la raíz del proyecto (ignorado por Git en `.gitignore`) tanto para `docker-compose.yml` como para Spring Boot.
   - `application.properties` importa este archivo de manera nativa sin dependencias adicionales mediante `spring.config.import=optional:file:.env[.properties]`.
2. **Principio *Fail-Fast* (Cero claves por defecto en el repositorio):**
   - **Prohibido** escribir contraseñas reales, hashes, tokens o secretos de respaldo (`${VAR:secreto_default}`) dentro de `application.properties`, `docker-compose.yml` o clases Java.
   - Si falta `.env` o alguna variable obligatoria (`MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD`, `JWT_SECRET`, `SEED_ADMIN_EMAIL`, `SEED_ADMIN_PASSWORD`), el sistema debe fallar al arrancar en lugar de iniciar con credenciales públicas conocidas.
   - `JWT_SECRET` debe tener al menos **256 bits (32 bytes)** de entropía (codificado en Base64) y `JWT_COOKIE_SECURE` debe ser `true` en producción sobre HTTPS.
3. **Plantilla versionada (`.env.example`):**
   - Toda nueva variable de entorno incorporada al proyecto debe documentarse en `.env.example` usando exclusivamente *placeholders* descriptivos (nunca valores reales).
4. **Higiene de `.gitignore`:**
   - Mantener bloqueados `.env`, `.env.*` (excepto `!.env.example`), `application-local.properties`, `application-*.local.properties`, llaves/certificados (`*.pem`, `*.key`, `*.p12`, `*.pfx`, `*.jks`, `*.keystore`), volcados SQL (`*.sql`, manteniendo la excepción exclusiva `!src/main/resources/db/migration/**/*.sql` para migraciones Flyway revisadas), `*.dump`, `*.bak`, logs (`*.log`, `logs/`) y archivos locales de IDE/SO.

### Modelo de Ramas y Convenciones de Commits
1. **Ramas principales:**
   - **`main` (Producción):** Rama protegida correspondiente al código listo para producción. Prohibido realizar commits directos o `git push --force`. Solo recibe *merges* revisados (PR) desde `dev` o `hotfix/*` urgentes.
   - **`dev` (Integración estable):** Rama base estable de desarrollo. Todas las tareas nuevas deben partir desde `dev`.
2. **Ramas de trabajo:**
   - `feat/<modulo-o-funcionalidad>` (desde `dev`): nuevas funcionalidades.
   - `fix/<descripcion-corta>` (desde `dev`): corrección de errores.
   - `chore/<descripcion-corta>` (desde `dev`): tareas de configuración, refactor, seguridad o documentación.
   - `hotfix/<descripcion-corta>` (desde `main`): correcciones críticas de producción (fusionar luego en `main` y en `dev`).
3. **Commits:**
   - Utilizar **Conventional Commits** con descripciones claras en español: `feat(turno): ...`, `fix(pago): ...`, `chore(seguridad): ...`, `docs(agents): ...`.

### Controles Previos al Commit y Protocolo ante Incidentes
1. **Hook local obligatorio (`.githooks/pre-commit`):**
   - Al clonar el repositorio, activar los hooks versionados con `git config core.hooksPath .githooks`.
   - El hook `pre-commit` bloquea automáticamente archivos prohibidos (`.env`, llaves, volcados `.sql`) y líneas agregadas con posibles secretos literales o tokens.
2. **Auditoría manual antes de commitear:**
   - Prohibido usar `git add -A` o `git add .` sin inspeccionar previamente `git status` y `git diff --cached` para confirmar que no hay datos sensibles ni archivos ajenos a la tarea.
   - Usar la plantilla de Pull Request en `.github/pull_request_template.md` para validar seguridad, arquitectura y compilación (`./mvnw clean compile`).
3. **Protocolo ante exposición accidental de un secreto:**
   - Si una clave o credencial llegara a commitearse y subirse al repositorio público, considerarla **inmediatamente comprometida**: rotarla/revocarla primero en todos los entornos y luego purgarla del historial de Git (`git filter-repo`) antes de volver a sincronizar.

