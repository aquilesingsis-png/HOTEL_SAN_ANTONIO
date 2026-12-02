-- Configuración administrable de WhatsApp Rewards. No contiene tokens.
CREATE TABLE IF NOT EXISTS crm_config_whatsapp (
    id_configuracion INT NOT NULL,
    activo TINYINT(1) NOT NULL DEFAULT 0,
    modo ENUM('PRUEBA','PRODUCCION') NOT NULL DEFAULT 'PRUEBA',
    nombre_comercial VARCHAR(120) NOT NULL DEFAULT 'Hotel San Antonio',
    version_graph VARCHAR(20) NOT NULL DEFAULT 'v25.0',
    numero_remitente VARCHAR(30) NULL,
    phone_number_id VARCHAR(80) NULL,
    waba_id VARCHAR(80) NULL,
    plantilla_prueba VARCHAR(100) NOT NULL DEFAULT 'hello_world',
    idioma_prueba VARCHAR(10) NOT NULL DEFAULT 'en_US',
    plantilla_ascenso VARCHAR(100) NOT NULL DEFAULT 'ascenso_categoria_rewards',
    idioma_ascenso VARCHAR(10) NOT NULL DEFAULT 'es',
    referencia_credencial_n8n VARCHAR(120) NOT NULL DEFAULT 'WHATSAPP_META_BEARER',
    estado_credencial VARCHAR(30) NOT NULL DEFAULT 'NO_VERIFICADA',
    intervalo_minutos INT NOT NULL DEFAULT 1,
    max_intentos INT NOT NULL DEFAULT 3,
    fecha_corte_produccion DATETIME NULL,
    id_usuario_actualizacion INT NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_configuracion),
    CONSTRAINT fk_crm_config_whatsapp_usuario FOREIGN KEY (id_usuario_actualizacion) REFERENCES usuario(id_usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
INSERT INTO crm_config_whatsapp(id_configuracion,modo,activo,plantilla_prueba,idioma_prueba,plantilla_ascenso,idioma_ascenso) VALUES(1,'PRUEBA',0,'hello_world','en_US','ascenso_categoria_rewards','es') ON DUPLICATE KEY UPDATE id_configuracion=id_configuracion;
CREATE TABLE IF NOT EXISTS crm_whatsapp_numeros_prueba (
    id_numero BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(120) NOT NULL,
    telefono_normalizado VARCHAR(20) NOT NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    estado_verificacion ENUM('PENDIENTE','AUTORIZADO','RECHAZADO') NOT NULL DEFAULT 'PENDIENTE',
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_verificacion DATETIME NULL,
    id_usuario_responsable INT NULL,
    PRIMARY KEY(id_numero), UNIQUE KEY uq_crm_whatsapp_prueba_telefono(telefono_normalizado),
    CONSTRAINT fk_crm_whatsapp_prueba_usuario FOREIGN KEY(id_usuario_responsable) REFERENCES usuario(id_usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
