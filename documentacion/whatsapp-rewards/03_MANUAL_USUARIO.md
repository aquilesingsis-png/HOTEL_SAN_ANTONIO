# Manual de usuario

En WhatsApp Rewards, el administrador trabaja con cuatro pestañas:

- **Resumen:** muestra enviados, entregados, pendientes y no entregados desde la outbox real, además del estado de la automatización de ascensos y la actividad reciente.
- **Configuración:** permite revisar nombre comercial, número remitente, modo, plantillas e intervalo. La sección avanzada contiene los identificadores técnicos; los tokens siguen gestionados en n8n.
- **Historial:** permite buscar por cliente, estado y fechas. La vista es de consulta y no reenvía mensajes.
- **Pruebas:** administra destinatarios autorizados y ejecuta verificaciones reales de la cuenta, la base de datos y el servicio local de n8n.

El modo PRODUCCIÓN permanece protegido y no debe activarse durante las pruebas. El consentimiento WhatsApp se gestiona en el perfil del huésped y es independiente de la afiliación Rewards.

El recepcionista no envía mensajes manualmente: al confirmar puntos que producen un ascenso, la aplicación deja el evento en cola. El diagnóstico local consulta `http://127.0.0.1:5678/healthz`; un webhook de Meta solo puede declararse operativo cuando existe una URL HTTPS pública autorizada.

En modo **PRUEBA**, el administrador registra el número, comprueba su autorización en Meta y pulsa una sola vez **Confirmar autorización Meta**. La aplicación guarda `AUTORIZADO`, `fecha_verificacion` y el usuario responsable. La confirmación no se repite por cada ascenso.

El botón **Enviar mensaje de prueba** requiere seleccionar un destinatario activo y autorizado, una configuración PRUEBA con `hello_world`/`en_US`, consentimiento WhatsApp vigente y un huésped vinculado al número. Encola un único evento para el workflow existente; no activa toda la automatización ni almacena tokens.

En modo **PRODUCCION**, no se usan destinatarios de prueba: n8n procesa dinámicamente huéspedes elegibles, consentimiento, categoría, número y plantilla aprobada. No se requiere confirmación manual por huésped ni ejecución de PowerShell.

