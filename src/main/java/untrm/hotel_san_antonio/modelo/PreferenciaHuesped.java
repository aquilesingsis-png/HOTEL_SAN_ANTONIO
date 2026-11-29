package untrm.hotel_san_antonio.modelo;

public class PreferenciaHuesped {
    private int idPreferencia;
    private int idHuesped;
    private String tipo;
    private String valor;
    private String observaciones;
    private String estado = "ACTIVA";
    public PreferenciaHuesped() { }
    public PreferenciaHuesped(int idPreferencia, int idHuesped, String tipo, String valor,
                              String observaciones, String estado) {
        this.idPreferencia=idPreferencia; this.idHuesped=idHuesped; this.tipo=tipo; this.valor=valor;
        this.observaciones=observaciones; this.estado=estado;
    }
    public int getIdPreferencia(){return idPreferencia;} public int getIdHuesped(){return idHuesped;}
    public String getTipo(){return tipo;} public String getValor(){return valor;}
    public String getObservaciones(){return observaciones;} public String getEstado(){return estado;}
    public void setIdHuesped(int v){idHuesped=v;}
    public void setTipo(String v){tipo=v;} public void setValor(String v){valor=v;}
    public void setObservaciones(String v){observaciones=v;} public void setEstado(String v){estado=v;}
}
