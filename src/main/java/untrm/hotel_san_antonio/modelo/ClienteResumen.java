package untrm.hotel_san_antonio.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ClienteResumen(int idHuesped, String documento, String nombreCompleto, String telefono, String email,
                             int estadias, int noches, BigDecimal gasto, LocalDate ultimaVisita,
                             String segmento, String nivel, int puntos) { }
