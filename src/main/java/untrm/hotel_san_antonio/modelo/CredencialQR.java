package untrm.hotel_san_antonio.modelo;

import java.time.LocalDateTime;

public record CredencialQR(long id, int idHuesped, String estado,
                           LocalDateTime fechaEmision, LocalDateTime fechaRevocacion,
                           LocalDateTime ultimaUtilizacion) {
    public boolean activa() {
        return "ACTIVA".equalsIgnoreCase(estado);
    }
}
