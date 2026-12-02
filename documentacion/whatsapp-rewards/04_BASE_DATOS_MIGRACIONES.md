# Base de datos y migraciones

- 001: infraestructura Rewards existente.
- 002_rewards_whatsapp_outbox.sql: consentimiento, historial/outbox de notificaciones y estados.
- 003_whatsapp_configuracion.sql: configuración singleton y destinatarios de prueba.

Antes de aplicar una migración en Aiven: comprobar tablas, índices, claves foráneas, versión MySQL y respaldo. No ejecutar con root o avnadmin desde n8n.

