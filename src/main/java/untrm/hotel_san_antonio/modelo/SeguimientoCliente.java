package untrm.hotel_san_antonio.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class SeguimientoCliente {
    private int idSeguimiento;
    private int idHuesped;
    private String tipo;
    private String canal;
    private String descripcion;
    private String resultado;
    private LocalDate proximaFecha;
    private String estado = "ABIERTO";
    private LocalDateTime fechaRegistro;
    public SeguimientoCliente() { }
    public SeguimientoCliente(int idSeguimiento, int idHuesped, String tipo, String canal, String descripcion,
                              String resultado, LocalDate proximaFecha, String estado, LocalDateTime fechaRegistro) {
        this.idSeguimiento=idSeguimiento; this.idHuesped=idHuesped; this.tipo=tipo; this.canal=canal;
        this.descripcion=descripcion; this.resultado=resultado; this.proximaFecha=proximaFecha;
        this.estado=estado; this.fechaRegistro=fechaRegistro;
    }
    public int getIdSeguimiento(){return idSeguimiento;} public int getIdHuesped(){return idHuesped;}
    public String getTipo(){return tipo;} public String getCanal(){return canal;}
    public String getDescripcion(){return descripcion;} public String getResultado(){return resultado;}
    public LocalDate getProximaFecha(){return proximaFecha;} public String getEstado(){return estado;}
    public void setIdHuesped(int v){idHuesped=v;}
    public LocalDateTime getFechaRegistro(){return fechaRegistro;}
    public void setTipo(String v){tipo=v;} public void setCanal(String v){canal=v;}
    public void setDescripcion(String v){descripcion=v;} public void setResultado(String v){resultado=v;}
    public void setProximaFecha(LocalDate v){proximaFecha=v;} public void setEstado(String v){estado=v;}
}
