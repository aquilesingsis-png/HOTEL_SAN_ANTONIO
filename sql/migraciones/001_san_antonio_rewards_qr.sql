-- SAN ANTONIO REWARDS: credenciales QR y trazabilidad de tarjeta.
-- Ejecutar únicamente después de revisar el esquema real de la instalación.
-- Este script no modifica puntos, rangos ni beneficios existentes.

-- Conserva el histórico como saldo canjeable y permite separar los nuevos
-- movimientos que determinan categoría. Ejecutar una sola vez por instalación.
ALTER TABLE crm_movimiento_puntos
    ADD COLUMN tipo_saldo ENUM('CATEGORIA','CANJEABLE') NOT NULL DEFAULT 'CANJEABLE'
    AFTER tipo_movimiento;

ALTER TABLE crm_movimiento_puntos
    ADD KEY idx_crm_mov_huesped_saldo (id_huesped, tipo_saldo, fecha_registro);

CREATE TABLE IF NOT EXISTS crm_credencial_qr (
    id_credencial BIGINT NOT NULL AUTO_INCREMENT,
    id_huesped INT NOT NULL,
    hash_token CHAR(64) NOT NULL,
    estado ENUM('ACTIVA','REVOCADA','REEMPLAZADA') NOT NULL DEFAULT 'ACTIVA',
    fecha_emision DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_revocacion DATETIME NULL,
    motivo_revocacion VARCHAR(300) NULL,
    id_usuario_emision INT NOT NULL,
    ultima_utilizacion DATETIME NULL,
    id_huesped_activo INT GENERATED ALWAYS AS
        (CASE WHEN estado = 'ACTIVA' THEN id_huesped ELSE NULL END) STORED,
    PRIMARY KEY (id_credencial),
    UNIQUE KEY uq_crm_qr_hash (hash_token),
    UNIQUE KEY uq_crm_qr_huesped_activo (id_huesped_activo),
    KEY idx_crm_qr_huesped_estado (id_huesped, estado),
    CONSTRAINT fk_crm_qr_huesped FOREIGN KEY (id_huesped) REFERENCES huesped (id_huesped),
    CONSTRAINT fk_crm_qr_usuario FOREIGN KEY (id_usuario_emision) REFERENCES usuario (id_usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS crm_historial_rango (
    id_historial BIGINT NOT NULL AUTO_INCREMENT,
    id_huesped INT NOT NULL,
    id_nivel_anterior INT NULL,
    id_nivel_nuevo INT NOT NULL,
    puntos_categoria INT NOT NULL DEFAULT 0,
    estadias_consideradas INT NOT NULL DEFAULT 0,
    fecha_cambio DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    referencia VARCHAR(120) NULL,
    motivo VARCHAR(300) NULL,
    id_usuario INT NULL,
    PRIMARY KEY (id_historial),
    UNIQUE KEY uq_crm_historial_rango_referencia (referencia),
    KEY idx_crm_historial_rango_huesped_fecha (id_huesped, fecha_cambio),
    CONSTRAINT fk_crm_historial_huesped FOREIGN KEY (id_huesped) REFERENCES huesped (id_huesped),
    CONSTRAINT fk_crm_historial_anterior FOREIGN KEY (id_nivel_anterior) REFERENCES crm_nivel (id_nivel),
    CONSTRAINT fk_crm_historial_nuevo FOREIGN KEY (id_nivel_nuevo) REFERENCES crm_nivel (id_nivel),
    CONSTRAINT fk_crm_historial_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
