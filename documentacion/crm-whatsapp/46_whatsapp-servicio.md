# WhatsAppConfigService

El servicio centraliza la lógica de configuración, validación y preparación de operaciones de WhatsApp.

Separa la interfaz JavaFX de los DAO y evita que los controladores ejecuten consultas directamente.

Las credenciales se leen mediante la configuración segura existente y no se escriben en el código.

