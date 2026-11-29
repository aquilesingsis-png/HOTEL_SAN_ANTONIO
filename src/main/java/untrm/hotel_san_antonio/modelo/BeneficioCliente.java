package untrm.hotel_san_antonio.modelo;

import java.time.LocalDate;

public class BeneficioCliente {
    private long idAsignacion;
    private int idHuesped;
    private int idBeneficio;
    private int puntosUtilizados;
    private String estado;
    private LocalDate fechaVencimiento;
    public BeneficioCliente() { }
    public BeneficioCliente(long idAsignacion,int idHuesped,int idBeneficio,int puntosUtilizados,String estado,LocalDate fechaVencimiento){
        this.idAsignacion=idAsignacion;this.idHuesped=idHuesped;this.idBeneficio=idBeneficio;this.puntosUtilizados=puntosUtilizados;
        this.estado=estado;this.fechaVencimiento=fechaVencimiento;}
    public long getIdAsignacion(){return idAsignacion;} public int getIdHuesped(){return idHuesped;}
    public int getIdBeneficio(){return idBeneficio;} public int getPuntosUtilizados(){return puntosUtilizados;}
    public String getEstado(){return estado;} public LocalDate getFechaVencimiento(){return fechaVencimiento;}
}
