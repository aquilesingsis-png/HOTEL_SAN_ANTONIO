# Seguridad del webhook

La verificación GET confirma que la ruta pertenece a la integración configurada.
La recepción POST comprueba X-Hub-Signature-256 con el cuerpo original.
El App Secret se obtiene del entorno y nunca se escribe en el repositorio.
Las solicitudes no autenticadas se rechazan sin tocar Aiven.

