package untrm.hotel_san_antonio.modelo;
import java.math.BigDecimal;
import java.time.LocalDate;
public record ConsumoCRM(LocalDate fecha, String categoria, String concepto, BigDecimal importe, String estado) { }
