package untrm.hotel_san_antonio.modelo;
import java.math.BigDecimal;
import java.time.LocalDate;
public record EstadiaCRM(String codigo, LocalDate ingreso, LocalDate salida, String habitacion, String tipo, int noches, BigDecimal importe, String estado) { }
