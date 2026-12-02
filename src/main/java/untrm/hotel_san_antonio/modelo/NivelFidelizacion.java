package untrm.hotel_san_antonio.modelo;

public class NivelFidelizacion {
    private int idNivel;
    private String nombre;
    private String descripcion;
    private int ordenNivel;
    private int estadiasMinimas;
    private int puntosMinimos;
    private String colorVisual;
    private String estado;
    public NivelFidelizacion() { }
    public NivelFidelizacion(int idNivel,String nombre,String descripcion,int ordenNivel,int estadiasMinimas,
                             int puntosMinimos,String colorVisual,String estado){
        this.idNivel=idNivel;this.nombre=nombre;this.descripcion=descripcion;this.ordenNivel=ordenNivel;
        this.estadiasMinimas=estadiasMinimas;this.puntosMinimos=puntosMinimos;this.colorVisual=colorVisual;this.estado=estado;
    }
    public int getIdNivel(){return idNivel;} public String getNombre(){return nombre;} public String getDescripcion(){return descripcion;}
    public int getOrdenNivel(){return ordenNivel;} public int getEstadiasMinimas(){return estadiasMinimas;}
    public int getPuntosMinimos(){return puntosMinimos;} public String getColorVisual(){return colorVisual;}
    public String getEstado(){return estado;}
    public void setNombre(String v){nombre=v;} public void setDescripcion(String v){descripcion=v;}
    public void setOrdenNivel(int v){ordenNivel=v;} public void setEstadiasMinimas(int v){estadiasMinimas=v;}
    public void setPuntosMinimos(int v){puntosMinimos=v;} public void setColorVisual(String v){colorVisual=v;}
    public void setEstado(String v){estado=v;}
}
