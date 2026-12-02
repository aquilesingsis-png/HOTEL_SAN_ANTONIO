# Instalación y configuración

1. Verificar Java, la configuración externa DPAPI y la conexión TLS a MySQL.
2. Aplicar las migraciones versionadas en orden, después de respaldar estructuras.
3. Crear en n8n las credenciales n8n_rewards_mysql y WHATSAPP_META_BEARER sin escribir secretos en archivos.
4. Importar automatizacion/n8n/rewards_whatsapp_final.json.
5. Configurar el nodo MySQL con la credencial restringida.
6. Configurar el nodo HTTP con la credencial Bearer de Meta.
7. Mantener modo PRUEBA hasta validar destinatarios, consentimiento y plantilla.

