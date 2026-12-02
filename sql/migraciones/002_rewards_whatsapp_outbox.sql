-- SAN ANTONIO REWARDS - Transactional Outbox para WhatsApp.
-- Ejecutar una sola vez con una cuenta administradora; no ejecutar automáticamente desde Java.
-- Verificar primero que 001_san_antonio_rewards_qr.sql y crm_historial_rango existan.

ALTER TABLE crm_perfil
    ADD COLUMN consentimiento_whatsapp TINYINT(1) NOT NULL DEFAULT 0,
    ADD COLUMN fecha_consentimiento_whatsapp DATETIME NULL,
    ADD COLUMN fecha_revocacion_whatsapp DATETIME NULL;

CREATE TABLE IF NOT EXISTS crm_notificacion (
    id_notificacion BIGINT NOT NULL AUTO_INCREMENT,
    id_evento VARCHAR(140) NOT NULL,
    id_huesped INT NOT NULL,
    id_historial_rango BIGINT NULL,
    tipo_evento VARCHAR(50) NOT NULL,
    canal ENUM('WHATSAPP','EMAIL') NOT NULL,
    estado ENUM('PENDIENTE','PROCESANDO','ACEPTADA','ENTREGADA','ERROR_TEMPORAL','ERROR_PERMANENTE','RESULTADO_INCIERTO','CANCELADA') NOT NULL DEFAULT 'PENDIENTE',
    payload_json JSON NOT NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_programada DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_procesamiento DATETIME NULL,
    fecha_envio DATETIME NULL,
    fecha_entrega DATETIME NULL,
    intentos INT NOT NULL DEFAULT 0,
    proximo_intento DATETIME NULL,
    identificador_proveedor VARCHAR(180) NULL,
    ultimo_error_sanitizado VARCHAR(500) NULL,
    identificador_procesamiento VARCHAR(100) NULL,
    vencimiento_bloqueo DATETIME NULL,
    idempotency_key VARCHAR(180) NOT NULL,
    PRIMARY KEY (id_notificacion),
    UNIQUE KEY uq_crm_notificacion_evento_canal (id_evento, canal),
    UNIQUE KEY uq_crm_notificacion_idempotencia (idempotency_key),
    KEY idx_crm_notificacion_pendientes (canal, estado, fecha_programada, proximo_intento),
    KEY idx_crm_notificacion_proveedor (identificador_proveedor),
    CONSTRAINT fk_crm_notificacion_huesped FOREIGN KEY (id_huesped) REFERENCES huesped(id_huesped),
    CONSTRAINT fk_crm_notificacion_historial FOREIGN KEY (id_historial_rango) REFERENCES crm_historial_rango(id_historial)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- n8n_rewards debe crearse fuera de esta migración, con TLS y permisos mínimos.
-- No otorgar INSERT/UPDATE sobre puntos, reservas, pagos, usuarios ni beneficios.
