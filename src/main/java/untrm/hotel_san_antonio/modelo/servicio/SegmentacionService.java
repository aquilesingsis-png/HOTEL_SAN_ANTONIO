package untrm.hotel_san_antonio.modelo.servicio;

import untrm.hotel_san_antonio.modelo.ClienteResumen;

/** Segmentación comercial separada del nivel de puntos. */
public class SegmentacionService {
    public String clasificar(ClienteResumen cliente) {
        if (cliente == null || cliente.estadias() == 0) return "Nuevo";
        if (cliente.estadias() >= 10) return "VIP";
        if (cliente.estadias() >= 3) return "Frecuente";
        if (cliente.ultimaVisita() != null && cliente.ultimaVisita().isBefore(java.time.LocalDate.now().minusYears(1))) return "Inactivo";
        return "Activo";
    }
}
