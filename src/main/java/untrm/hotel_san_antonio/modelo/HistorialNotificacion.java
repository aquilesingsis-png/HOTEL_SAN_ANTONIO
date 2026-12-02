package untrm.hotel_san_antonio.modelo;

import java.time.LocalDateTime;

public record HistorialNotificacion(long id, int idHuesped, String huesped, String categoriaAnterior,
        String categoriaNueva, String telefono, String tipoEvento, String estado,
        LocalDateTime fechaCreacion, LocalDateTime fechaEnvio, LocalDateTime fechaEntrega,
        int intentos, String proveedor, String ultimoError) { }
