package untrm.hotel_san_antonio.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import untrm.hotel_san_antonio.modelo.Beneficio;
import untrm.hotel_san_antonio.modelo.BeneficioCliente;

public class BeneficioDAO {
    public List<Beneficio> listarActivos(Connection c)throws SQLException{List<Beneficio>r=new ArrayList<>();String q="SELECT id_beneficio,nombre,descripcion,tipo_beneficio,id_nivel,puntos_requeridos,valor,fecha_inicio,fecha_vencimiento,estado FROM crm_beneficio WHERE estado='ACTIVO' AND fecha_inicio<=CURDATE() AND (fecha_vencimiento IS NULL OR fecha_vencimiento>=CURDATE()) ORDER BY puntos_requeridos,nombre";try(PreparedStatement p=c.prepareStatement(q);ResultSet s=p.executeQuery()){while(s.next())r.add(new Beneficio(s.getInt(1),s.getString(2),s.getString(3),s.getString(4),(Integer)s.getObject(5),s.getInt(6),s.getBigDecimal(7),s.getDate(8).toLocalDate(),s.getDate(9)==null?null:s.getDate(9).toLocalDate(),s.getString(10)));}return r;}
    public void asignar(Connection c,int huesped,int beneficio,int puntos,java.sql.Date vencimiento,int usuario,String motivo)throws SQLException{String q="INSERT INTO crm_beneficio_cliente(id_huesped,id_beneficio,puntos_utilizados,fecha_vencimiento,id_usuario,motivo) VALUES(?,?,?,?,?,?)";try(PreparedStatement p=c.prepareStatement(q)){p.setInt(1,huesped);p.setInt(2,beneficio);p.setInt(3,puntos);p.setDate(4,vencimiento);p.setInt(5,usuario);p.setString(6,motivo);p.executeUpdate();}}
    public List<BeneficioCliente> delCliente(Connection c,int huesped)throws SQLException{List<BeneficioCliente>r=new ArrayList<>();String q="SELECT id_asignacion,id_huesped,id_beneficio,puntos_utilizados,estado,fecha_vencimiento FROM crm_beneficio_cliente WHERE id_huesped=? ORDER BY fecha_asignacion DESC";try(PreparedStatement p=c.prepareStatement(q)){p.setInt(1,huesped);try(ResultSet s=p.executeQuery()){while(s.next())r.add(new BeneficioCliente(s.getLong(1),s.getInt(2),s.getInt(3),s.getInt(4),s.getString(5),s.getDate(6)==null?null:s.getDate(6).toLocalDate()));}}return r;}
}
