ALTER TABLE canchas
    ADD COLUMN costo_iluminacion DECIMAL(10, 2) NOT NULL DEFAULT 0.00 AFTER iluminacion;

ALTER TABLE turnos
    ADD COLUMN con_iluminacion BIT(1) NOT NULL DEFAULT b'0' AFTER duracion_minutos,
    ADD COLUMN monto_iluminacion DECIMAL(10, 2) NOT NULL DEFAULT 0.00 AFTER precio_lista;
