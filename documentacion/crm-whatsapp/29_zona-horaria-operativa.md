# Zona horaria operativa

Las fechas de programación y bloqueo dependen de la zona horaria de MySQL.
La revisión debe comparar NOW(), UTC_TIMESTAMP() y las fechas persistidas.
Una diferencia horaria puede impedir una reclamación aparentemente elegible.
El diagnóstico debe registrar la zona horaria sin exponer credenciales de conexión.

