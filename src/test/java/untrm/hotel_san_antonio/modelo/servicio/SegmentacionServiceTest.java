package untrm.hotel_san_antonio.modelo.servicio;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import untrm.hotel_san_antonio.modelo.ClienteResumen;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SegmentacionServiceTest {
    private final SegmentacionService servicio = new SegmentacionService();

    @Test void clasificaClienteNuevo() {
        assertEquals("Nuevo", servicio.clasificar(cliente(0, LocalDate.now())));
    }

    @Test void clasificaClienteFrecuente() {
        assertEquals("Frecuente", servicio.clasificar(cliente(3, LocalDate.now())));
    }

    @Test void clasificaClienteVip() {
        assertEquals("VIP", servicio.clasificar(cliente(10, LocalDate.now())));
    }

    @Test void clasificaClienteInactivo() {
        assertEquals("Inactivo", servicio.clasificar(cliente(1, LocalDate.now().minusYears(2))));
    }

    private ClienteResumen cliente(int estadias, LocalDate visita) {
        return new ClienteResumen(1, "DNI", "Cliente", "999", "c@e.pe", estadias,
                estadias, BigDecimal.ZERO, visita, "", "Bronce", 0);
    }
}
