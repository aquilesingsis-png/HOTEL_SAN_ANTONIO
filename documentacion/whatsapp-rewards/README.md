# WhatsApp Rewards

Documentación de la integración San Antonio Rewards con n8n y WhatsApp Business Cloud.

## Estado

- El workflow definitivo local es automatizacion/n8n/rewards_whatsapp_final.json.
- El diseño usa Transactional Outbox: Java registra el ascenso y n8n procesa la notificación.
- La configuración de producción permanece bloqueada en JavaFX.
- La aplicación no contiene tokens ni contraseñas.

## Flujo

~~~mermaid
flowchart LR
 A[Pago confirmado] --> B[Categoría recalculada]
 B --> C[crm_notificacion]
 C --> D[n8n cada minuto]
 D --> E[Validación de consentimiento]
 E --> F[WhatsApp Cloud API]
 F --> G[Estado ACEPTADA/ENTREGADA]
~~~

## Estado de validación local — 1 de diciembre de 2026

El workflow Rewards definitivo es `7PrtSOGpK4JL5vXs` y debe ejecutarse con la instancia existente de n8n, usando `C:\Users\HP` como carpeta de datos. La aplicación conserva `modo=PRUEBA`; producción no está habilitada.

Para registrar el inicio automático de esa misma instancia, ejecutar una sola vez desde PowerShell normal de Windows:

```powershell
Set-ExecutionPolicy -Scope Process Bypass
& 'C:\Users\HP\Documents\NetBeansProjects\HOTEL_SAN_ANTONIO\scripts\registrar-inicio-n8n.ps1'
```

El script reemplaza solamente la tarea con nombre `HotelSanAntonio-n8n-Rewards` y usa `MultipleInstances IgnoreNew`; no crea una segunda instancia ni modifica xaoCode. Si n8n ya está iniciado, no se debe ejecutar otro `n8n start`.

La confirmación pública de entrega de WhatsApp requiere una URL HTTPS accesible por Meta y la configuración del webhook `rewards-whatsapp-status`. El panel de n8n no debe publicarse.

## Rediseño de la interfaz — 1 de diciembre de 2026

El módulo WhatsApp Rewards ahora se presenta como un panel administrativo compacto, con los colores marrón y dorado del sistema. La pantalla principal ya no muestra la arquitectura técnica JavaFX/Aiven/n8n.

Las cuatro pestañas son:

- **Resumen:** indicadores reales de `crm_notificacion` para enviados, entregados, pendientes y no entregados; automatización de ascenso y actividad reciente.
- **Configuración:** datos generales, plantillas, modo PRUEBA/PRODUCCIÓN y configuración avanzada plegable. Producción continúa protegida por `WhatsAppConfigService`.
- **Historial:** búsqueda por cliente, estado y rango de fechas; los estados internos se muestran con nombres comprensibles y no se permiten reenvíos desde la vista.
- **Pruebas:** destinatarios autorizados y diagnóstico de cuenta, datos, servicio de automatización y webhook.

El diagnóstico de n8n consulta `http://127.0.0.1:5678/healthz` con `Proxy.NO_PROXY`, tiempos de conexión/lectura explícitos y lectura de la respuesta JSON. Registra el código HTTP, el estado reconocido y una excepción sanitizada en el registro local. Un resultado distinto de HTTP 200 se muestra como respuesta no válida, no como éxito.

El botón **Verificar cuenta** está separado del health check de n8n. Comprueba que existan `Phone Number ID` y `WABA ID`; si el bearer continúa gestionado exclusivamente por n8n, muestra **Meta: no verificable desde JavaFX**. No declara las credenciales de Meta como válidas sin ejecutar una comprobación real contra Graph API con un secreto autorizado.

### Separación PRUEBA / PRODUCCIÓN

La autorización manual de `crm_whatsapp_numeros_prueba` es exclusiva de `PRUEBA`, se realiza una sola vez por número vigente y queda auditada con estado, fecha y usuario. Los envíos individuales de prueba solo se encolan cuando el destinatario está activo, autorizado y vinculado a un huésped con consentimiento WhatsApp vigente; usan `hello_world` en `en_US` y el número gratuito configurado.

En `PRODUCCION`, la lista de destinatarios de prueba no interviene. El workflow `7PrtSOGpK4JL5vXs` obtiene dinámicamente huéspedes elegibles, valida consentimiento, genera el evento de ascenso y procesa el envío y sus estados. No se solicita confirmación manual por huésped.

Archivos principales modificados:

- `src/main/resources/untrm/hotel_san_antonio/vista/nuevos/crm/whatsapp_config.fxml`
- `src/main/resources/untrm/hotel_san_antonio/vista/nuevos/crm/crm.css`
- `src/main/java/untrm/hotel_san_antonio/controlador/WhatsAppConfigController.java`
- `src/main/java/untrm/hotel_san_antonio/modelo/servicio/WhatsAppConfigService.java`

No se modificaron la tarjeta QR, puntos, niveles, reservas, caja, inventario, workflow `7PrtSOGpK4JL5vXs` ni el modo de producción.

## Validación

- `mvn clean test`: BUILD SUCCESS.
- JUnit: 48 pruebas, 0 fallos, 0 errores, 0 omitidas.
- La ventana JavaFX inició correctamente. La captura automatizada de las cuatro pestañas queda pendiente porque la ventana elevada no expone sus controles al capturador de escritorio de esta sesión; no se realizaron acciones a ciegas.
