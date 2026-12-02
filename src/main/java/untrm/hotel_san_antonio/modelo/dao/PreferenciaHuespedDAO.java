package untrm.hotel_san_antonio.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import untrm.hotel_san_antonio.modelo.PreferenciaHuesped;

public class PreferenciaHuespedDAO {
    public List<PreferenciaHuesped> listar(Connection c,int id) throws SQLException { List<PreferenciaHuesped> r=new ArrayList<>();
        try(PreparedStatement p=c.prepareStatement("SELECT id_preferencia,id_huesped,tipo,valor,observaciones,estado FROM crm_preferencia WHERE id_huesped=? ORDER BY fecha_registro DESC")){p.setInt(1,id);try(ResultSet s=p.executeQuery()){while(s.next())r.add(new PreferenciaHuesped(s.getInt(1),s.getInt(2),s.getString(3),s.getString(4),s.getString(5),s.getString(6)));}}return r;}
    public void insertar(Connection c,PreferenciaHuesped p,int usuario)throws SQLException{try(PreparedStatement s=c.prepareStatement("INSERT INTO crm_preferencia(id_huesped,tipo,valor,observaciones,id_usuario) VALUES(?,?,?,?,?)")){s.setInt(1,p.getIdHuesped());s.setString(2,p.getTipo());s.setString(3,p.getValor());s.setString(4,p.getObservaciones());s.setInt(5,usuario);s.executeUpdate();}}
    public boolean desactivar(Connection c,int id)throws SQLException{try(PreparedStatement s=c.prepareStatement("UPDATE crm_preferencia SET estado='INACTIVA' WHERE id_preferencia=?")){s.setInt(1,id);return s.executeUpdate()==1;}}
}
