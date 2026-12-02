# Informe final de implementación

La integración local contiene el modelo Java, outbox, configuración gráfica, consentimiento, workflow JSON y documentación. La lógica definitiva no fija huéspedes ni teléfonos de prueba.

Implementado localmente: configuración JavaFX, consulta dinámica del workflow, validación de modo/consentimiento, selección de plantilla, columnas de destinatarios y documentación.

Pendiente externo: aplicar 003 en Aiven si aún no está aplicada, publicar/activar el workflow final en n8n, confirmar aprobación de plantilla, configurar webhook HTTPS y realizar la prueba integral autorizada.

# Informe de cierre parcial verificable — 2026-12-01

La migración 003 y los privilegios restringidos fueron confirmados por el propietario. La aplicación se conectó correctamente mediante TLS y encontró las tablas de configuración y outbox esperadas. La suite Maven finalizó con 48 pruebas aprobadas y JaCoCo generó su informe. La configuración quedó en PRUEBA e inactiva, con los identificadores de Meta registrados sin almacenar tokens.

El workflow definitivo fue importado, validado y publicado mediante la CLI oficial de n8n con sus dos credenciales existentes; los dos workflows Rewards obsoletos fueron respaldados y despublicados individualmente. No se activó producción, no se tocaron automatizaciones xaoCode y no se reenviaron las notificaciones ficticias 1 y 2.

El EXE definitivo queda pendiente de resolver el rechazo de `jpackage` sobre el directorio de destino. El error es de empaquetado/permisos y no de compilación Java.

## Rediseño visual posterior

Se reemplazó la pantalla técnica de WhatsApp Rewards por un panel administrativo con cuatro pestañas: Resumen, Configuración, Historial y Pruebas. Los indicadores se consultan desde `crm_notificacion`, el historial reutiliza la consulta existente y la verificación de n8n usa `127.0.0.1:5678/healthz` sin proxy. Producción permanece bloqueada y no se modificó el workflow `7PrtSOGpK4JL5vXs`.

Validación: `mvn clean test` terminó con 48 pruebas aprobadas. La captura automática de la interfaz quedó pendiente porque la ventana JavaFX elevada no expone controles al asistente de escritorio de esta sesión.

## Corrección del diagnóstico funcional

Se corrigió el diagnóstico sin modificar la interfaz, la base de datos, Rewards ni los workflows. La consulta n8n usa `HttpURLConnection` con `Proxy.NO_PROXY`, `127.0.0.1`, timeout de conexión de 3 segundos y lectura de 5 segundos. Se procesa el JSON de `/healthz`, se distinguen HTTP no válido, cuerpo inesperado y excepciones de conexión, y se registra el detalle sanitizado mediante `Registro.fallo`.

El estado de Meta ya no se deriva de la disponibilidad de n8n. El botón «Verificar cuenta» revisa la configuración persistida y declara explícitamente que las credenciales no son verificables desde JavaFX mientras el bearer permanezca únicamente en n8n; no muestra un éxito ficticio.

Resultado posterior: `mvn clean test` — 48 pruebas aprobadas, 0 fallos, 0 errores.

## Corrección de destinatarios autorizados

El formulario de edición permite actualizar nombre, teléfono y estado local. La autorización Meta se confirma únicamente mediante el botón específico, una sola vez por número mientras siga vigente, registrando estado, fecha, usuario responsable y auditoría. El envío individual valida destinatario activo, autorización Meta, consentimiento vigente, plantilla `hello_world` e idioma `en_US`, y encola un único evento para el workflow existente; no simula envíos ni activa toda la automatización.

También se corrigió la legibilidad de la fila seleccionada en la tabla de destinatarios: ahora usa texto blanco en negrita sobre el fondo dorado del proyecto.

## Corrección del workflow desplegado — 2026-12-01

La causa reproducible del fallo no era el endpoint de n8n ni una sintaxis inválida del JavaScript: el nodo `Validar destinatario y preparar mensaje` recibía lotes y utilizaba `$json`/clonado por propagación de prototipos, comportamiento que fallaba dentro del sandbox del Task Runner. Además, las pruebas individuales se clasificaban como `ASCENSO_CATEGORIA` y la consulta de reclamación usaba `UPDATE ... JOIN ... ORDER BY`, rechazado por MySQL.

Se corrigieron y publicaron en `7PrtSOGpK4JL5vXs` los nodos `Reclamar notificaciones`, `Cargar trabajos reclamados`, `Validar destinatario y preparar mensaje` y `Clasificar respuesta de Meta`. El flujo ahora procesa múltiples elementos, acepta `payload_json` como objeto o cadena, valida modo, consentimiento, autorización Meta y estado local, separa `PRUEBA_INTEGRACION` de `ASCENSO_CATEGORIA`, conserva el template `hello_world`/`en_US`, sanitiza errores y libera el bloqueo de procesamiento al registrar el resultado. La reclamación usa una selección derivada limitada a 20 filas para conservar el orden sin incurrir en el error de MySQL.

El envío individual permanece permitido en modo PRUEBA con `activo=0`; los ascensos automáticos solo se reclaman con `activo=1`. La publicación conserva las credenciales existentes, el workflow mantiene el activador `Cada minuto`, no se activó PRODUCCIÓN y no se reenviaron las notificaciones 1 y 2. Se generaron los respaldos `workflow-activo-pre-correccion.json` y `workflow-activo-post-correccion.json` en `C:\Users\HP\AppData\Local\HotelSanAntonio\n8n-respaldo\correctivo-20261201\`.

Validación posterior: `mvn clean test` — 48 pruebas aprobadas, 0 fallos y 0 errores; el JSON y los seis bloques JavaScript del workflow también fueron validados localmente. La recepción efectiva en Meta no se declara como comprobada hasta observar un identificador de proveedor y el estado persistido correspondiente.

## Prueba única autorizada y corrección de reclamación — 2026-12-01

El propietario autorizó un único envío real de prueba a Rolando. JavaFX generó exactamente una nueva notificación `PRUEBA_INTEGRACION`, en modo `PRUEBA`, usando `hello_world`/`en_US`; no se reenviaron las notificaciones anteriores 1 y 2 ni se activó PRODUCCIÓN.

La primera ejecución controlada del workflow terminó sin error, pero la fila permaneció `PENDIENTE` con 0 intentos. La causa observada fue la comparación de `fecha_programada` con `NOW()` en sesiones con distinta representación horaria (JavaFX/Aiven en hora de Lima y n8n/MySQL en UTC), que podía tratar una prueba recién creada como futura. Se corrigió el nodo `Reclamar notificaciones` para que una prueba individual en modo `PRUEBA` se procese inmediatamente; los ascensos continúan sujetos a fecha programada y `activo=1`. También se conservan el límite de intentos, la exclusión de `RESULTADO_INCIERTO` y el bloqueo de ascensos cuando `activo=0`.

La corrección fue editada y publicada en el workflow existente `7PrtSOGpK4JL5vXs`, versión `61b990ad`, sin recrear workflow ni credenciales. Las ejecuciones 489 y 490 finalizaron técnicamente, pero la evidencia observable disponible en JavaFX al cierre de esta verificación continúa mostrando la notificación nueva como `Pendiente`, 0 intentos, sin fecha de envío ni identificador de Meta. Por tanto, no se declara aceptación de Meta, persistencia de proveedor ni recepción en el celular; tampoco se ejecutará otro envío para compensar esta falta de evidencia.

Resultado de pruebas Maven: `mvn clean test` — 48 pruebas aprobadas, 0 fallos y 0 errores. El envío automático por ascenso queda pendiente de validarse después de confirmar el envío de prueba y obtener evidencia persistida real.

## Diagnóstico definitivo de la reclamación SQL — 2026-12-01

La hipótesis anterior sobre `fecha_programada` y zona horaria no queda confirmada y no debe considerarse la causa final. La evidencia reproducible más reciente es la ejecución n8n `509`: el fallo ocurre antes de ejecutar la consulta del nodo `Reclamar notificaciones`, con el error sanitizado `DB_CONNECTIVITY_DNS: ENOTFOUND` para el host de Aiven. El stack identifica el nodo `Reclamar notificaciones` y no contiene una llamada a Meta.

En las ejecuciones anteriores `489–508`, n8n registró `success:true` en el nodo de reclamación, pero `Cargar trabajos reclamados` devolvió cero elementos; el flujo no llegó al nodo HTTP de Meta. Ese resultado no permite atribuir el bloqueo a una condición SQL sin una lectura de Aiven. La consulta desplegada y sus parámetros fueron inspeccionados, pero no se cambió por suposición mientras la conexión DNS de Aiven no sea resoluble.

Por seguridad, el activador `Cada minuto` del workflow `7PrtSOGpK4JL5vXs` quedó desactivado temporalmente y n8n muestra `Publish`; no se creó una notificación nueva, no se reintentó la fila pendiente y no se modificaron las notificaciones históricas. La validación de condiciones SQL, publicación y único envío autorizado queda bloqueada hasta restablecer la resolución/conectividad del host de Aiven. No existe evidencia de aceptación de Meta, identificador de proveedor ni estado `ACEPTADA` para la notificación pendiente.

## Verificación exclusiva de conectividad DNS — 2026-12-01

La credencial n8n `n8n_rewards_mysql` conserva exactamente el hostname `hotel-san-antonio1-pajaresduver-425d.a.aivencloud.com`, puerto `10598`, base `hotel_san_antonio` y TLS habilitado. No se modificó la credencial, el hostname ni ningún archivo JavaFX.

Resultados reproducibles desde Windows y Node.js:

- `Resolve-DnsName`: sin resolución.
- `nslookup` contra `8.8.8.8`: timeout.
- TCP `8.8.8.8:53` y `1.1.1.1:53`: sin conectividad.
- `dns.promises.lookup` de Node.js: `ENOTFOUND` con el resolver predeterminado, `8.8.8.8` y `1.1.1.1`.
- TCP al host Aiven: no verificable porque el hostname no resuelve.
- MySQL TLS y `SELECT 1`: no ejecutados; hacerlo sin resolución requeriría sustituir el hostname o alterar DNS, ambas acciones fuera de alcance y no autorizadas.

Conclusión: la causa demostrada es una restricción/incidencia de resolución DNS o salida de red del entorno Windows/proceso n8n, no una consulta SQL ni JavaFX. No se modificó el DNS global de Windows ni se reinició n8n. El workflow Rewards permanece desactivado y no se publicó ni procesó la notificación pendiente. `mvn clean test` posterior confirmó 48 pruebas aprobadas, 0 fallos y 0 errores.

## Verificación posterior desde el entorno real de n8n — 2026-12-01

Con permisos de red del entorno local, la misma credencial `n8n_rewards_mysql` resolvió el hostname a `165.22.185.132`, manteniendo el hostname, puerto `10598`, TLS y certificado CA existentes. La conexión MySQL TLS respondió `SELECT 1 AS ok` con `ok=1`.

La consulta de solo lectura de `crm_notificacion` confirmó que no existe una notificación pendiente para procesar: las dos notificaciones de prueba existentes están en `ACEPTADA`, con `intentos=1`, `fecha_envio` registrada e identificador real `wamid` persistido. El historial no muestra una tercera prueba pendiente. Por prevención de duplicados no se creó, publicó ni envió ninguna notificación adicional.

El estado real de `7PrtSOGpK4JL5vXs` en n8n es `active=1`, con ejecuciones periódicas exitosas que terminan en `Cargar trabajos reclamados` sin elementos. No se modificó el workflow en esta verificación. La evidencia de Meta corresponde a las dos notificaciones ya persistidas; no se declara un nuevo envío en esta intervención.

## Verificación de entrega física — 2026-12-01

## Implementación local del webhook seguro de Meta — 2026-12-01

Se completó únicamente la definición local del webhook de estados en `automatizacion/n8n/rewards_whatsapp_final.json`; no se modificó el flujo de envío, no se creó una notificación y no se reenviaron mensajes.

La implementación contiene verificación `GET` con `hub.mode=subscribe`, `hub.verify_token` y respuesta exacta de `hub.challenge`; recepción `POST` con `rawBody` y validación de `X-Hub-Signature-256` mediante HMAC SHA-256 sobre el cuerpo original; rechazo HTTP 401 si falta la firma, el cuerpo original o el secreto externo; interpretación de `sent`, `delivered`, `read` y `failed` mediante el `wamid`; actualización monotónica para que solo `delivered`/`read` establezca `fecha_entrega`; y errores de Meta sanitizados.

Los secretos no están en el JSON. El entorno del proceso n8n debe proporcionar `WHATSAPP_META_VERIFY_TOKEN` y `WHATSAPP_META_APP_SECRET`. No se debe copiar ningún valor secreto al repositorio ni a la documentación.

Validación local: el JSON se parsea correctamente y los seis bloques JavaScript pasan compilación sintáctica con Node.js. La recepción auténtica todavía no se declara verificada porque n8n no dispone aún de un endpoint HTTPS público configurado para Meta. No se instaló ni habilitó ningún túnel; hacerlo requiere autorización expresa del propietario. Hasta esa configuración, las notificaciones anteriores conservan correctamente `ACEPTADA` y `fecha_entrega=NULL`.

Configuración manual pendiente en Meta Developers: usar la URL HTTPS pública de la ruta `/webhook/rewards-whatsapp-status`, introducir el mismo verify token externo, completar la verificación GET y suscribir el campo `messages` en la WABA correspondiente. El panel administrativo de n8n no debe exponerse públicamente. Después de habilitar el endpoint, debe observarse un evento auténtico firmado antes de considerar confirmada la entrega; no se deben insertar estados simulados en Aiven.

El propietario informó que no recibió el mensaje en el celular. La consulta de solo lectura confirmó que las dos pruebas tienen respuesta de aceptación de Meta (`estado=ACEPTADA`, identificador de proveedor `wamid` e `intentos=1`), pero ambas conservan `fecha_entrega=NULL` y no tienen error persistido. En el historial local de n8n no se encontró una ejecución del webhook o de `Registrar entrega de Meta` para esos identificadores.

Conclusión: `ACEPTADA` demuestra aceptación por la API de Meta, no entrega al dispositivo. El sistema no marcará `ENTREGADA` ni reenviará automáticamente. Se requiere revisar la disponibilidad pública del webhook y el estado del destinatario en Meta antes de cualquier nuevo envío autorizado.
