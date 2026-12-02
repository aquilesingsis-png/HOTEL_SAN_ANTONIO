# Alcance de los archivos

Cada controlador coordina una pantalla; cada servicio aplica reglas; cada DAO accede a datos; cada FXML define una vista.

Los modelos representan información del hotel y no deben contener credenciales.

Esta separación permite mantener CRM y WhatsApp sin romper reservas, ventas, caja ni inventario.

