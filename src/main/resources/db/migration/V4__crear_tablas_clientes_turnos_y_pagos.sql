CREATE TABLE clientes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(80) NOT NULL,
    apellido VARCHAR(80) NOT NULL,
    telefono VARCHAR(30) NOT NULL,
    telefono_normalizado VARCHAR(30) NOT NULL,
    email VARCHAR(120) NULL,
    dni VARCHAR(20) NULL,
    observaciones TEXT NULL,
    activo BIT(1) NOT NULL DEFAULT b'1',
    version BIGINT NOT NULL DEFAULT 0,
    fecha_creacion DATETIME(6) NOT NULL,
    fecha_actualizacion DATETIME(6) NOT NULL,
    creado_por VARCHAR(120) NOT NULL,
    actualizado_por VARCHAR(120) NOT NULL,
    CONSTRAINT pk_clientes PRIMARY KEY (id),
    CONSTRAINT uk_cliente_telefono_normalizado UNIQUE (telefono_normalizado),
    CONSTRAINT uk_cliente_dni UNIQUE (dni)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_cliente_activo ON clientes (activo);
CREATE INDEX idx_cliente_apellido_nombre ON clientes (apellido, nombre);

CREATE TABLE turnos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cancha_id BIGINT NOT NULL,
    deporte_id BIGINT NOT NULL,
    cliente_id BIGINT NOT NULL,
    fecha_operativa DATE NOT NULL,
    inicio DATETIME(6) NOT NULL,
    fin DATETIME(6) NOT NULL,
    bloques_consecutivos INT NOT NULL DEFAULT 1,
    duracion_minutos INT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    estado_pago VARCHAR(20) NOT NULL,
    precio_lista DECIMAL(10, 2) NOT NULL,
    descuento_aplicado DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    precio_final DECIMAL(10, 2) NOT NULL,
    monto_pagado DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    saldo_pendiente DECIMAL(10, 2) NOT NULL,
    es_semanal BIT(1) NOT NULL DEFAULT b'0',
    serie_id VARCHAR(36) NULL,
    orden_serie INT NULL,
    total_serie INT NULL,
    observaciones TEXT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    fecha_creacion DATETIME(6) NOT NULL,
    fecha_actualizacion DATETIME(6) NOT NULL,
    creado_por VARCHAR(120) NOT NULL,
    actualizado_por VARCHAR(120) NOT NULL,
    CONSTRAINT pk_turnos PRIMARY KEY (id),
    CONSTRAINT fk_turno_cancha FOREIGN KEY (cancha_id) REFERENCES canchas (id),
    CONSTRAINT fk_turno_deporte FOREIGN KEY (deporte_id) REFERENCES deportes (id),
    CONSTRAINT fk_turno_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_turno_cancha_fecha_estado ON turnos (cancha_id, fecha_operativa, estado);
CREATE INDEX idx_turno_cancha_intervalo ON turnos (cancha_id, inicio, fin);
CREATE INDEX idx_turno_serie ON turnos (serie_id);
CREATE INDEX idx_turno_cliente ON turnos (cliente_id);

CREATE TABLE pagos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    turno_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    alias_pago_id BIGINT NULL,
    sesion_caja_id BIGINT NULL,
    tipo_movimiento VARCHAR(15) NOT NULL,
    monto DECIMAL(10, 2) NOT NULL,
    medio_pago VARCHAR(20) NOT NULL,
    motivo VARCHAR(255) NULL,
    fecha_movimiento DATETIME(6) NOT NULL,
    fecha_creacion DATETIME(6) NOT NULL,
    fecha_actualizacion DATETIME(6) NOT NULL,
    creado_por VARCHAR(120) NOT NULL,
    actualizado_por VARCHAR(120) NOT NULL,
    CONSTRAINT pk_pagos PRIMARY KEY (id),
    CONSTRAINT fk_pago_turno FOREIGN KEY (turno_id) REFERENCES turnos (id),
    CONSTRAINT fk_pago_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id),
    CONSTRAINT fk_pago_alias_pago FOREIGN KEY (alias_pago_id) REFERENCES alias_pago (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_pago_turno ON pagos (turno_id);
CREATE INDEX idx_pago_fecha ON pagos (fecha_movimiento);
