package untrm.hotel_san_antonio.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import untrm.hotel_san_antonio.modelo.CredencialQR;

public class CredencialQRDAO {
    public CredencialQR activa(Connection c, int idHuesped, boolean bloquear) throws SQLException {
        String sql = "SELECT id_credencial,id_huesped,estado,fecha_emision,fecha_revocacion,ultima_utilizacion "
                + "FROM crm_credencial_qr WHERE id_huesped=? AND estado='ACTIVA'"
                + (bloquear ? " FOR UPDATE" : "");
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, idHuesped);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? leer(r) : null;
            }
        }
    }

    public CredencialQR porHash(Connection c, String hash) throws SQLException {
        String sql = "SELECT id_credencial,id_huesped,estado,fecha_emision,fecha_revocacion,ultima_utilizacion "
                + "FROM crm_credencial_qr WHERE hash_token=? AND estado='ACTIVA'";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, hash);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? leer(r) : null;
            }
        }
    }

    public long insertar(Connection c, int idHuesped, String hash, int usuario) throws SQLException {
        String sql = "INSERT INTO crm_credencial_qr(id_huesped,hash_token,id_usuario_emision) VALUES(?,?,?)";
        try (PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            p.setInt(1, idHuesped);
            p.setString(2, hash);
            p.setInt(3, usuario);
            p.executeUpdate();
            try (ResultSet r = p.getGeneratedKeys()) {
                if (!r.next()) throw new SQLException("No se pudo obtener la credencial QR generada.");
                return r.getLong(1);
            }
        }
    }

    public void registrarUso(Connection c, long id) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(
                "UPDATE crm_credencial_qr SET ultima_utilizacion=CURRENT_TIMESTAMP WHERE id_credencial=?")) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }

    public void revocar(Connection c, int idHuesped, int usuario, String motivo) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(
                "UPDATE crm_credencial_qr SET estado='REVOCADA',fecha_revocacion=CURRENT_TIMESTAMP,"
                        + "motivo_revocacion=? WHERE id_huesped=? AND estado='ACTIVA'")) {
            p.setString(1, motivo);
            p.setInt(2, idHuesped);
            p.executeUpdate();
        }
    }

    private CredencialQR leer(ResultSet r) throws SQLException {
        return new CredencialQR(r.getLong(1), r.getInt(2), r.getString(3),
                timestamp(r, 4), timestamp(r, 5), timestamp(r, 6));
    }

    private LocalDateTime timestamp(ResultSet r, int index) throws SQLException {
        var value = r.getTimestamp(index);
        return value == null ? null : value.toLocalDateTime();
    }
}
