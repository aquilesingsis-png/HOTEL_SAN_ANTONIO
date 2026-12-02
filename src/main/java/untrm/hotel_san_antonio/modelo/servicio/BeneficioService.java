package untrm.hotel_san_antonio.modelo.servicio;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import untrm.hotel_san_antonio.modelo.Beneficio;
import untrm.hotel_san_antonio.modelo.BeneficioCliente;
import untrm.hotel_san_antonio.modelo.conexion.ConexionBD;
import untrm.hotel_san_antonio.modelo.dao.BeneficioDAO;
import untrm.hotel_san_antonio.modelo.dao.FidelizacionDAO;
import untrm.hotel_san_antonio.modelo.seguridad.Permisos;
import untrm.hotel_san_antonio.modelo.seguridad.SesionActual;

public class BeneficioService {
    private final BeneficioDAO beneficios=new BeneficioDAO(); private final FidelizacionDAO puntos=new FidelizacionDAO();
    public List<Beneficio> disponibles()throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){return beneficios.listarActivos(c);}}
    public List<BeneficioCliente> delCliente(int id)throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){return beneficios.delCliente(c,id);}}
    public void asignar(int idHuesped,int idBeneficio,int puntosNecesarios,java.sql.Date vencimiento,String motivo)throws SQLException{
        Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");if(puntosNecesarios<0)throw new IllegalArgumentException("Los puntos no pueden ser negativos.");
        try(Connection c=ConexionBD.conectar()){c.setAutoCommit(false);try{if(puntos.saldo(c,idHuesped)<puntosNecesarios)throw new IllegalStateException("El cliente no tiene puntos suficientes.");beneficios.asignar(c,idHuesped,idBeneficio,puntosNecesarios,vencimiento,SesionActual.getUsuario().getIdUsuario(),motivo);if(puntosNecesarios>0)puntos.movimiento(c,idHuesped,null,null,"CANJE",-puntosNecesarios,"CANJE:"+idHuesped+":"+idBeneficio+":"+System.currentTimeMillis(),"Canje de beneficio",SesionActual.getUsuario().getIdUsuario());c.commit();}catch(SQLException|RuntimeException e){c.rollback();throw e;}}
    }
}
