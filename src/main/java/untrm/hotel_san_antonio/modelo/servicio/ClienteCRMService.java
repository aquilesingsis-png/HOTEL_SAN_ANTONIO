package untrm.hotel_san_antonio.modelo.servicio;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import untrm.hotel_san_antonio.modelo.ClienteResumen;
import untrm.hotel_san_antonio.modelo.ClienteMetricas;
import untrm.hotel_san_antonio.modelo.PerfilCliente;
import untrm.hotel_san_antonio.modelo.PreferenciaHuesped;
import untrm.hotel_san_antonio.modelo.SeguimientoCliente;
import untrm.hotel_san_antonio.modelo.EstadiaCRM;
import untrm.hotel_san_antonio.modelo.ConsumoCRM;
import untrm.hotel_san_antonio.modelo.conexion.ConexionBD;
import untrm.hotel_san_antonio.modelo.dao.AuditoriaDAO;
import untrm.hotel_san_antonio.modelo.dao.ClienteCRMDAO;
import untrm.hotel_san_antonio.modelo.dao.PreferenciaHuespedDAO;
import untrm.hotel_san_antonio.modelo.dao.SeguimientoClienteDAO;
import untrm.hotel_san_antonio.modelo.seguridad.Permisos;
import untrm.hotel_san_antonio.modelo.seguridad.SesionActual;

public class ClienteCRMService {
    private final ClienteCRMDAO clientes = new ClienteCRMDAO();
    private final PreferenciaHuespedDAO preferencias = new PreferenciaHuespedDAO();
    private final SeguimientoClienteDAO seguimientos = new SeguimientoClienteDAO();
    private final AuditoriaDAO auditoria = new AuditoriaDAO();
    public List<ClienteResumen> listar(String texto,int pagina,int tamanio)throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");if(pagina<1||tamanio<1||tamanio>100)throw new IllegalArgumentException("Paginación inválida.");try(Connection c=ConexionBD.conectar()){return clientes.listar(c,texto,tamanio,(pagina-1)*tamanio);}}
    public int contar(String texto)throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){return clientes.contar(c,texto);}}
    public ClienteMetricas metricas()throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){return clientes.metricas(c);}}
    public ClienteResumen porId(int id)throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){return clientes.porId(c,id);}}
    public List<EstadiaCRM> estancias(int id)throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){return clientes.estancias(c,id);}}
    public List<ConsumoCRM> consumos(int id)throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){return clientes.consumos(c,id);}}
    public PerfilCliente perfil(int id)throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){return clientes.perfil(c,id);}}
    public void guardarPerfil(PerfilCliente p)throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){clientes.guardarPerfil(c,p);auditar(c,"CRM_PERFIL","perfil",p.getIdHuesped(),"Perfil actualizado");}}
    public List<PreferenciaHuesped> preferencias(int id)throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){return preferencias.listar(c,id);}}
    public void registrarPreferencia(PreferenciaHuesped p)throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){preferencias.insertar(c,p,usuario());auditar(c,"CRM_PREFERENCIA","preferencia",p.getIdHuesped(),p.getTipo());}}
    public List<SeguimientoCliente> seguimientos(int id)throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){return seguimientos.listar(c,id);}}
    public void registrarSeguimiento(SeguimientoCliente s)throws SQLException{Permisos.requerir("ADMINISTRADOR","RECEPCIONISTA");try(Connection c=ConexionBD.conectar()){seguimientos.insertar(c,s,usuario());auditar(c,"CRM_SEGUIMIENTO","seguimiento",s.getIdHuesped(),s.getTipo());}}
    private int usuario(){return SesionActual.getUsuario().getIdUsuario();}
    private void auditar(Connection c,String accion,String entidad,int id,String detalle)throws SQLException{auditoria.registrar(c,usuario(),accion,entidad,id,detalle);}
}
