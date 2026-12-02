# Webhook de estados de Meta

La recepción GET valida `hub.challenge` y la recepción POST procesa estados de WhatsApp.

La firma HMAC se comprueba usando el cuerpo original y el secreto externo.

Los eventos repetidos, inválidos o desordenados no deben producir actualizaciones inconsistentes.

