# Arquitectura de la integración

La solución conecta el CRM del hotel con el servicio de configuración de WhatsApp y el workflow de n8n.
JavaFX administra la configuración y consulta los resultados registrados.
n8n coordina la reclamación, validación, envío y actualización del estado.
La arquitectura conserva separadas las responsabilidades de interfaz, servicio, base de datos y automatización.

