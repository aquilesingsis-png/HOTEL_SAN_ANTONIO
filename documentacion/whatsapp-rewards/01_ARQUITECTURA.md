# Arquitectura

FidelizacionDAO confirma movimientos y delega el registro idempotente del ascenso en NotificacionCRMDAO. La notificación se persiste en crm_notificacion; n8n no modifica puntos, pagos, reservas ni categorías.

Componentes Java reutilizados:

- NotificacionCRMDAO y NotificacionCRMService: outbox y consulta administrativa.
- WhatsAppConfigDAO y WhatsAppConfigService: configuración singleton y destinatarios.
- WhatsAppConfigController y whatsapp_config.fxml: administración gráfica.
- FidelizacionDAO: punto transaccional de acreditación.

El envío externo es desacoplado. Si n8n o Meta no están disponibles, el evento permanece pendiente o reintentable.

