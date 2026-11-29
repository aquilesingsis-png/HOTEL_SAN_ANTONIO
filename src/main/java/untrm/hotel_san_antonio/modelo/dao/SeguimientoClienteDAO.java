package untrm.hotel_san_antonio.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import untrm.hotel_san_antonio.modelo.SeguimientoCliente;

public class SeguimientoClienteDAO {
    public List<SeguimientoCliente> listar(Connection c,int id)throws SQLException{List<SeguimientoCliente>r=new ArrayList<>();String q="SELECT id_seguimiento,id_huesped,tipo,canal,descripcion,resultado,proxima_fecha,estado,fecha_registro FROM crm_seguimiento WHERE id_huesped=? ORDER BY fecha_registro DESC";try(PreparedStatement p=c.prepareStatement(q)){p.setInt(1,id);try(ResultSet s=p.executeQuery()){while(s.next())r.add(new SeguimientoCliente(s.getInt(1),s.getInt(2),s.getString(3),s.getString(4),s.getString(5),s.getString(6),s.getDate(7)==null?null:s.getDate(7).toLocalDate(),s.getString(8),s.getTimestamp(9).toLocalDateTime()));}}return r;}
    public void insertar(Connection c,SeguimientoCliente x,int usuario)throws SQLException{String q="INSERT INTO crm_seguimiento(id_huesped,tipo,canal,descripcion,resultado,proxima_fecha,estado,id_usuario) VALUES(?,?,?,?,?,?,?,?)";try(PreparedStatement p=c.prepareStatement(q)){p.setInt(1,x.getIdHuesped());p.setString(2,x.getTipo());p.setString(3,x.getCanal());p.setString(4,x.getDescripcion());p.setString(5,x.getResultado());if(x.getProximaFecha()==null)p.setNull(6,java.sql.Types.DATE);else p.setDate(6,java.sql.Date.valueOf(x.getProximaFecha()));p.setString(7,x.getEstado());p.setInt(8,usuario);p.executeUpdate();}}
}
