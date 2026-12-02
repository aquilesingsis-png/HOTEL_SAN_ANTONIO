# Idempotencia del webhook

Cada evento se relaciona con un wamid previamente registrado.
Los eventos repetidos no deben cambiar dos veces la fecha de entrega.
Los estados fuera de orden se comparan antes de actualizar el registro.
La idempotencia protege el historial frente a reintentos de Meta.

