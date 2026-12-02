# Reintentos controlados

Cada intento se registra antes de ejecutar el procesamiento externo.
El máximo configurado evita que una notificación quede en un ciclo indefinido.
Los resultados inciertos no se colocan automáticamente nuevamente en PENDIENTE.
La recuperación manual debe conservar la auditoría del intento anterior.

