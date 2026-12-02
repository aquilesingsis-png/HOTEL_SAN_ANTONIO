# SAN ANTONIO REWARDS - WhatsApp Automático

El workflow `rewards_whatsapp.json` implementa una Transactional Outbox para el evento `ASCENSO_CATEGORIA`.

## Estado

- El JSON se entrega inactivo (`active: false`).
- No contiene tokens, contraseñas, Phone Number ID ni datos reales.
- Usa las credenciales de n8n `n8n_rewards_mysql` y `WHATSAPP_META_BEARER` como referencias.
- El nodo de Meta marca `ACEPTADA` solo cuando recibe un identificador de mensaje.
- La confirmación `ENTREGADA` se actualiza mediante el webhook de estados.
- Los resultados inciertos no se reenvían automáticamente.

## Importación

1. Aplicar primero `sql/migraciones/002_rewards_whatsapp_outbox.sql` con autorización y respaldo.
2. En n8n, importar `rewards_whatsapp.json` desde **Workflows > Import from File**.
3. Crear la credencial MySQL `n8n_rewards_mysql` con un usuario restringido y TLS.
4. Crear la credencial `WHATSAPP_META_BEARER` con el token en el gestor de credenciales de n8n.
5. Definir `WHATSAPP_PHONE_NUMBER_ID` como variable segura de n8n y reemplazar `vXX.X` por la versión vigente de Graph API aprobada en la cuenta.
6. Configurar la plantilla `ascenso_categoria_rewards` y esperar la aprobación de Meta.
7. Configurar el webhook de estados de Meta apuntando a `/webhook/rewards-whatsapp-status`.
8. Ejecutar pruebas con un huésped de prueba que tenga teléfono, afiliación activa y consentimiento WhatsApp explícito.
9. Activar el workflow solo después de revisar la primera ejecución.

## Permisos mínimos de base de datos

La cuenta referencial `n8n_rewards` debe poder leer `huesped`, `crm_perfil`, `crm_nivel`, `crm_beneficio` y `crm_notificacion`, y actualizar únicamente el estado, bloqueo, intentos, fechas y resultado de `crm_notificacion`. No debe tener permisos sobre puntos, reservas, pagos, ventas, usuarios ni beneficios.

La creación de la cuenta y sus permisos se debe realizar manualmente en el entorno correspondiente; no se incluye una contraseña en el repositorio.
