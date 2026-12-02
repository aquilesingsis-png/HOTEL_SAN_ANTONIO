package untrm.hotel_san_antonio.modelo;

import java.time.LocalDateTime;

/** Estado persistente de una notificación CRM para el patrón Transactional Outbox. */
public record NotificacionCRM(long id, String idEvento, int idHuesped, Integer idHistorialRango,
        String tipoEvento, String canal, String estado, String payloadJson,
        int intentos, LocalDateTime fechaCreacion, LocalDateTime proximoIntento,
        String identificadorProveedor, String ultimoError) { }
