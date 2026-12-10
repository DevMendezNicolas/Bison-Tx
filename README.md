# Bison-tx — Gestión Integral para Complejos Deportivos

**Bison-tx** es una plataforma web diseñada específicamente para administrar la operación diaria de un complejo deportivo de forma ágil, ordenada y sin errores. Centraliza en un solo lugar la agenda de canchas, las reservas individuales y turnos fijos semanales, las tarifas por deporte e iluminación nocturna, los datos de clientes, el registro de señas y pagos, y las reglas de funcionamiento del predio.

Pensado para **dueños, encargados y recepcionistas**, Bison-tx reemplaza cuadernos, planillas dispersas y conversaciones perdidas de WhatsApp por una herramienta visual, rápida y accesible desde cualquier computadora, tablet o celular.

---

## ¿Qué problemas resuelve Bison-tx?

Administrar un complejo deportivo suele volverse caótico en los horarios pico. Así cambia la operación diaria al incorporar Bison-tx:

| Situación habitual sin sistema | Cómo lo resuelve Bison-tx |
| --- | --- |
| **Dobles reservas** cuando dos personas atienden al mismo tiempo o anotan en distintos lugares. | La agenda es única y bloquea el horario al instante: es imposible superponer dos turnos en la misma cancha, incluso si se practican deportes distintos. |
| **Confusión con turnos nocturnos** que empiezan a las 23:30 o 00:00 y terminan de madrugada. | Cada cancha maneja su propio horario día por día, incluyendo jornadas que cruzan la medianoche (por ejemplo, de 09:00 a 01:30 del día siguiente) sin perder claridad en la agenda. |
| **Cálculos manuales propensos a error** al sumar bloques extra, recargo de luz o señas. | El sistema calcula automáticamente duración, precio base, recargo por iluminación, seña sugerida y saldo pendiente en tiempo real antes de confirmar la reserva. |
| **Turnos fijos difíciles de mantener**, teniendo que copiar fechas semana tras semana. | Permite crear series semanales de 2 a 24 semanas en un solo paso, mover toda la serie de horario o extenderla por más semanas con un clic. |
| **Descontrol en transferencias y cobros** sin saber qué recepcionista cobró ni a qué alias entró el dinero. | Cada seña, cobro de saldo o reembolso queda registrado de forma permanente con fecha, hora, medio de pago, alias bancario/billetera destino y responsable. |
| **Clientes duplicados** con nombres distintos o teléfonos mal anotados. | Buscador instantáneo mientras se reserva y detección automática si el teléfono ya pertenece a un cliente existente. |
| **Falta de control sobre permisos** del personal. | Roles bien definidos (`Super Administrador`, `Encargado` y `Recepcionista`) para que cada persona opere exactamente lo que le corresponde. |

---

## Funcionalidades Principales

### 1. Tablero de Inicio en Tiempo Real
Al ingresar al sistema, el operador cuenta con una vista resumida del estado actual del complejo:
- Identidad visual personalizada con el **nombre y logo propio del complejo**.
- **Turnos activos del día** para medir de un vistazo el movimiento de la jornada.
- Cantidad de **canchas habilitadas**, **deportes activos** y **alias de cobro disponibles**.
- Referencia rápida del **porcentaje de seña sugerido** vigente y accesos directos a los módulos más utilizados.

---

### 2. Agenda Visual Semanal (7 Días)
El corazón operativo de Bison-tx es su agenda interactiva por cancha:
- **Vista de 7 días completos** con columnas en intervalos precisos de **15 minutos**, permitiendo avanzar o retroceder semanas o volver a "Hoy" al instante.
- **Cambio rápido de cancha** sin recargar toda la pantalla, viendo características clave de cada espacio (tipo de superficie, si es techada y si cuenta con iluminación).
- **Lectura inmediata de cada turno:** muestra horario, cliente, deporte, indicador de iluminación nocturna, si pertenece a un turno fijo semanal (incluyendo aviso cuando llega a la última fecha de la serie) y su estado operativo y de cobro (*Reservado*, *Confirmado*, *En curso*, *Finalizado*, *Pendiente*, *Señado* o *Pagado*).
- **Soporte real para horarios nocturnos:** si una cancha opera hasta después de la medianoche, los turnos de madrugada se mantienen agrupados en la jornada operativa correcta para evitar confusiones en el cierre del día.

---

### 3. Reserva Ágil con Verificación en Vivo
Hacer clic en cualquier horario libre despliega un **panel lateral deslizable** sin abandonar la agenda:
- **Validación instantánea de disponibilidad:** al elegir deporte, cantidad de bloques consecutivos (hasta 3 bloques seguidos), iluminación o recurrencia semanal, el sistema confirma en el acto si el espacio está libre y si alcanza el tiempo antes del cierre o del turno siguiente.
- **Presupuesto transparente en vivo:** desglosa precio base del deporte, adicional por iluminación nocturna, valor total del turno y monto de seña sugerido según la política del complejo.
- **Flexibilidad de cobro al reservar:** permite agendar sin pago inicial, cobrar la seña sugerida con un clic, cobrar el valor total o ingresar un monto libre de seña.

---

### 4. Turnos Fijos Semanales (Series Recurrentes)
Ideal para grupos habituales, escuelitas o ligas que juegan el mismo día y horario todas las semanas:
- **Creación en lote (2 a 24 semanas):** antes de confirmar, Bison-tx verifica automáticamente que **todas** las semanas elegidas estén disponibles. Si alguna fecha futura ya está ocupada o la cancha cierra ese día, avisa exactamente qué semana tiene conflicto antes de guardar nada.
- **Reprogramación flexible:** al modificar día, horario, deporte, duración o iluminación de un turno fijo, el operador puede elegir aplicarlo solo a esa fecha o trasladarlo automáticamente a **todas las fechas futuras de la serie**.
- **Extensión de serie en un paso:** cuando un turno fijo se acerca a su última fecha, se puede renovar por 1 a 24 semanas adicionales manteniendo cliente, horario y preferencias.
- **Cancelación ordenada:** permite dar de baja una fecha puntual o cancelar también las fechas futuras sin pagos de la misma serie, liberando inmediatamente esos espacios en la agenda.

---

### 5. Gestión de Canchas Multideporte, Horarios e Iluminación
Cada espacio físico del predio puede configurarse con total precisión según la realidad del complejo:
- **Espacios interdisciplinarios:** una misma cancha puede habilitar múltiples deportes (por ejemplo, *Fútbol 5* y *Hockey*, o *Básquet* y *Vóley*), definiendo para cada disciplina su **duración de turno** (múltiplos de 15 minutos, desde 15 hasta 360 minutos) y su **precio fijo por turno**.
- **Ficha técnica y fotografía:** nombre único, tipo de superficie (*Césped sintético*, *Césped natural*, *Blindex / Pádel*, *Polvo de ladrillo*, *Parquet*, *Cemento*, *Arena*, *Pileta*, *Otra*), indicador de techado, observaciones e imagen real de la cancha.
- **Iluminación nocturna con costo propio:** cada cancha indica si dispone de iluminación y cuál es el adicional por bloque cuando el turno utiliza luz.
- **Horarios independientes por cancha:** cada cancha puede configurarse con un **horario general** para toda la semana o **personalizado día por día** (marcando días cerrados y horarios distintos los fines de semana o cierres post-medianoche).
- **Protección automática contra errores:** el sistema impide desactivar una cancha, quitar un deporte o recortar un horario si existen turnos vigentes o futuros que quedarían afectados.

---

### 6. Control de Señas, Saldos y Cancelaciones Transparentes
La gestión económica de cada reserva queda ordenada de principio a fin:
- **Cobro de saldos pendientes:** desde el detalle del turno se pueden registrar uno o varios pagos hasta completar el valor total, eligiendo el medio de pago (**Efectivo**, **Transferencia**, **Tarjeta** o **QR**).
- **Control de alias en transferencias:** cuando el cliente paga por transferencia, el operador selecciona obligatoriamente a qué **alias o billetera activa del complejo** ingresó el dinero.
- **Historial inalterable de movimientos:** cada cobro y cada devolución queda asentado en un historial permanente (nunca se borra ni altera un pago ya registrado), mostrando fecha, hora, monto, medio, alias, motivo y operador responsable.
- **Cancelaciones claras cuando ya hubo dinero involucrado:** si un turno con seña o pago total se cancela, solo un *Encargado* o *Super Administrador* puede hacerlo y debe definir explícitamente si:
  1. **Retiene el monto abonado** (según la política de cancelación del complejo), o
  2. **Reembolsa el importe**, generando automáticamente el movimiento de devolución en el historial y marcando el turno como *Reembolsado*.

---

### 7. Padrón Inteligente de Clientes
Gestionar clientes habituales no agrega pasos burocráticos:
- **Autocompletado instantáneo:** al comenzar a escribir nombre, apellido, teléfono o DNI dentro del panel de reserva, aparecen los clientes coincidentes para seleccionarlos con un clic.
- **Prevención de fichas duplicadas:** si el operador carga un teléfono que ya está registrado, el sistema alerta al instante mostrando a qué cliente pertenece para reutilizar su ficha.
- **Alta rápida en el momento:** si es un cliente nuevo, se registra con nombre, apellido y teléfono (más email y DNI opcionales) en el mismo acto de crear la reserva.

---

### 8. Catálogo Rápido de Deportes
- **Puesta en marcha en segundos:** incluye un catálogo sugerido listo para activar con un clic con 9 disciplinas frecuentes (**Fútbol 5, Fútbol 7, Fútbol 11, Pádel, Tenis, Básquet, Vóley, Hockey y Natación**).
- **Personalización total:** el administrador puede crear cualquier disciplina adicional con descripción e imagen propia, filtrar por nombre o estado, y ver en cuántas canchas está activa cada una.
- **Consistencia automática:** al desactivar un deporte del complejo, se deshabilita automáticamente su oferta en las canchas donde estaba asignado.

---

### 9. Configuración del Complejo y Múltiples Alias de Cobro
Un panel exclusivo para el dueño o administrador principal permite centralizar las reglas del negocio:
- **Identidad y datos institucionales:** nombre del complejo, razón social, CUIT, dirección, teléfono, correo de contacto y carga del logo oficial.
- **Políticas operativas:** porcentaje de seña sugerido, minutos de tolerancia por ausencias (*no-show*), horas de anticipación requeridas para cancelar y texto de políticas de cancelación.
- **Múltiples alias bancarios y billeteras virtuales:** carga de tantos alias/CBU/CVU como necesite el complejo (distintos bancos, Mercado Pago, etc.), con posibilidad de definir un **alias principal** por defecto y activar o pausar cuentas cuando sea necesario.

---

### 10. Seguridad y Roles de Personal
Bison-tx protege la información del negocio con un esquema claro de responsabilidades y acceso seguro:

| Rol | Qué puede hacer en el día a día |
| --- | --- |
| **Super Administrador** *(Dueño / Dirección)* | Control total: configura datos del complejo, políticas y alias de cobro; administra deportes, canchas, tarifas y horarios; opera agenda, pagos y cancelaciones; único autorizado para corregir o cancelar turnos ya finalizados. |
| **Encargado** *(Supervisor de turno)* | Operación diaria avanzada: gestiona la agenda, turnos individuales y fijos, clientes y cobros; puede registrar cargas retroactivas y resolver cancelaciones de turnos con señas o pagos (retención o reembolso). Sin acceso a configuraciones sensibles del complejo ni alias bancarios. |
| **Recepcionista** *(Atención al público)* | Operación ágil de mostrador: consulta canchas y agenda, busca o da de alta clientes, agenda y reprograma turnos futuros, cobra señas y saldos pendientes, y cancela turnos que aún no registran pagos. |

Además, cada integrante del equipo dispone de su sección **Mi Perfil** para actualizar sus datos personales y cambiar su contraseña de forma autónoma, con opción de sesión recordada ("Recuérdame") y cierre de sesión seguro que invalida inmediatamente el acceso anterior.

---

## Ventajas de Experiencia y Diseño

- **Descanso visual en jornadas largas y nocturnas:** interfaz moderna en tonos oscuros (*Dark Slate*) con alto contraste en títulos y montos, y acentos de color pensados para identificar estados en una fracción de segundo.
- **Flujo limpio y sin interrupciones:** sin ventanas emergentes invasivas ni notificaciones que desaparecen antes de leerlas. Las acciones rápidas se resuelven en paneles laterales deslizables y las confirmaciones aparecen en banners claros en la parte superior.
- **100% adaptable a cualquier dispositivo:** funciona con la misma comodidad en una PC de recepción (con barra lateral fija y colapsable), en una tablet recorriendo el predio o desde el celular (menú deslizable y botones de tamaño táctil cómodo).
- **Información siempre confiable:** no se borran registros históricos relevantes (canchas, deportes, alias y pagos mantienen trazabilidad), evitando pérdidas de datos ante errores humanos.

---

## Un Día Típico con Bison-tx

1. **A la mañana, consulta rápida del dueño:** ingresa desde su celular al tablero de *Inicio*, ve cuántos turnos ya están agendados para hoy y revisa la ocupación de la semana en la agenda.
2. **Al mediodía, llamado de un cliente habitual:** el recepcionista hace clic en el horario de las 20:00 en *Cancha 1*, escribe las primeras letras del apellido del cliente, lo selecciona sin volver a pedir sus datos, activa el tilde de *Iluminación nocturna*, registra la seña por transferencia eligiendo el alias principal y confirma en menos de 20 segundos.
3. **A la tarde, pedido de turno fijo:** un grupo quiere jugar todos los jueves a las 21:00 durante 8 semanas. El operador activa *Turno fijo semanal (8 semanas)*; el sistema valida las 8 fechas de una sola vez, confirma disponibilidad y genera la serie completa.
4. **A la noche, cambio de planes:** un cliente avisa que no podrá asistir a un turno ya señado. El encargado abre el detalle del turno, cancela eligiendo *Reembolsar* o *Retener* según el horario de aviso, el movimiento queda documentado y la cancha vuelve a quedar libre al instante para otro grupo.

---

## Proyección y Próximas Etapas

Bison-tx está construido de forma modular para seguir creciendo junto al complejo deportivo. Sobre la base operativa actual ya planificada para próximas iteraciones se encuentran:
- **Módulo dedicado de Clientes:** vista completa del padrón, filtros avanzados e historial individual de reservas por cliente.
- **Caja Diaria y Arqueo (`Sesión de Caja`):** apertura de caja con fondo inicial, resumen en vivo de ingresos/egresos por medio de pago y por alias, y cierre con control de efectivo esperado vs. contado.
- **Cupones y Promociones:** códigos de descuento por porcentaje o monto fijo, con fechas de vigencia, tope de usos y restricción opcional por deporte.
- **Bloqueos Temporales de Cancha:** inhabilitación rápida de franjas por mantenimiento, lluvia o eventos privados.
- **Administración de Empleados en Pantalla:** alta, edición de roles y enlaces de activación/recuperación para el equipo directamente desde la interfaz.

---

## Documentación Técnica

Para desarrolladores, administradores de sistemas o evaluadores técnicos que deseen instalar el proyecto, revisar el stack o analizar los contratos y flujos internos:

- **[Guía de Instalación, Stack y Arquitectura](docs/arquitectura-e-instalacion.md):** requisitos previos, configuración de variables de entorno, arranque con Docker + MySQL 8.4 + Spring Boot, estructura de carpetas, modelo de datos y migraciones Flyway.
- **[Documentación de Endpoints, Seguridad y Flujos](docs/endpoints-y-flujos.md):** catálogo completo de rutas HTTP, contrato SSR/HTMX/PRG, pipeline JWT + CSRF, matriz detallada de permisos y diagramas de secuencia de cada flujo de negocio.
