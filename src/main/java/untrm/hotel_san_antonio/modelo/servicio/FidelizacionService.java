package untrm.hotel_san_antonio.modelo.servicio;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import untrm.hotel_san_antonio.modelo.MovimientoPuntos;
import untrm.hotel_san_antonio.modelo.NivelFidelizacion;
import untrm.hotel_san_antonio.modelo.ReglaFidelizacion;
import untrm.hotel_san_antonio.modelo.conexion.ConexionBD;
import untrm.hotel_san_antonio.modelo.dao.AuditoriaDAO;
import untrm.hotel_san_antonio.modelo.dao.FidelizacionDAO;
import untrm.hotel_san_antonio.modelo.seguridad.Permisos;
import untrm.hotel_san_antonio.modelo.seguridad.SesionActual;
import java.math.BigDecimal;

public class FidelizacionService {
    private final FidelizacionDAO dao=new FidelizacionDAO(); private final AuditoriaDAO auditoria=new AuditoriaDAO();
    public List<NivelFidelizacion> niveles()throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){return dao.niveles(c);}}
    public Map<String,Integer> distribucionMiembros()throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){return dao.distribucionMiembros(c);}}
    public List<String[]> beneficiosMasUsados()throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){return dao.beneficiosMasUsados(c);}}
    public void crearNivel(String nombre,String descripcion,int orden,int estadias,int puntos,String color)throws SQLException{Permisos.requerir("ADMINISTRADOR");if(nombre==null||nombre.isBlank())throw new IllegalArgumentException("El nombre del nivel es obligatorio.");if(orden<1||estadias<0||puntos<0)throw new IllegalArgumentException("Orden, estadías y puntos deben ser valores válidos.");try(Connection c=ConexionBD.conectar()){dao.crearNivel(c,nombre.trim(),descripcion==null?"":descripcion.trim(),orden,estadias,puntos,color==null||color.isBlank()?"#A87425":color.trim());}}
    public void actualizarNivel(int id,String nombre,String descripcion,int orden,int estadias,int puntos,String color)throws SQLException{Permisos.requerir("ADMINISTRADOR");if(nombre==null||nombre.isBlank())throw new IllegalArgumentException("El nombre del nivel es obligatorio.");if(orden<1||estadias<0||puntos<0)throw new IllegalArgumentException("Orden, estadías y puntos deben ser valores válidos.");try(Connection c=ConexionBD.conectar()){dao.actualizarNivel(c,id,nombre.trim(),descripcion==null?"":descripcion.trim(),orden,estadias,puntos,color==null||color.isBlank()?"#A87425":color.trim());}}
    public void eliminarNivel(int id)throws SQLException{Permisos.requerir("ADMINISTRADOR");try(Connection c=ConexionBD.conectar()){dao.eliminarNivel(c,id);}}
    public List<ReglaFidelizacion> reglas()throws SQLException{Permisos.requerir("ADMINISTRADOR");try(Connection c=ConexionBD.conectar()){return dao.reglas(c);}}
    public int[] estadisticas()throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){return dao.estadisticas(c);}}
    public void crearBeneficio(String nombre,String descripcion,String tipo,String nivel,int puntos)throws SQLException{Permisos.requerir("ADMINISTRADOR");if(nombre==null||nombre.isBlank())throw new IllegalArgumentException("El nombre es obligatorio.");if(puntos<0)throw new IllegalArgumentException("Los puntos no pueden ser negativos.");try(Connection c=ConexionBD.conectar()){dao.crearBeneficio(c,nombre.trim(),descripcion==null?"":descripcion.trim(),tipo,nivel,puntos);}}
    public int saldo(int id)throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){return dao.saldo(c,id);}}
    public int saldoCategoria(int id)throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){return dao.saldoCategoria(c,id);}}
    public List<MovimientoPuntos> movimientos(int id)throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){return dao.movimientos(c,id);}}
    /** Operación idempotente: la referencia única impide acreditar dos veces una reserva. */
    public boolean acreditar(int idHuesped,int idReserva,int idRegla,int puntos,String referencia,String descripcion)throws SQLException{
        Permisos.requerir("ADMINISTRADOR"); if(puntos<=0)throw new IllegalArgumentException("Los puntos deben ser positivos.");
        try(Connection c=ConexionBD.conectar()){c.setAutoCommit(false);try{if(dao.existeReferencia(c,referencia)){c.rollback();return false;}dao.movimiento(c,idHuesped,idReserva,idRegla,"ACUMULACION",puntos,referencia,descripcion,SesionActual.getUsuario().getIdUsuario());auditoria.registrar(c,SesionActual.getUsuario().getIdUsuario(),"CRM_PUNTOS_ACUMULAR","crm_movimiento_puntos",idHuesped,descripcion);c.commit();return true;}catch(SQLException|RuntimeException e){c.rollback();throw e;}}
    }
    /** Acredita el pago completo del registro inicial en una transacción independiente e idempotente. */
    public int acreditarPagoConfirmado(int idHuesped,int idReserva,BigDecimal importe)throws SQLException{
        Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");
        if(importe==null||importe.signum()<=0)return 0;
        try(Connection c=ConexionBD.conectar()){
            c.setAutoCommit(false);
            try{
                int usuario=SesionActual.getUsuario().getIdUsuario();
                int puntos=dao.acreditarPagoConfirmado(c,idHuesped,idReserva,importe,usuario);
                if(puntos>0) auditoria.registrar(c,usuario,"CRM_PUNTOS_ACUMULAR","crm_movimiento_puntos",idHuesped,"Puntos por pago confirmado en registro");
                c.commit(); return puntos;
            }catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }
}
