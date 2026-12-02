# Pruebas y resultados

Resultados locales conocidos:

- Compilación Maven: aprobada en la última ejecución.
- Suite Maven existente: 48 pruebas aprobadas en la última ejecución registrada.
- JSON de workflow: debe validarse con ConvertFrom-Json antes de importarlo.
- n8n local: /healthz respondió HTTP 200 en la verificación local.

Pendiente: validar migración 003, importación del JSON final, webhook público y una prueba real solo con destinatarios autorizados.

# Verificación de despliegue — 2026-12-01

## Resultados comprobados

- Conexión TLS de la aplicación a Aiven: aprobada. Base `hotel_san_antonio`, MySQL 8.4.11, usuario de aplicación sin secretos en esta documentación.
- Estructuras requeridas visibles desde la conexión de la aplicación: `crm_config_whatsapp`, `crm_whatsapp_numeros_prueba`, `crm_notificacion`, `crm_perfil` y `crm_historial_rango`.
- Estado inicial de integración: PRUEBA e inactiva, según autorización operativa.
- Maven `verify`: BUILD SUCCESS.
- JUnit: 48 pruebas, 0 fallos, 0 errores, 0 omitidas.
- JaCoCo: informe generado; bundle analizado: 273 clases.
- Las notificaciones ficticias 1 y 2 no fueron reenviadas.
- Workflow definitivo publicado y único Rewards activo según `n8n list:workflow --active=true`.
- Configuración Aiven actualizada sin token: Phone Number ID, WABA ID, Graph API v25.0 y plantilla de prueba `hello_world`; se mantuvo `activo=0`, `modo=PRUEBA`.

## Pendientes externos verificados

- La publicación del workflow definitivo está comprobada por CLI; la prueba real Meta requiere un destinatario autorizado y no se ejecutó automáticamente para evitar comunicación no confirmada.
- El estado de aprobación de `ascenso_categoria_rewards` no pudo consultarse sin exponer el token; por eso PRUEBA usa `hello_world`.
- El webhook de entrega requiere una URL HTTPS pública autorizada; la parte local queda documentada, pero no se declara entrega efectiva sin callback de Meta.
- El instalador EXE no se generó: `jpackage` rechazó los directorios de destino de imagen por permisos de escritura. No se eliminó el logo ni se desactivó antivirus.
