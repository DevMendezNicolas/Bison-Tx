ALTER TABLE usuarios
    ADD COLUMN apellido VARCHAR(100) NOT NULL DEFAULT '' AFTER nombre,
    ADD COLUMN telefono VARCHAR(30) NULL AFTER documento,
    ADD COLUMN debe_cambiar_password BIT(1) NOT NULL DEFAULT b'0' AFTER activo,
    ADD COLUMN ultimo_acceso DATETIME(6) NULL AFTER token_version;

CREATE TABLE tokens_recuperacion_password (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    tipo VARCHAR(25) NOT NULL,
    expira_en DATETIME(6) NOT NULL,
    usado_en DATETIME(6) NULL,
    creado_por_usuario_id BIGINT NULL,
    fecha_creacion DATETIME(6) NOT NULL,
    fecha_actualizacion DATETIME(6) NOT NULL,
    creado_por VARCHAR(120) NOT NULL,
    actualizado_por VARCHAR(120) NOT NULL,
    CONSTRAINT pk_tokens_recuperacion_password PRIMARY KEY (id),
    CONSTRAINT uk_token_reset_hash UNIQUE (token_hash),
    CONSTRAINT fk_token_reset_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id),
    CONSTRAINT fk_token_reset_creado_por FOREIGN KEY (creado_por_usuario_id) REFERENCES usuarios (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_token_reset_usuario_estado ON tokens_recuperacion_password (usuario_id, usado_en, expira_en);

CREATE TABLE configuracion_complejo (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(120) NOT NULL,
    razon_social VARCHAR(150) NULL,
    cuit VARCHAR(20) NULL,
    direccion VARCHAR(200) NOT NULL,
    telefono VARCHAR(30) NOT NULL,
    email_contacto VARCHAR(120) NULL,
    logo_ruta VARCHAR(255) NULL,
    porcentaje_sena_sugerido DECIMAL(5, 2) NOT NULL DEFAULT 30.00,
    tolerancia_no_show_minutos INT NOT NULL DEFAULT 15,
    horas_anticipacion_cancelacion INT NOT NULL DEFAULT 24,
    politicas_cancelacion TEXT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    fecha_creacion DATETIME(6) NOT NULL,
    fecha_actualizacion DATETIME(6) NOT NULL,
    creado_por VARCHAR(120) NOT NULL,
    actualizado_por VARCHAR(120) NOT NULL,
    CONSTRAINT pk_configuracion_complejo PRIMARY KEY (id),
    CONSTRAINT uk_complejo_cuit UNIQUE (cuit)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE alias_pago (
    id BIGINT NOT NULL AUTO_INCREMENT,
    complejo_id BIGINT NOT NULL,
    alias VARCHAR(80) NOT NULL,
    cbu_cvu VARCHAR(22) NULL,
    titular VARCHAR(120) NOT NULL,
    banco_billetera VARCHAR(80) NOT NULL,
    es_principal BIT(1) NOT NULL DEFAULT b'0',
    activo BIT(1) NOT NULL DEFAULT b'1',
    version BIGINT NOT NULL DEFAULT 0,
    fecha_creacion DATETIME(6) NOT NULL,
    fecha_actualizacion DATETIME(6) NOT NULL,
    creado_por VARCHAR(120) NOT NULL,
    actualizado_por VARCHAR(120) NOT NULL,
    CONSTRAINT pk_alias_pago PRIMARY KEY (id),
    CONSTRAINT uk_alias_pago_alias UNIQUE (alias),
    CONSTRAINT uk_alias_pago_cbu UNIQUE (cbu_cvu),
    CONSTRAINT fk_alias_pago_complejo FOREIGN KEY (complejo_id) REFERENCES configuracion_complejo (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_alias_pago_complejo_activo ON alias_pago (complejo_id, activo);
