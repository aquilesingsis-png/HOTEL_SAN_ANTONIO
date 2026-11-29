package untrm.hotel_san_antonio.modelo;

import java.time.LocalDateTime;

public class MovimientoPuntos {
    private long idMovimiento;
    private int idHuesped;
    private Integer idReserva;
    private String tipoMovimiento;
    private int puntos;
    private String descripcion;
    private LocalDateTime fechaRegistro;
    public MovimientoPuntos() { }
    public MovimientoPuntos(long idMovimiento,int idHuesped,Integer idReserva,String tipoMovimiento,int puntos,
                            String descripcion,LocalDateTime fechaRegistro){this.idMovimiento=idMovimiento;this.idHuesped=idHuesped;
        this.idReserva=idReserva;this.tipoMovimiento=tipoMovimiento;this.puntos=puntos;this.descripcion=descripcion;this.fechaRegistro=fechaRegistro;}
    public long getIdMovimiento(){return idMovimiento;} public int getIdHuesped(){return idHuesped;}
    public Integer getIdReserva(){return idReserva;} public String getTipoMovimiento(){return tipoMovimiento;}
    public int getPuntos(){return puntos;} public String getDescripcion(){return descripcion;}
    public LocalDateTime getFechaRegistro(){return fechaRegistro;}
}
