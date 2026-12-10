# Documentación Técnica: Endpoints, Seguridad y Flujos de Bison-tx

Este documento detalla el contrato completo de rutas HTTP, la cadena de seguridad y permisos por rol, el manejo de errores SSR/HTMX y los flujos técnicos internos de todos los módulos implementados en **Bison-tx**.

---

## 1. Convenciones HTTP y Contrato Web

Bison-tx no expone una API REST JSON para consumo SPA; es una aplicación **Spring MVC + Thymeleaf** con un contrato estricto entre renderizado completo (SSR), actualizaciones parciales (HTMX) y mutaciones seguras (PRG + CSRF):

1. **Lecturas completas (`GET` sin `HX-Request`):** Retornan vistas Thymeleaf completas heredando de `templates/layout/base.html` (o vistas independientes en `templates/auth/`).
2. **Lecturas parciales (`GET` con `HX-Request: true` o endpoints de fragmentos):** Retornan únicamente un fragmento HTML de Thymeleaf (por ejemplo, grilla paginada, resultados de autocompletado, preview en vivo de disponibilidad o contenido de un *slide-over drawer*). **HTMX nunca se usa para mutaciones.**
3. **Mutaciones (`POST`):** Siempre se envían desde formularios Thymeleaf tradicionales (`th:action`), protegidos con token CSRF (`CookieCsrfTokenRepository`), siguiendo el patrón **Post-Redirect-Get (PRG)**:
   - Ante éxito: redirigen (`302`) con `RedirectAttributes` (`bannerTipo` = `exito` | `aviso` | `error` y `bannerMensaje`).
   - Ante error de validación o negocio: re-renderizan la vista conservando errores de `BindingResult` o redirigen a la agenda con el banner de error correspondiente.
4. **Atributos globales de modelo (`GlobalExceptionHandler`):** En toda vista se inyectan automáticamente `usuarioActual` (`CustomUserDetails`) y `complejoMarca` (`ComplejoMarcaView` con nombre y logo del complejo).

---

## 2. Pipeline de Seguridad, JWT, CSRF y Manejo de Errores

### Orden de ejecución de filtros e interceptores
```mermaid
flowchart LR
    A["Request HTTP"] --> B["MultipartFilter<br/>(antes de Security)"]
    B --> C["JwtAuthenticationFilter<br/>(Cookie HttpOnly + tokenVersion)"]
    C --> D["CsrfFilter + CsrfCookieFilter<br/>(Cookie SameSite=Strict)"]
    D --> E["AuthorizationFilter<br/>(URLs + @PreAuthorize)"]
    E --> F["CambioPasswordObligatorioInterceptor<br/>(HandlerInterceptor)"]
    F --> G["@Controller MVC"]
```

### Detalles de autenticación y autorización
- **Sesión Stateless (`SessionCreationPolicy.STATELESS`):** No se utiliza `HttpSession` para autenticación.
- **JWT en Cookie `HttpOnly` (`BISON_TX_TOKEN`):** Firmado con **HS256** (`JwtProvider`), atributos `HttpOnly=true`, `SameSite=Strict`, `Path=/`, `Secure` configurable vía `JWT_COOKIE_SECURE`.
  - Vigencia estándar: `8 horas` (`JWT_EXPIRATION_MS`).
  - Con **"Recuérdame"**: `7 días` (`JWT_REMEMBER_ME_EXPIRATION_MS`).
  - Claims incluidos: `sub` (email), `userId`, `rol`, `nombre`, `tokenVersion`, `iat`, `exp`.
- **Revocación instantánea:** En cada petición, `JwtAuthenticationFilter` consulta `Usuario` en base de datos y verifica `usuario.isActivo()` y que `usuario.getTokenVersion() == tokenVersionClaim`. Si no coincide (por cierre de sesión, cambio de email o cambio/restablecimiento de contraseña), limpia la cookie y rechaza la autenticación.
- **Respuestas de seguridad según tipo de petición:**
  - **No autenticado (`401`):** Si llega `HX-Request: true`, responde `401` + header `HX-Redirect: /login?expirada`. En navegación normal, redirige a `/login?expirada`.
  - **Sin permisos (`403`):** Si llega `HX-Request: true`, responde `403` + header `HX-Redirect: /inicio?denegado`. En navegación normal, redirige a `/inicio?denegado`.
  - **Cambio obligatorio de contraseña (`debeCambiarPassword == true`):** `CambioPasswordObligatorioInterceptor` bloquea toda ruta protegida (excluyendo `/login`, `/cerrar-sesion`, `/cambiar-password`, `/restablecer-password` y assets) y redirige a `/cambiar-password` (o `403` + `HX-Redirect: /cambiar-password` en HTMX).
- **Manejo centralizado de excepciones (`GlobalExceptionHandler`):**
  - `MaxUploadSizeExceededException` → `400 Bad Request` ("Archivo demasiado pesado", > 5 MB).
  - `ReglaNegocioException` → `400 Bad Request` ("Operación no permitida").
  - `OptimisticLockingFailureException` / `OptimisticLockException` → `409 Conflict` ("Edición simultánea detectada").
  - `DataIntegrityViolationException` → `409 Conflict` ("Conflicto de integridad en los datos").
  - `MethodArgumentTypeMismatchException` → `400 Bad Request` ("Parámetro inválido").
  - **En peticiones HTMX (`HX-Request: true`):** retorna `200 OK` con el fragmento `fragments/error-htmx :: alertaError` para renderizar la alerta dentro del contenedor destino sin romper la vista; en SSR completo renderiza `error/operacion`.

---

## 3. Matriz de Permisos por Rol

| Capacidad / Módulo | `SUPER_ADMIN` | `ENCARGADO` | `RECEPCIONISTA` |
| --- | :---: | :---: | :---: |
| Inicio (`/inicio`) y Mi Perfil (`/mi-perfil`) | Sí | Sí | Sí |
| Configuración del Complejo y Alias (`/complejo/**`) | **Sí** | No | No |
| Gestión de Deportes (`/deportes/**`) | **Sí** | No | No |
| Consultar catálogo de Canchas (`GET /canchas`) | Sí | Sí | Sí |
| Crear, editar y activar/desactivar Canchas (`/canchas/nueva`, `editar`, `guardar`, `estado`) | **Sí** | No | No |
| Consultar Agenda, buscar clientes, reservar y cobrar saldos (`/turnos`, `/clientes/**`) | Sí | Sí | Sí |
| Agendar o reprogramar/extender turnos en horarios ya finalizados (carga retroactiva) | **Sí** | **Sí** | No |
| Cancelar turnos **sin** pagos registrados | Sí | Sí | Sí |
| Cancelar turnos **con** señas/pagos (elegir `RETENER` o `REEMBOLSAR`) | **Sí** | **Sí** | No |
| Modificar o cancelar turnos ya **finalizados** (corrección administrativa) | **Sí** | No | No |

---

## 4. Catálogo Completo de Endpoints

### 4.1 Autenticación y Sesión (`LoginController`)
| Método | Ruta | Acceso | Parámetros / Payload | Tipo | Respuesta / Comportamiento |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/` | Público | — | Redirect | Redirige a `/inicio` (o `/cambiar-password` si corresponde) si hay sesión; caso contrario a `/login`. |
| `GET` | `/login` | Público | Query opcional: `expirada`, `logout` | SSR | Vista `auth/login`. Si ya está autenticado, redirige a `/inicio`. Muestra banner si viene de sesión vencida o logout. |
| `POST` | `/login` | Público (CSRF) | `LoginForm`: `email`, `password`, `recordarme` | PRG | Valida credenciales con `AuthenticationManager`, actualiza `ultimoAcceso`, emite JWT en cookie `HttpOnly` y redirige a `/inicio` (o `/cambiar-password`). |
| `POST` | `/cerrar-sesion` | Autenticado (CSRF) | — | PRG | Incrementa `tokenVersion` del usuario (revoca JWT activo), elimina cookie `BISON_TX_TOKEN`, limpia contexto y redirige a `/login?logout`. |

### 4.2 Contraseñas y Recuperación (`PasswordController`)
| Método | Ruta | Acceso | Parámetros / Payload | Tipo | Respuesta / Comportamiento |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/cambiar-password` | Autenticado | — | SSR | Vista `auth/cambiar-password`. Permite actualizar contraseña propia (y desbloquear `debeCambiarPassword`). |
| `POST` | `/cambiar-password` | Autenticado (CSRF) | `CambiarPasswordForm`: `passwordActual`, `nuevaPassword`, `confirmacionPassword` | PRG | Valida contraseña actual, exige contraseña distinta, actualiza hash BCrypt, limpia `debeCambiarPassword`, incrementa `tokenVersion`, invalida tokens pendientes, emite nuevo JWT y redirige a `/inicio`. |
| `GET` | `/restablecer-password` | Público | Query: `token` | SSR | Valida el hash SHA-256 del token (vigencia 30 min, no usado, usuario activo) y renderiza `auth/restablecer-password`. |
| `POST` | `/restablecer-password` | Público (CSRF) | `RestablecerPasswordForm`: `token`, `nuevaPassword`, `confirmacionPassword` | PRG | Consume el token de un solo uso, actualiza hash BCrypt, incrementa `tokenVersion`, invalida tokens pendientes y redirige a `/login`. |

### 4.3 Mi Perfil (`PerfilController`)
| Método | Ruta | Acceso | Parámetros / Payload | Tipo | Respuesta / Comportamiento |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/mi-perfil` | Autenticado | — | SSR | Vista `usuario/mi-perfil` con datos actuales (`MiPerfilView`), formulario de datos (`MiPerfilForm`) y formulario de cambio de contraseña. |
| `POST` | `/mi-perfil/datos` | Autenticado (CSRF) | `MiPerfilForm`: `nombre`, `apellido`, `email`, `documento`, `telefono`, `passwordActual` | PRG | Actualiza datos personales. Si cambia el email, exige `passwordActual` válida, verifica unicidad, incrementa `tokenVersion` y renueva la cookie JWT. Si cambia el nombre, también renueva la cookie JWT. Redirige a `/mi-perfil`. |
| `POST` | `/mi-perfil/password` | Autenticado (CSRF) | `CambiarPasswordForm`: `passwordActual`, `nuevaPassword`, `confirmacionPassword` | PRG | Cambia la contraseña propia, incrementa `tokenVersion`, renueva cookie JWT y redirige a `/mi-perfil`. |

### 4.4 Tablero de Inicio (`InicioController`)
| Método | Ruta | Acceso | Parámetros / Payload | Tipo | Respuesta / Comportamiento |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/inicio` | Autenticado | Query opcional: `denegado` | SSR | Vista `inicio/index` con KPIs rápidos: nombre del complejo, `%` de seña sugerida, cantidad de alias activos, canchas activas, deportes activos y turnos activos del día actual. |

### 4.5 Configuración del Complejo y Alias de Pago (`ComplejoController`)
> Todos los endpoints bajo `/complejo` requieren `@PreAuthorize("hasRole('SUPER_ADMIN')")`.

| Método | Ruta | Acceso | Parámetros / Payload | Tipo | Respuesta / Comportamiento |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/complejo` | `SUPER_ADMIN` | — | SSR | Vista `complejo/index` con formulario del complejo singleton y listado de alias ordenados por activo, principal y nombre. |
| `POST` | `/complejo` | `SUPER_ADMIN` (CSRF) | `ConfiguracionComplejoForm` + `MultipartFile archivoLogo` (opcional) | PRG | Actualiza datos institucionales/fiscales, políticas operativas y logo (validado por magic bytes, máx. 5 MB; soporta `quitarLogo`). Redirige a `/complejo`. |
| `GET` | `/complejo/alias/nuevo` | `SUPER_ADMIN` | — | HTMX `GET` | Fragmento `complejo/fragments/alias-drawer :: formularioAlias` vacío. |
| `GET` | `/complejo/alias/{id}/editar` | `SUPER_ADMIN` | Path: `id` | HTMX `GET` | Fragmento `complejo/fragments/alias-drawer :: formularioAlias` precargado. |
| `POST` | `/complejo/alias/guardar` | `SUPER_ADMIN` (CSRF) | `AliasPagoForm`: `id`, `alias`, `cbuCvu`, `titular`, `bancoBilletera`, `esPrincipal` | PRG | Crea o actualiza un alias validando unicidad de `alias` y `cbuCvu`. Si se marca como principal, quita la marca al anterior. Redirige a `/complejo`. |
| `POST` | `/complejo/alias/{id}/principal` | `SUPER_ADMIN` (CSRF) | Path: `id` | PRG | Designa un alias activo como principal (único en el complejo). Redirige a `/complejo`. |
| `POST` | `/complejo/alias/{id}/estado` | `SUPER_ADMIN` (CSRF) | Path: `id`, Param: `activo` (`boolean`) | PRG | Activa o desactiva lógicamente el alias. Al desactivar un alias principal, le quita automáticamente la bandera `esPrincipal`. Redirige a `/complejo`. |

### 4.6 Catálogo de Deportes (`DeporteController`)
> Todos los endpoints bajo `/deportes` requieren `@PreAuthorize("hasRole('SUPER_ADMIN')")`.

| Método | Ruta | Acceso | Parámetros / Payload | Tipo | Respuesta / Comportamiento |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/deportes` | `SUPER_ADMIN` | Query: `texto`, `soloActivos`, `page`, `size` (def. `10`, máx. `50`) | SSR / HTMX `GET` | Si `HX-Request: true`, retorna fragmento `deporte/fragments/lista-deportes :: listaDeportes`; caso contrario vista `deporte/index` con sugeridos disponibles y conteo de canchas activas por deporte. |
| `GET` | `/deportes/nuevo` | `SUPER_ADMIN` | — | HTMX `GET` | Fragmento `deporte/fragments/deporte-drawer :: formularioDeporte` vacío. |
| `GET` | `/deportes/{id}/editar` | `SUPER_ADMIN` | Path: `id` | HTMX `GET` | Fragmento `deporte/fragments/deporte-drawer :: formularioDeporte` precargado. |
| `POST` | `/deportes/guardar` | `SUPER_ADMIN` (CSRF) | `DeporteForm` (`id`, `nombre`, `descripcion`, `imagenRuta`, `quitarImagen`) + `MultipartFile archivoImagen` | PRG | Crea o edita un deporte validando unicidad de nombre e imagen (JPG/PNG/WEBP). Redirige a `/deportes`. |
| `POST` | `/deportes/sugeridos` | `SUPER_ADMIN` (CSRF) | `AgregarSugeridosForm`: lista `codigos` (`FUTBOL_5`, `FUTBOL_7`, `FUTBOL_11`, `PADEL`, `TENIS`, `BASQUET`, `VOLEY`, `HOCKEY`, `NATACION`) | PRG | Inserta en lote los deportes seleccionados del catálogo rápido omitiendo duplicados (normalizados sin acentos). Redirige a `/deportes`. |
| `POST` | `/deportes/{id}/estado` | `SUPER_ADMIN` (CSRF) | Path: `id`, Param: `activo` (`boolean`) | PRG | Activa o desactiva el deporte. Al desactivar, deshabilita automáticamente sus asignaciones en `cancha_deporte` e informa cuántas canchas fueron afectadas. Redirige a `/deportes`. |

### 4.7 Canchas, Horarios y Tarifas (`CanchaController`)
| Método | Ruta | Acceso | Parámetros / Payload | Tipo | Respuesta / Comportamiento |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/canchas` | Autenticado | Query: `texto`, `deporteId`, `soloActivas`, `page`, `size` (def. `10`, máx. `50`) | SSR / HTMX `GET` | Consulta paginada con `CriteriaBuilder` (`CanchaRepositoryImpl`). Si `HX-Request: true`, devuelve `cancha/fragments/grilla :: grillaCanchas`; si no, `cancha/index`. |
| `GET` | `/canchas/nueva` | `SUPER_ADMIN` | — | SSR | Vista `cancha/formulario` precargada con superficie `CESPED_SINTETICO`, horario general `09:00–23:00` y lista de deportes activos. |
| `GET` | `/canchas/{id}/editar` | `SUPER_ADMIN` | Path: `id` | SSR | Vista `cancha/formulario` precargada con configuración actual, modo de horario inferido (`GENERAL` o `POR_DIA`), tarifas y costo de iluminación. |
| `POST` | `/canchas/guardar` | `SUPER_ADMIN` (CSRF) | `CanchaForm` (datos físicos, `iluminacion`, `costoIluminacion`, `modoHorario`, horarios por día, lista `deportes[]` con duración múltiplo de 15 min y `precioTurno`) + `MultipartFile archivoImagen` | PRG | Adquiere bloqueo pesimista en edición, valida duplicado de nombre, cruce de medianoche entre días, compatibilidad con turnos vigentes/futuros y guarda imagen. Redirige a `/canchas`. |
| `POST` | `/canchas/{id}/estado` | `SUPER_ADMIN` (CSRF) | Path: `id`, Param: `activo` (`boolean`) | PRG | Activa o desactiva la cancha. Impide desactivar si posee turnos vigentes o futuros no cancelados. Redirige a `/canchas`. |

### 4.8 Clientes — Autocompletado y Deduplicación (`ClienteController`)
| Método | Ruta | Acceso | Parámetros / Payload | Tipo | Respuesta / Comportamiento |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/clientes/autocompletar` | Autenticado | Query: `q` (mín. 2 caracteres) | HTMX `GET` | Busca hasta 6 clientes activos por nombre, apellido, teléfono (original o normalizado) o DNI. Devuelve `turno/fragments/cliente-busqueda :: resultadosBusqueda`. |
| `GET` | `/clientes/verificar-telefono` | Autenticado | Query: `clienteTelefono`, `clienteId` (opcional) | HTMX `GET` | Normaliza el teléfono (solo dígitos, mín. 6) y verifica si pertenece a otro cliente ya existente. Devuelve `turno/fragments/cliente-busqueda :: alertaTelefono` para evitar duplicados al crear desde la reserva. |

### 4.9 Turnos, Agenda Semanal y Pagos (`TurnoController`)
| Método | Ruta | Acceso | Parámetros / Payload | Tipo | Respuesta / Comportamiento |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/turnos` | Autenticado | Query: `canchaId`, `fechaInicio` (`YYYY-MM-DD`) | SSR / HTMX `GET` | Genera agenda de 7 días para la cancha seleccionada en intervalos de 15 min. Si `HX-Request: true`, devuelve `turno/fragments/agenda :: contenidoAgenda`; si no, `turno/index`. |
| `GET` | `/turnos/nuevo` | Autenticado | Query: `canchaId` (req.), `fecha`, `hora` (`HH:mm`), `fechaInicioAgenda` | HTMX `GET` | Abre el drawer de nueva reserva (`turno/fragments/turno-drawer-nuevo :: drawerNuevoTurno`) con deportes habilitados, alias activos y preview inicial de disponibilidad/tarifa. |
| `GET` | `/turnos/preview-disponibilidad` | Autenticado | Query: `canchaId` (req.), `fechaOperativa`, `horaInicio` (`HH:mm`), `deporteId`, `bloquesConsecutivos` (`1..3`), `conIluminacion`, `esSemanal`, `cantidadSemanas` (`2..24`), `excluirTurnoId` | HTMX `GET` | Valida en tiempo real horario de cancha, cruce de medianoche, solapamientos (en todas las semanas si es serie), permiso de carga retroactiva y calcula tarifa base + iluminación + seña sugerida. Devuelve `turno/fragments/preview-disponibilidad :: previewDisponibilidad`. |
| `POST` | `/turnos/reservar` | Autenticado (CSRF) | `TurnoReservaForm` + `fechaInicioAgenda` | PRG | Crea 1 turno o una serie semanal (`2..24` fechas) bajo bloqueo pesimista sobre `Cancha`, resuelve o registra `Cliente` y opcionalmente registra el cobro inicial (`SIN_PAGO`, `SENA_SUGERIDA`, `TOTAL`, `MONTO_LIBRE`). Redirige a `/turnos`. |
| `GET` | `/turnos/{id}/detalle` | Autenticado | Path: `id`, Query: `fechaInicioAgenda` | HTMX `GET` | Carga el drawer de detalle (`turno/fragments/turno-drawer-detalle :: drawerDetalleTurno`) con datos del cliente, tarifa desglosada, historial de pagos, estado visual (`Reservado`/`Confirmado`/`En curso`/`Finalizado`/`Cancelado`), acciones de cobro, reprogramación, extensión de serie y cancelación. |
| `POST` | `/turnos/{id}/pagos` | Autenticado (CSRF) | Path: `id`, `TurnoCobroSaldoForm` (`monto`, `medioPago`, `aliasPagoId`, `motivo`), `canchaId`, `fechaInicioAgenda` | PRG | Registra un nuevo movimiento `INGRESO` inmutable en `pagos` y actualiza `montoPagado`, `saldoPendiente` y `estadoPago` del turno bajo bloqueo pesimista. Redirige a `/turnos`. |
| `POST` | `/turnos/{id}/reprogramar` | Autenticado (CSRF) | Path: `id`, `TurnoReprogramarForm` (`fechaOperativa`, `horaInicio`, `deporteId`, `bloquesConsecutivos`, `conIluminacion`, `aplicarAFuturosSerie`, `observaciones`), `canchaId`, `fechaInicioAgenda` | PRG | Reprograma el turno (o el turno + futuros activos de su serie semanal) validando disponibilidad atómica y que la nueva tarifa no sea menor al monto ya cobrado. Redirige a `/turnos`. |
| `POST` | `/turnos/{id}/extender-serie` | Autenticado (CSRF) | Path: `id`, `TurnoExtenderSerieForm` (`cantidadSemanas` `1..24`), `canchaId`, `fechaInicioAgenda` | PRG | Agrega semanas consecutivas a continuación de la última fecha activa de una serie semanal, validando todas las fechas antes de persistir y actualizando `totalSerie`. Redirige a `/turnos`. |
| `POST` | `/turnos/{id}/cancelar` | Autenticado (CSRF) | Path: `id`, `TurnoCancelarForm` (`accionPago`: `RETENER` \| `REEMBOLSAR`, `medioReembolso`, `aliasReembolsoId`, `cancelarFuturosSerie`, `motivo`), `canchaId`, `fechaInicioAgenda` | PRG | Cancela el turno liberando la cancha. Si tiene pagos, exige `ENCARGADO` o `SUPER_ADMIN` y elección explícita entre retener o reembolsar (genera `EGRESO` inmutable). Si `cancelarFuturosSerie=true`, cancela los futuros sin pagos de la misma serie. Redirige a `/turnos`. |

### 4.10 Recursos Estáticos y Uploads
- `GET /css/**`, `GET /js/**`, `GET /images/**`, `GET /favicon.ico`: Públicos desde `src/main/resources/static/` (excluidos del filtro JWT).
- `GET /uploads/**`: Público, mapeado por `WebMvcConfig` hacia el directorio local configurado en `app.uploads.dir` (por defecto `./uploads/`).

---

## 5. Flujos Técnicos y Operativos Detallados

### 5.1 Autenticación JWT en Cookie `HttpOnly` y Revocación por `tokenVersion`
```mermaid
sequenceDiagram
    actor Op as Operador
    participant LC as LoginController
    participant AM as AuthenticationManager
    participant DB as MySQL (usuarios)
    participant JWT as JwtProvider + JwtCookieService

    Op->>LC: POST /login (email, password, recordarme + CSRF)
    LC->>AM: authenticate(email, password)
    AM->>DB: Buscar usuario activo y validar BCrypt
    AM-->>LC: CustomUserDetails
    LC->>DB: Actualizar ultimo_acceso
    LC->>JWT: Generar HS256 (sub, userId, rol, nombre, tokenVersion)
    JWT-->>Op: Set-Cookie BISON_TX_TOKEN (HttpOnly, SameSite=Strict)
    alt debeCambiarPassword == true
        LC-->>Op: 302 Redirect /cambiar-password
    else normal
        LC-->>Op: 302 Redirect /inicio
    end
```

**Revocación inmediata:**
- Al hacer `POST /cerrar-sesion`, cambiar contraseña (`/cambiar-password`, `/mi-perfil/password`, `/restablecer-password`) o cambiar el email en `/mi-perfil/datos`, se ejecuta `usuario.incrementarTokenVersion()`.
- Cualquier cookie JWT anterior (en otro navegador o dispositivo) queda rechazada en la siguiente solicitud porque `JwtAuthenticationFilter` compara el claim `tokenVersion` contra el valor actual en BD.

### 5.2 Configuración de Canchas, Cruce de Medianoche y Protección de Agenda
Al ejecutar `POST /canchas/guardar`:
1. **Validación de deportes (`CanchaDeporte`):** Al menos 1 deporte activo habilitado, duración múltiplo de `15` min entre `15` y `360`, y `precioTurno >= 0.00`. Si se deshabilita un deporte en una cancha existente, se rechaza si existen turnos vigentes o futuros con ese deporte.
2. **Validación de iluminación:** Si `iluminacion == true`, se guarda `costoIluminacion >= 0.00` (recargo por bloque); si `iluminacion == false`, se normaliza a `0.00`.
3. **Modos de horario (`GENERAL` o `POR_DIA`):**
   - Si `horaCierre <= horaApertura` (y distintas entre sí), el día **cruza medianoche** (ej. `09:00` a `01:30 (+1d)`).
   - Se valida que el cierre post-medianoche del día `D` no se superponga con la apertura del día `D+1`.
   - En edición, bajo `findByIdForUpdate`, se consultan los turnos vigentes/futuros de la cancha y se impide cerrar un día o achicar una franja que deje afuera algún turno ya agendado.
4. **Imagen opcional:** Validada por magic bytes (JPG/PNG/WEBP, máx. 5 MB); si la transacción falla, se elimina el archivo recién subido; si tiene éxito y había imagen previa, se limpia la anterior.

### 5.3 Agenda Semanal de 7 Días y Reserva Individual / Serie Semanal
```mermaid
sequenceDiagram
    actor Op as Operador
    participant TC as TurnoController
    participant TS as TurnoServiceImpl
    participant CS as ClienteServiceImpl
    participant PS as PagoServiceImpl
    participant DB as MySQL

    Op->>TC: GET /turnos (canchaId, fechaInicio)
    TC->>TS: obtenerAgenda(canchaId, fechaInicio, rol)
    TS-->>Op: Grilla 7 días x columnas cada 15 min

    Op->>TC: GET /turnos/nuevo (canchaId, fecha, hora)
    TC-->>Op: Drawer Nuevo Turno + Preview inicial

    loop Edición interactiva en el drawer (HTMX GET)
        Op->>TC: GET /clientes/autocompletar?q=...
        Op->>TC: GET /clientes/verificar-telefono?clienteTelefono=...
        Op->>TC: GET /turnos/preview-disponibilidad?...
        TC-->>Op: Disponibilidad, tarifa base, iluminación, total y seña sugerida
    end

    Op->>TC: POST /turnos/reservar (TurnoReservaForm + CSRF)
    TC->>TS: reservar(form, usuarioId, rol)
    TS->>DB: SELECT ... FROM canchas WHERE id=? FOR UPDATE
    TS->>TS: Validar cancha, deporte, iluminación y todas las fechas (1 o 2..24 semanas)
    TS->>CS: resolverORegistrarDesdeReserva(datosCliente)
    TS->>DB: INSERT turnos (compartiendo serie_id si es semanal)
    opt montoACobrar > 0
        TS->>PS: registrarIngreso(primerTurno, usuarioId, monto, medio, alias)
        PS->>DB: INSERT pagos (INGRESO) + actualizar saldo/estadoPago
    end
    TC-->>Op: 302 Redirect /turnos + banner de confirmación
```

**Reglas invariantes aplicadas en la reserva:**
- **Intervalos de 15 minutos:** `horaInicio` debe terminar en `:00`, `:15`, `:30` o `:45`.
- **Bloques consecutivos:** De `1` a `3` bloques; `duracionTotal = duracionTurnoMinutos * bloques`, `precioBase = precioTurno * bloques`, `montoIluminacion = costoIluminacion * bloques` (si aplica), `precioLista = precioBase + montoIluminacion`.
- **`fechaOperativa` y madrugada:** Un turno que comienza después de las `00:00` dentro de una jornada nocturna con cruce de medianoche mantiene la `fechaOperativa` de la jornada de apertura, mientras `inicio` y `fin` guardan el `LocalDateTime` real del día siguiente.
- **Anti-solapamiento:** Se verifica `inicioA < finB && finA > inicioB` sobre la cancha física contra todos los turnos cuyo estado sea distinto de `CANCELADO` (sin importar el deporte).
- **Atomicidad de series semanales:** Si se reservan `N` semanas (`2` a `24`), se validan las `N` fechas antes de insertar; si cualquier semana presenta conflicto o cierre, la operación completa se rechaza informando exactamente qué semana chocó. El cobro inicial (`SENA_SUGERIDA`, `TOTAL` o `MONTO_LIBRE`) se imputa a la **1.ª fecha** de la serie.
- **Deduplicación de clientes:** Al crear un cliente rápido desde la reserva, se normaliza el teléfono a solo dígitos (mín. 6) y se valida unicidad de `telefono_normalizado` y `dni` opcional.

### 5.4 Reprogramación y Extensión de Series Semanales
- **Reprogramar (`POST /turnos/{id}/reprogramar`):**
  - Bloquea `Cancha` y `Turno` (`FOR UPDATE`).
  - Permite cambiar fecha, hora, deporte, bloques consecutivos, iluminación y observaciones.
  - Si `aplicarAFuturosSerie=true` sobre una serie semanal, desplaza también todos los turnos futuros no cancelados aplicando el mismo `deltaDias` y la nueva hora/tarifa.
  - Excluye de la verificación de solapamiento los propios turnos que se están moviendo y garantiza que `nuevoPrecioFinal >= montoPagado` en cada turno afectado.
  - Turnos ya finalizados solo pueden ser modificados por `SUPER_ADMIN`.
- **Extender serie (`POST /turnos/{id}/extender-serie`):**
  - Toma la última fecha activa de la serie como referencia y genera de `1` a `24` semanas adicionales consecutivas con el mismo horario, cliente, bloques e iluminación (tomando la tarifa vigente de `CanchaDeporte`).
  - Valida todas las nuevas fechas de forma atómica antes de guardar y actualiza `totalSerie` en todos los turnos de la serie.

### 5.5 Cobro de Saldo y Libro Inmutable de Pagos (`PagoServiceImpl`)
- Los registros de `pagos` son **inmutables** (nunca se modifican ni eliminan).
- Cada ingreso (`POST /turnos/{id}/pagos` o cobro inicial al reservar) valida `0 < monto <= saldoPendiente`, exige `AliasPago` activo obligatorio cuando `medioPago == TRANSFERENCIA` (opcional si es `QR`), inserta un registro `INGRESO` con operador y timestamp, y actualiza en el turno:
  - `montoPagado += monto`
  - `saldoPendiente = precioFinal - montoPagado`
  - `estadoPago`: `PAGADO` si `saldoPendiente == 0`, o `SENADO` si `montoPagado > 0`.

### 5.6 Cancelación de Turnos (Retención vs. Reembolso)
Al ejecutar `POST /turnos/{id}/cancelar`:
1. Adquiere bloqueo pesimista sobre `Cancha` y `Turno`.
2. Si el turno ya finalizó, solo `SUPER_ADMIN` puede cancelarlo.
3. **Si `montoPagado == 0`:** Marca el turno como `CANCELADO` y libera inmediatamente el espacio en la agenda.
4. **Si `montoPagado > 0`:**
   - Solo permitido para `ENCARGADO` o `SUPER_ADMIN`.
   - Exige `accionPago` explícita:
     - `RETENER`: El turno pasa a `CANCELADO` conservando el historial de ingresos ya cobrados.
     - `REEMBOLSAR`: Inserta un contra-movimiento inmutable de tipo `EGRESO` en `pagos` por el total cobrado (con medio de devolución y alias si es transferencia), y marca el turno como `CANCELADO` con `estadoPago = REEMBOLSADO`.
5. **Cancelación de futuros de serie (`cancelarFuturosSerie=true`):** Cancela automáticamente las fechas posteriores activas de la misma serie que **no tengan pagos registrados**; si alguna fecha futura ya tiene pagos, detiene la transacción y solicita cancelarla individualmente para resolver retención o reembolso de forma explícita.
