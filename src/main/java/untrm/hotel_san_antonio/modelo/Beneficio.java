package untrm.hotel_san_antonio.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Beneficio {
    private int idBeneficio;
    private String nombre;
    private String descripcion;
    private String tipoBeneficio;
    private Integer idNivel;
    private int puntosRequeridos;
    private BigDecimal valor;
    private LocalDate fechaInicio;
    private LocalDate fechaVencimiento;
    private String estado;
    public Beneficio() { }
    public Beneficio(int idBeneficio,String nombre,String descripcion,String tipoBeneficio,Integer idNivel,int puntosRequeridos,
                     BigDecimal valor,LocalDate fechaInicio,LocalDate fechaVencimiento,String estado){this.idBeneficio=idBeneficio;
        this.nombre=nombre;this.descripcion=descripcion;this.tipoBeneficio=tipoBeneficio;this.idNivel=idNivel;this.puntosRequeridos=puntosRequeridos;
        this.valor=valor;this.fechaInicio=fechaInicio;this.fechaVencimiento=fechaVencimiento;this.estado=estado;}
    public int getIdBeneficio(){return idBeneficio;} public String getNombre(){return nombre;} public String getDescripcion(){return descripcion;}
    public String getTipoBeneficio(){return tipoBeneficio;} public Integer getIdNivel(){return idNivel;}
    public int getPuntosRequeridos(){return puntosRequeridos;} public BigDecimal getValor(){return valor;}
    public LocalDate getFechaInicio(){return fechaInicio;} public LocalDate getFechaVencimiento(){return fechaVencimiento;}
    public String getEstado(){return estado;}
    @Override public String toString(){return nombre + " · " + puntosRequeridos + " puntos";}
}
