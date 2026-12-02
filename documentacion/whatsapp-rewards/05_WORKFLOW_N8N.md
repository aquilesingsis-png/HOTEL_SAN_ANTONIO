# Workflow n8n

Archivo: automatizacion/n8n/rewards_whatsapp_final.json.

Nodos: disparador por minuto, generación de claim, reclamación atómica, carga de trabajos, validación/preparación, autorización, cancelación, envío Cloud API, clasificación, registro, webhook, interpretación de estados y actualización de entrega.

El workflow consulta configuración y destinatarios desde MySQL, no contiene ID de huésped ni teléfono fijo. En PRUEBA exige consentimiento y destinatario autorizado; en PRODUCCIÓN exige consentimiento y configuración activa.

ACEPTADA y ENTREGADA no significan lo mismo: el primero confirma aceptación del proveedor y el segundo un estado recibido por webhook.

# Verificación final del workflow — 2026-12-01

- n8n CLI: 2.48.4.
- Workflow definitivo: `7PrtSOGpK4JL5vXs`, proyecto personal `GirNwcklYJSE6DRf`.
- Estado: publicado/activo en n8n; la aplicación mantiene `crm_config_whatsapp.activo=0`, por lo que no se autorizan envíos.
- Credencial MySQL validada en el export: `n8n_rewards_mysql` / ID `FT54AkWj3TRvUSOZ`.
- Credencial Meta validada en el export: `WHATSAPP_META_BEARER` / ID `SjkOQj3ZvmK0wUqe`.
- Los workflows `qgMN6wbpF4SlYGOW` y `HSA26AUTOCRM0001` fueron respaldados y despublicados individualmente.
- El export final no contiene secretos descifrados ni referencias `REEMPLAZAR`.
- Las cinco consultas de escritura usan parámetros MySQL `$1..$n` mediante `queryReplacement`.
- n8n responde en `http://localhost:5678` y el disparador está configurado cada minuto.

La entrega efectiva de Meta sigue dependiendo de un destinatario autorizado, consentimiento vigente y una ejecución de prueba controlada. `ACEPTADA` no se interpreta como `ENTREGADA`.
