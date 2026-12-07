CREATE TABLE deportes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(80) NOT NULL,
    descripcion VARCHAR(255) NULL,
    imagen_ruta VARCHAR(255) NULL,
    activo BIT(1) NOT NULL DEFAULT b'1',
    version BIGINT NOT NULL DEFAULT 0,
    fecha_creacion DATETIME(6) NOT NULL,
    fecha_actualizacion DATETIME(6) NOT NULL,
    creado_por VARCHAR(120) NOT NULL,
    actualizado_por VARCHAR(120) NOT NULL,
    CONSTRAINT pk_deportes PRIMARY KEY (id),
    CONSTRAINT uk_deporte_nombre UNIQUE (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_deporte_activo ON deportes (activo);

CREATE TABLE canchas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    tipo_superficie VARCHAR(30) NOT NULL,
    techada BIT(1) NOT NULL DEFAULT b'0',
    iluminacion BIT(1) NOT NULL DEFAULT b'0',
    observaciones TEXT NULL,
    imagen_ruta VARCHAR(255) NULL,
    activo BIT(1) NOT NULL DEFAULT b'1',
    version BIGINT NOT NULL DEFAULT 0,
    fecha_creacion DATETIME(6) NOT NULL,
    fecha_actualizacion DATETIME(6) NOT NULL,
    creado_por VARCHAR(120) NOT NULL,
    actualizado_por VARCHAR(120) NOT NULL,
    CONSTRAINT pk_canchas PRIMARY KEY (id),
    CONSTRAINT uk_cancha_nombre UNIQUE (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_cancha_activo ON canchas (activo);

CREATE TABLE cancha_deporte (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cancha_id BIGINT NOT NULL,
    deporte_id BIGINT NOT NULL,
    duracion_turno_minutos INT NOT NULL,
    precio_turno DECIMAL(10, 2) NOT NULL,
    activo BIT(1) NOT NULL DEFAULT b'1',
    version BIGINT NOT NULL DEFAULT 0,
    fecha_creacion DATETIME(6) NOT NULL,
    fecha_actualizacion DATETIME(6) NOT NULL,
    creado_por VARCHAR(120) NOT NULL,
    actualizado_por VARCHAR(120) NOT NULL,
    CONSTRAINT pk_cancha_deporte PRIMARY KEY (id),
    CONSTRAINT uk_cancha_deporte UNIQUE (cancha_id, deporte_id),
    CONSTRAINT fk_cancha_deporte_cancha FOREIGN KEY (cancha_id) REFERENCES canchas (id),
    CONSTRAINT fk_cancha_deporte_deporte FOREIGN KEY (deporte_id) REFERENCES deportes (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_cancha_deporte_activo ON cancha_deporte (cancha_id, activo);

CREATE TABLE horarios_cancha (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cancha_id BIGINT NOT NULL,
    dia_semana VARCHAR(15) NOT NULL,
    cerrado BIT(1) NOT NULL DEFAULT b'0',
    hora_apertura TIME NULL,
    hora_cierre TIME NULL,
    fecha_creacion DATETIME(6) NOT NULL,
    fecha_actualizacion DATETIME(6) NOT NULL,
    creado_por VARCHAR(120) NOT NULL,
    actualizado_por VARCHAR(120) NOT NULL,
    CONSTRAINT pk_horarios_cancha PRIMARY KEY (id),
    CONSTRAINT uk_horario_cancha_dia UNIQUE (cancha_id, dia_semana),
    CONSTRAINT fk_horario_cancha_cancha FOREIGN KEY (cancha_id) REFERENCES canchas (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
