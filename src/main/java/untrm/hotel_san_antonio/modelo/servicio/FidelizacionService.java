package untrm.hotel_san_antonio.modelo.servicio;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import untrm.hotel_san_antonio.modelo.MovimientoPuntos;
import untrm.hotel_san_antonio.modelo.NivelFidelizacion;
import untrm.hotel_san_antonio.modelo.ReglaFidelizacion;
import untrm.hotel_san_antonio.modelo.conexion.ConexionBD;
import untrm.hotel_san_antonio.modelo.dao.AuditoriaDAO;
import untrm.hotel_san_antonio.modelo.dao.FidelizacionDAO;
import untrm.hotel_san_antonio.modelo.seguridad.Permisos;
import untrm.hotel_san_antonio.modelo.seguridad.SesionActual;

public class FidelizacionService {
    private final FidelizacionDAO dao=new FidelizacionDAO(); private final AuditoriaDAO auditoria=new AuditoriaDAO();
    public List<NivelFidelizacion> niveles()throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){dao.asegurarConfiguracion(c,SesionActual.getUsuario().getIdUsuario());return dao.niveles(c);}}
    public List<ReglaFidelizacion> reglas()throws SQLException{Permisos.requerir("ADMINISTRADOR");try(Connection c=ConexionBD.conectar()){dao.asegurarConfiguracion(c,SesionActual.getUsuario().getIdUsuario());return dao.reglas(c);}}
    public int[] estadisticas()throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){dao.asegurarConfiguracion(c,SesionActual.getUsuario().getIdUsuario());return dao.estadisticas(c);}}
    public void crearBeneficio(String nombre,String descripcion,String tipo,String nivel,int puntos)throws SQLException{Permisos.requerir("ADMINISTRADOR");if(nombre==null||nombre.isBlank())throw new IllegalArgumentException("El nombre es obligatorio.");if(puntos<0)throw new IllegalArgumentException("Los puntos no pueden ser negativos.");try(Connection c=ConexionBD.conectar()){dao.crearBeneficio(c,nombre.trim(),descripcion==null?"":descripcion.trim(),tipo,nivel,puntos);}}
    public int saldo(int id)throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){return dao.saldo(c,id);}}
    public List<MovimientoPuntos> movimientos(int id)throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){return dao.movimientos(c,id);}}
    /** Operación idempotente: la referencia única impide acreditar dos veces una reserva. */
    public boolean acreditar(int idHuesped,int idReserva,int idRegla,int puntos,String referencia,String descripcion)throws SQLException{
        Permisos.requerir("ADMINISTRADOR"); if(puntos<=0)throw new IllegalArgumentException("Los puntos deben ser positivos.");
        try(Connection c=ConexionBD.conectar()){c.setAutoCommit(false);try{if(dao.existeReferencia(c,referencia)){c.rollback();return false;}dao.movimiento(c,idHuesped,idReserva,idRegla,"ACUMULACION",puntos,referencia,descripcion,SesionActual.getUsuario().getIdUsuario());auditoria.registrar(c,SesionActual.getUsuario().getIdUsuario(),"CRM_PUNTOS_ACUMULAR","crm_movimiento_puntos",idHuesped,descripcion);c.commit();return true;}catch(SQLException|RuntimeException e){c.rollback();throw e;}}
    }
}
