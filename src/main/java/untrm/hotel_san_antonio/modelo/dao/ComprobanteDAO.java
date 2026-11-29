package untrm.hotel_san_antonio.modelo.dao;

import untrm.hotel_san_antonio.modelo.Comprobante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;

public class ComprobanteDAO {

    private static final String SELECT_COMPROBANTE = "SELECT c.*, CONCAT(u.nombre, ' ', u.apellido) AS emitido_por, "
            + "CONCAT(ua.nombre, ' ', ua.apellido) AS anulado_por FROM comprobante c "
            + "JOIN usuario u ON u.id_usuario = c.id_usuario "
            + "LEFT JOIN usuario ua ON ua.id_usuario = c.id_usuario_anula WHERE ";
    private static final String SELECT_POR_NUMERO = SELECT_COMPROBANTE + "c.numero = ?";
    private static final String SELECT_POR_ID = SELECT_COMPROBANTE + "c.id_comprobante = ?";

    private static final java.util.Map<String, String> SERIE = java.util.Map.of(
            "BOLETA", "B001",
            "FACTURA", "F001",
            "NOTA_VENTA", "NV001"
    );

    /**
     * Intenta reservar el turno para emitir en la serie de ese tipo: una sola persona a la vez toma el siguiente
     * numero (aunque sea desde otra PC); las demas esperan hasta 10 segundos. Devuelve false si no lo consiguio.
     * Se suelta con liberarSerie.
     */
    public boolean tomarSerie(Connection con, String tipo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT GET_LOCK(?, 10)")) {
            ps.setString(1, "hotel_comprobante_" + tipo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) == 1;
            }
        }
    }

    /** Suelta el turno de la serie (si no se tenia, no pasa nada). */
    public void liberarSerie(Connection con, String tipo) {
        try (PreparedStatement ps = con.prepareStatement("SELECT RELEASE_LOCK(?)")) {
            ps.setString(1, "hotel_comprobante_" + tipo);
            ps.executeQuery().close();
        } catch (SQLException ignorado) {
            // al cerrarse la conexion el turno se suelta igual
        }
    }

    /**
     * Siguiente numero correlativo de la serie de ese tipo (ej. "B001-000002"): el numero mas alto emitido mas uno.
     * Se toma el mayor NUMERO de la serie (no el ultimo id), porque los ids no siempre van en el mismo orden que
     * los numeros (por ejemplo, en una base con datos cargados en bloque) y asi nunca se repite uno ya usado.
     * Se llama con el turno de la serie ya tomado; la lectura con bloqueo trae siempre el dato mas reciente.
     */
    public String generarNumero(Connection con, String tipo) throws SQLException {
        String serie = SERIE.getOrDefault(tipo, "X001");
        String sql = "SELECT numero FROM comprobante WHERE tipo = ? AND numero LIKE ? "
                + "ORDER BY numero DESC LIMIT 1 FOR UPDATE";
        int ultimo = 0;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tipo);
            ps.setString(2, serie + "-%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String numero = rs.getString(1);
                    ultimo = Integer.parseInt(numero.substring(numero.lastIndexOf('-') + 1));
                }
            }
        }
        return serie + "-" + String.format("%06d", ultimo + 1);
    }

    /** Numero del comprobante vigente (no anulado) de esa estadia, o null si todavia no tiene. */
    public String numeroDeReserva(Connection con, int idReserva) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT numero FROM comprobante WHERE id_reserva = ? AND estado = 'EMITIDO' LIMIT 1")) {
            ps.setInt(1, idReserva);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    /** Un comprobante por su numero (ej. "B001-000009"), o null si no existe. */
    public Comprobante buscarPorNumero(Connection con, String numero) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT_POR_NUMERO)) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs) : null;
            }
        }
    }

    /** Un comprobante por su id, o null si no existe. */
    public Comprobante buscarPorId(Connection con, int idComprobante) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT_POR_ID)) {
            ps.setInt(1, idComprobante);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs) : null;
            }
        }
    }

    private Comprobante leer(ResultSet rs) throws SQLException {
                Comprobante c = new Comprobante();
                c.setIdComprobante(rs.getInt("id_comprobante"));
                int idReserva = rs.getInt("id_reserva");
                c.setIdReserva(rs.wasNull() ? null : idReserva);
                c.setIdUsuario(rs.getInt("id_usuario"));
                c.setTipo(rs.getString("tipo"));
                c.setNumero(rs.getString("numero"));
                c.setFechaEmision(rs.getTimestamp("fecha_emision").toLocalDateTime());
                c.setMontoTotal(rs.getBigDecimal("monto_total"));
                c.setClienteTipoDoc(rs.getString("cliente_tipo_doc"));
                c.setClienteDocumento(rs.getString("cliente_documento"));
                c.setClienteNombre(rs.getString("cliente_nombre"));
                c.setClienteDireccion(rs.getString("cliente_direccion"));
                c.setSubtotal(rs.getBigDecimal("subtotal"));
                c.setIgv(rs.getBigDecimal("igv"));
                c.setEmitidoPor(rs.getString("emitido_por"));
                c.setEstado(rs.getString("estado"));
                Timestamp anulado = rs.getTimestamp("fecha_anulacion");
                c.setFechaAnulacion(anulado == null ? null : anulado.toLocalDateTime());
                c.setMotivoAnulacion(rs.getString("motivo_anulacion"));
                c.setAnuladoPor(rs.getString("anulado_por"));
                return c;
    }

    /** Reserva la fila del comprobante hasta terminar la transaccion (dos personas no lo anulan a la vez). */
    public boolean bloquear(Connection con, int idComprobante) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT id_comprobante FROM comprobante WHERE id_comprobante = ? FOR UPDATE")) {
            ps.setInt(1, idComprobante);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Anula el comprobante (no se borra y su numero no se vuelve a usar): queda quien lo anulo, cuando y por que.
     *
     * @return false si ya estaba anulado
     */
    public boolean anular(Connection con, int idComprobante, int idUsuario, String motivo) throws SQLException {
        String sql = "UPDATE comprobante SET estado = 'ANULADO', fecha_anulacion = NOW(), id_usuario_anula = ?, "
                + "motivo_anulacion = ? WHERE id_comprobante = ? AND estado = 'EMITIDO'";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setString(2, motivo);
            ps.setInt(3, idComprobante);
            return ps.executeUpdate() == 1;
        }
    }

    /** Inserta el comprobante (con el cliente y el desglose) y devuelve el id generado. */
    public int insertar(Connection con, Comprobante c) throws SQLException {
        String sql = "INSERT INTO comprobante (id_reserva, id_usuario, tipo, numero, monto_total, cliente_tipo_doc, "
                + "cliente_documento, cliente_nombre, cliente_direccion, subtotal, igv) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (c.getIdReserva() == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, c.getIdReserva());
            }
            ps.setInt(2, c.getIdUsuario());
            ps.setString(3, c.getTipo());
            ps.setString(4, c.getNumero());
            ps.setBigDecimal(5, c.getMontoTotal());
            ps.setString(6, c.getClienteTipoDoc());
            ps.setString(7, c.getClienteDocumento());
            ps.setString(8, c.getClienteNombre());
            ps.setString(9, c.getClienteDireccion());
            ps.setBigDecimal(10, c.getSubtotal());
            ps.setBigDecimal(11, c.getIgv());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
