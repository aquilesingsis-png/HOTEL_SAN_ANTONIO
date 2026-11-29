-- CRM Hotelero y Fidelizacion. Migracion incremental y no destructiva.
-- Ejecutar despues de seleccionar la base hotel_san_antonio.
CREATE TABLE IF NOT EXISTS crm_perfil (
    id_perfil INT AUTO_INCREMENT PRIMARY KEY,
    id_huesped INT NOT NULL,
    estado_participacion ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO',
    canal_contacto VARCHAR(30) NULL,
    consentimiento_comercial BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_consentimiento DATETIME NULL,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uq_crm_perfil_huesped (id_huesped),
    KEY idx_crm_perfil_estado (estado_participacion),
    CONSTRAINT fk_crm_perfil_huesped FOREIGN KEY (id_huesped) REFERENCES huesped(id_huesped)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS crm_preferencia (
    id_preferencia INT AUTO_INCREMENT PRIMARY KEY,
    id_huesped INT NOT NULL,
    tipo VARCHAR(40) NOT NULL,
    valor VARCHAR(150) NOT NULL,
    observaciones VARCHAR(300) NULL,
    estado ENUM('ACTIVA','INACTIVA') NOT NULL DEFAULT 'ACTIVA',
    id_usuario INT NOT NULL,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_crm_pref_huesped (id_huesped, estado),
    CONSTRAINT fk_crm_pref_huesped FOREIGN KEY (id_huesped) REFERENCES huesped(id_huesped),
    CONSTRAINT fk_crm_pref_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS crm_seguimiento (
    id_seguimiento INT AUTO_INCREMENT PRIMARY KEY,
    id_huesped INT NOT NULL,
    tipo VARCHAR(40) NOT NULL,
    canal VARCHAR(30) NOT NULL,
    descripcion VARCHAR(500) NOT NULL,
    resultado VARCHAR(300) NULL,
    proxima_fecha DATE NULL,
    estado ENUM('ABIERTO','CERRADO','PENDIENTE') NOT NULL DEFAULT 'ABIERTO',
    id_usuario INT NOT NULL,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_crm_seg_huesped (id_huesped, fecha_registro),
    KEY idx_crm_seg_proxima (proxima_fecha, estado),
    CONSTRAINT fk_crm_seg_huesped FOREIGN KEY (id_huesped) REFERENCES huesped(id_huesped),
    CONSTRAINT fk_crm_seg_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS crm_nivel (
    id_nivel INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(40) NOT NULL,
    descripcion VARCHAR(300) NULL,
    orden_nivel SMALLINT NOT NULL,
    estadias_minimas INT NOT NULL DEFAULT 0,
    puntos_minimos INT NOT NULL DEFAULT 0,
    condiciones VARCHAR(500) NULL,
    color_visual VARCHAR(20) NOT NULL DEFAULT '#A87425',
    estado ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO',
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_crm_nivel_nombre (nombre),
    UNIQUE KEY uq_crm_nivel_orden (orden_nivel),
    CONSTRAINT chk_crm_nivel_minimos CHECK (estadias_minimas >= 0 AND puntos_minimos >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS crm_regla_fidelizacion (
    id_regla INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    descripcion VARCHAR(300) NULL,
    importe_por_punto DECIMAL(10,2) NOT NULL,
    condiciones VARCHAR(500) NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NULL,
    estado ENUM('ACTIVA','INACTIVA') NOT NULL DEFAULT 'ACTIVA',
    id_usuario INT NOT NULL,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_crm_regla_vigencia (estado, fecha_inicio, fecha_fin),
    CONSTRAINT fk_crm_regla_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario),
    CONSTRAINT chk_crm_regla_importe CHECK (importe_por_punto > 0),
    CONSTRAINT chk_crm_regla_fechas CHECK (fecha_fin IS NULL OR fecha_fin >= fecha_inicio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS crm_movimiento_puntos (
    id_movimiento BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_huesped INT NOT NULL,
    id_reserva INT NULL,
    id_regla INT NULL,
    tipo_movimiento ENUM('ACUMULACION','CANJE','AJUSTE','REVERSO','VENCIMIENTO') NOT NULL,
    puntos INT NOT NULL,
    referencia_unica VARCHAR(120) NULL,
    descripcion VARCHAR(500) NOT NULL,
    id_usuario INT NULL,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_crm_mov_referencia (referencia_unica),
    KEY idx_crm_mov_huesped_fecha (id_huesped, fecha_registro),
    KEY idx_crm_mov_reserva (id_reserva),
    CONSTRAINT fk_crm_mov_huesped FOREIGN KEY (id_huesped) REFERENCES huesped(id_huesped),
    CONSTRAINT fk_crm_mov_reserva FOREIGN KEY (id_reserva) REFERENCES reserva(id_reserva),
    CONSTRAINT fk_crm_mov_regla FOREIGN KEY (id_regla) REFERENCES crm_regla_fidelizacion(id_regla),
    CONSTRAINT fk_crm_mov_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario),
    CONSTRAINT chk_crm_mov_puntos CHECK (puntos <> 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS crm_beneficio (
    id_beneficio INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(500) NULL,
    tipo_beneficio VARCHAR(40) NOT NULL,
    id_nivel INT NULL,
    puntos_requeridos INT NOT NULL DEFAULT 0,
    valor DECIMAL(10,2) NULL,
    condiciones VARCHAR(500) NULL,
    fecha_inicio DATE NOT NULL,
    fecha_vencimiento DATE NULL,
    estado ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO',
    KEY idx_crm_beneficio_vigencia (estado, fecha_inicio, fecha_vencimiento),
    CONSTRAINT fk_crm_beneficio_nivel FOREIGN KEY (id_nivel) REFERENCES crm_nivel(id_nivel),
    CONSTRAINT chk_crm_beneficio_puntos CHECK (puntos_requeridos >= 0),
    CONSTRAINT chk_crm_beneficio_fechas CHECK (fecha_vencimiento IS NULL OR fecha_vencimiento >= fecha_inicio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS crm_beneficio_cliente (
    id_asignacion BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_huesped INT NOT NULL,
    id_beneficio INT NOT NULL,
    id_reserva INT NULL,
    puntos_utilizados INT NOT NULL DEFAULT 0,
    estado ENUM('DISPONIBLE','UTILIZADO','VENCIDO','ANULADO') NOT NULL DEFAULT 'DISPONIBLE',
    fecha_asignacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_utilizacion DATETIME NULL,
    fecha_vencimiento DATE NULL,
    id_usuario INT NOT NULL,
    motivo VARCHAR(300) NULL,
    observaciones VARCHAR(500) NULL,
    KEY idx_crm_beneficio_cliente (id_huesped, estado),
    CONSTRAINT fk_crm_bc_huesped FOREIGN KEY (id_huesped) REFERENCES huesped(id_huesped),
    CONSTRAINT fk_crm_bc_beneficio FOREIGN KEY (id_beneficio) REFERENCES crm_beneficio(id_beneficio),
    CONSTRAINT fk_crm_bc_reserva FOREIGN KEY (id_reserva) REFERENCES reserva(id_reserva),
    CONSTRAINT fk_crm_bc_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario),
    CONSTRAINT chk_crm_bc_puntos CHECK (puntos_utilizados >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO crm_nivel (nombre, descripcion, orden_nivel, estadias_minimas, puntos_minimos, color_visual)
VALUES
 ('Bronce', 'Nivel inicial desde la primera estadía completada.', 1, 1, 0, '#A87425'),
 ('Plata', 'Cliente frecuente.', 2, 5, 0, '#8A8A8A'),
 ('Oro', 'Cliente de alta recurrencia.', 3, 10, 0, '#B8862D'),
 ('Platino', 'Cliente preferente.', 4, 20, 0, '#5A6B7A')
ON DUPLICATE KEY UPDATE descripcion = VALUES(descripcion), estadias_minimas = VALUES(estadias_minimas), color_visual = VALUES(color_visual);

INSERT INTO crm_regla_fidelizacion (nombre, descripcion, importe_por_punto, fecha_inicio, estado, id_usuario)
SELECT 'Estadía hotel', 'Un punto por cada sol pagado en alojamiento.', 1.00, CURRENT_DATE, 'ACTIVA', MIN(id_usuario)
FROM usuario WHERE NOT EXISTS (SELECT 1 FROM crm_regla_fidelizacion WHERE nombre='Estadía hotel');
INSERT INTO crm_regla_fidelizacion (nombre, descripcion, importe_por_punto, fecha_inicio, estado, id_usuario)
SELECT 'Consumo tienda', 'Puntos por consumos adicionales del huésped.', 2.00, CURRENT_DATE, 'ACTIVA', MIN(id_usuario)
FROM usuario WHERE NOT EXISTS (SELECT 1 FROM crm_regla_fidelizacion WHERE nombre='Consumo tienda');

INSERT INTO crm_beneficio (nombre, descripcion, tipo_beneficio, id_nivel, puntos_requeridos, fecha_inicio, estado)
SELECT 'Bebida de cortesía','Una bebida sin costo durante la estadía.','CORTESIA',id_nivel,100,CURRENT_DATE,'ACTIVO' FROM crm_nivel n
WHERE n.nombre='Bronce' AND NOT EXISTS (SELECT 1 FROM crm_beneficio WHERE nombre='Bebida de cortesía');
INSERT INTO crm_beneficio (nombre, descripcion, tipo_beneficio, id_nivel, puntos_requeridos, fecha_inicio, estado)
SELECT 'Descuento 10%','Descuento en una reserva futura.','DESCUENTO',id_nivel,250,CURRENT_DATE,'ACTIVO' FROM crm_nivel n
WHERE n.nombre='Plata' AND NOT EXISTS (SELECT 1 FROM crm_beneficio WHERE nombre='Descuento 10%');
INSERT INTO crm_beneficio (nombre, descripcion, tipo_beneficio, id_nivel, puntos_requeridos, fecha_inicio, estado)
SELECT 'Check-in preferente','Atención prioritaria en recepción.','SERVICIO',id_nivel,500,CURRENT_DATE,'ACTIVO' FROM crm_nivel n
WHERE n.nombre='Oro' AND NOT EXISTS (SELECT 1 FROM crm_beneficio WHERE nombre='Check-in preferente');
INSERT INTO crm_beneficio (nombre, descripcion, tipo_beneficio, id_nivel, puntos_requeridos, fecha_inicio, estado)
SELECT 'Noche especial','Beneficio exclusivo para clientes Platino.','ESTADIA',id_nivel,900,CURRENT_DATE,'ACTIVO' FROM crm_nivel n
WHERE n.nombre='Platino' AND NOT EXISTS (SELECT 1 FROM crm_beneficio WHERE nombre='Noche especial');
