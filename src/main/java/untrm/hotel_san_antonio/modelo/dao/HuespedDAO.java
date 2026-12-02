package untrm.hotel_san_antonio.modelo.dao;

import untrm.hotel_san_antonio.modelo.Huesped;
import untrm.hotel_san_antonio.modelo.conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class HuespedDAO {
    public Huesped buscarPorId(int id)throws SQLException{try(Connection c=ConexionBD.conectar()){return buscarPorId(c,id);}}
    public Huesped buscarPorId(Connection c,int id)throws SQLException{String q="SELECT * FROM huesped WHERE id_huesped=?";try(PreparedStatement p=c.prepareStatement(q)){p.setInt(1,id);try(ResultSet r=p.executeQuery()){if(r.next()){Huesped h=new Huesped(r.getString("tipo_documento"),r.getString("num_documento"),r.getString("nombres"),r.getString("apellidos"),r.getString("pais_procedencia"),r.getString("telefono"),r.getString("email"));h.setIdHuesped(r.getInt("id_huesped"));return h;}}}return null;}
    public void actualizarPerfil(Connection c,int id,String nombres,String apellidos,String telefono,String email)throws SQLException{String q="UPDATE huesped SET nombres=?,apellidos=?,telefono=?,email=? WHERE id_huesped=?";try(PreparedStatement p=c.prepareStatement(q)){p.setString(1,nombres);p.setString(2,apellidos);p.setString(3,telefono);p.setString(4,email);p.setInt(5,id);p.executeUpdate();}}

    public Huesped buscarPorDocumento(String tipoDocumento, String numDocumento) throws SQLException {
        try (Connection con = ConexionBD.conectar()) {
            return buscarPorDocumento(con, tipoDocumento, numDocumento);
        }
    }

    public Huesped buscarPorDocumento(Connection con, String tipoDocumento, String numDocumento) throws SQLException {
        return buscarPorDocumento(con, tipoDocumento, numDocumento, false);
    }

    public Huesped buscarPorDocumento(Connection con, String tipoDocumento, String numDocumento,
                                      boolean bloquear) throws SQLException {
        String sql = "SELECT * FROM huesped WHERE tipo_documento = ? AND num_documento = ?"
                + (bloquear ? " FOR UPDATE" : "");
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tipoDocumento);
            ps.setString(2, numDocumento);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Huesped h = new Huesped(
                            rs.getString("tipo_documento"),
                            rs.getString("num_documento"),
                            rs.getString("nombres"),
                            rs.getString("apellidos"),
                            rs.getString("pais_procedencia"),
                            rs.getString("telefono"),
                            rs.getString("email"));
                    h.setIdHuesped(rs.getInt("id_huesped"));
                    return h;
                }
            }
        }
        return null;
    }

    /** Inserta el huesped y devuelve el id generado. */
    public int insertar(Connection con, Huesped h) throws SQLException {
        String sql = "INSERT INTO huesped (tipo_documento, num_documento, nombres, apellidos, pais_procedencia, telefono, email) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, h.getTipoDocumento());
            ps.setString(2, h.getNumDocumento());
            ps.setString(3, h.getNombres());
            ps.setString(4, h.getApellidos());
            ps.setString(5, h.getPaisProcedencia());
            ps.setString(6, h.getTelefono());
            ps.setString(7, h.getEmail());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /**
     * Actualiza pais, telefono y correo de un huesped ya registrado. El pais en blanco (null) no se toca. Con
     * reemplazarContacto, el telefono y el correo quedan como se escribieron (en blanco = se borran); si no,
     * lo que viene en blanco se conserva.
     */
    public void actualizarContacto(Connection con, int idHuesped, String pais, String telefono, String email,
                                   boolean reemplazarContacto) throws SQLException {
        String sql = reemplazarContacto
                ? "UPDATE huesped SET pais_procedencia = COALESCE(?, pais_procedencia), telefono = ?, email = ? "
                  + "WHERE id_huesped = ?"
                : "UPDATE huesped SET pais_procedencia = COALESCE(?, pais_procedencia), "
                  + "telefono = COALESCE(?, telefono), email = COALESCE(?, email) WHERE id_huesped = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pais);
            ps.setString(2, telefono);
            ps.setString(3, email);
            ps.setInt(4, idHuesped);
            ps.executeUpdate();
        }
    }

    public boolean actualizarIdentidadVerificada(Connection con, Huesped local, Huesped verificado)
            throws SQLException {
        if (local.getNombres().equals(verificado.getNombres())
                && local.getApellidos().equals(verificado.getApellidos())) {
            return false;
        }
        String sql = "UPDATE huesped SET nombres = ?, apellidos = ? WHERE id_huesped = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, verificado.getNombres());
            ps.setString(2, verificado.getApellidos());
            ps.setInt(3, local.getIdHuesped());
            return ps.executeUpdate() == 1;
        }
    }
}
