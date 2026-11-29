package untrm.hotel_san_antonio.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ReglaFidelizacion {
    private int idRegla;
    private String nombre;
    private String descripcion;
    private BigDecimal importePorPunto;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String estado;
    public ReglaFidelizacion() { }
    public ReglaFidelizacion(int idRegla,String nombre,String descripcion,BigDecimal importePorPunto,
                             LocalDate fechaInicio,LocalDate fechaFin,String estado){
        this.idRegla=idRegla;this.nombre=nombre;this.descripcion=descripcion;this.importePorPunto=importePorPunto;
        this.fechaInicio=fechaInicio;this.fechaFin=fechaFin;this.estado=estado;
    }
    public int getIdRegla(){return idRegla;} public String getNombre(){return nombre;} public String getDescripcion(){return descripcion;}
    public BigDecimal getImportePorPunto(){return importePorPunto;} public LocalDate getFechaInicio(){return fechaInicio;}
    public LocalDate getFechaFin(){return fechaFin;} public String getEstado(){return estado;}
}
