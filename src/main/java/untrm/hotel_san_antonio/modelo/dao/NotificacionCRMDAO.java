package untrm.hotel_san_antonio.modelo.dao;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Persistencia de la outbox de Rewards. No realiza llamadas a proveedores externos. */
public class NotificacionCRMDAO {
    private record Nivel(int id, String nombre, int orden) { }

    /** Registra un ascenso y su evento WhatsApp en la misma transacción de puntos. */
    public void registrarAscenso(Connection c, int idHuesped, Integer idReserva,
            int usuario, String referenciaOperacion) throws SQLException {
        int puntosCategoria = puntosCategoria(c, idHuesped);
        int estadias = estadiasFinalizadas(c, idHuesped);
        Nivel nuevo = nivelElegible(c, puntosCategoria, estadias);
        if (nuevo == null) return;

        Nivel anterior = ultimoNivel(c, idHuesped);
        if (anterior != null && nuevo.id() == anterior.id()) return;

        String referencia = referenciaOperacion + ":RANGO:" + nuevo.id();
        String motivo = anterior == null ? "Asignación inicial de categoría" : "Ascenso por puntos confirmados";
        long idHistorial;
        String insertHistorial = "INSERT INTO crm_historial_rango(id_huesped,id_nivel_anterior,id_nivel_nuevo,"
                + "puntos_categoria,estadias_consideradas,referencia,motivo,id_usuario) VALUES(?,?,?,?,?,?,?,?)";
        try (PreparedStatement p = c.prepareStatement(insertHistorial, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            p.setInt(1, idHuesped);
            if (anterior == null) p.setNull(2, java.sql.Types.INTEGER); else p.setInt(2, anterior.id());
            p.setInt(3, nuevo.id()); p.setInt(4, puntosCategoria); p.setInt(5, estadiasFinalizadas(c, idHuesped));
            p.setString(6, referencia); p.setString(7, motivo); p.setInt(8, usuario); p.executeUpdate();
            try (ResultSet keys = p.getGeneratedKeys()) { if (!keys.next()) throw new SQLException("No se obtuvo el historial de categoría."); idHistorial = keys.getLong(1); }
        }

        // La primera asignación no es un ASCENSO; no genera WhatsApp.
        if (anterior == null || nuevo.orden() <= anterior.orden()) return;

        JsonObject payload = new JsonObject();
        payload.addProperty("nombre_hotel", "Hotel San Antonio");
        payload.addProperty("id_huesped", idHuesped);
        payload.addProperty("categoria_anterior", anterior.nombre());
        payload.addProperty("categoria_nueva", nuevo.nombre());
        payload.addProperty("puntos_disponibles", saldoCanjeable(c, idHuesped));
        payload.add("beneficios", beneficios(c, nuevo.id()));
        String idEvento = "ASCENSO_CATEGORIA:" + idHuesped + ":" + idHistorial;
        String insertNotificacion = "INSERT INTO crm_notificacion(id_evento,id_huesped,id_historial_rango,tipo_evento,"
                + "canal,estado,payload_json,fecha_creacion,fecha_programada,intentos,idempotency_key) "
                + "VALUES(?,?,?,?,?,'PENDIENTE',?,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,0,?) "
                + "ON DUPLICATE KEY UPDATE id_notificacion=id_notificacion";
        try (PreparedStatement p = c.prepareStatement(insertNotificacion)) {
            p.setString(1, idEvento); p.setInt(2, idHuesped); p.setLong(3, idHistorial);
            p.setString(4, "ASCENSO_CATEGORIA"); p.setString(5, "WHATSAPP");
            p.setString(6, payload.toString()); p.setString(7, idEvento + ":WHATSAPP"); p.executeUpdate();
        }
    }

    private int puntosCategoria(Connection c, int idHuesped) throws SQLException {
        String q = "SELECT COALESCE(SUM(CASE WHEN tipo_saldo='CATEGORIA' OR referencia_unica NOT LIKE '%:CANJEABLE' THEN puntos ELSE 0 END),0) FROM crm_movimiento_puntos WHERE id_huesped=?";
        try (PreparedStatement p=c.prepareStatement(q)) { p.setInt(1,idHuesped); try(ResultSet r=p.executeQuery()){r.next();return r.getInt(1);} }
    }
    private int saldoCanjeable(Connection c, int idHuesped) throws SQLException {
        try (PreparedStatement p=c.prepareStatement("SELECT COALESCE(SUM(puntos),0) FROM crm_movimiento_puntos WHERE id_huesped=? AND tipo_saldo='CANJEABLE'")) { p.setInt(1,idHuesped); try(ResultSet r=p.executeQuery()){r.next();return r.getInt(1);} }
    }
    private int estadiasFinalizadas(Connection c, int idHuesped) throws SQLException {
        try (PreparedStatement p=c.prepareStatement("SELECT COUNT(*) FROM reserva WHERE id_huesped=? AND estado='FINALIZADA'")) { p.setInt(1,idHuesped); try(ResultSet r=p.executeQuery()){r.next();return r.getInt(1);} }
    }
    private Nivel nivelElegible(Connection c, int puntos, int estadias) throws SQLException {
        String q="SELECT id_nivel,nombre,orden_nivel FROM crm_nivel WHERE estado='ACTIVO' AND puntos_minimos<=? AND estadias_minimas<=? ORDER BY orden_nivel DESC LIMIT 1";
        try(PreparedStatement p=c.prepareStatement(q)){p.setInt(1,puntos);p.setInt(2,estadias);try(ResultSet r=p.executeQuery()){return r.next()?new Nivel(r.getInt(1),r.getString(2),r.getInt(3)):null;}}
    }
    private Nivel ultimoNivel(Connection c, int idHuesped) throws SQLException {
        String q="SELECT n.id_nivel,n.nombre,n.orden_nivel FROM crm_historial_rango h JOIN crm_nivel n ON n.id_nivel=h.id_nivel_nuevo WHERE h.id_huesped=? ORDER BY h.fecha_cambio DESC,h.id_historial DESC LIMIT 1";
        try(PreparedStatement p=c.prepareStatement(q)){p.setInt(1,idHuesped);try(ResultSet r=p.executeQuery()){return r.next()?new Nivel(r.getInt(1),r.getString(2),r.getInt(3)):null;}}
    }
    private JsonArray beneficios(Connection c, int idNivel) throws SQLException {
        JsonArray lista=new JsonArray();
        String q="SELECT nombre,descripcion,condiciones,valor,puntos_requeridos FROM crm_beneficio WHERE id_nivel=? AND estado='ACTIVO' AND fecha_inicio<=CURRENT_DATE AND (fecha_vencimiento IS NULL OR fecha_vencimiento>=CURRENT_DATE) ORDER BY nombre";
        try(PreparedStatement p=c.prepareStatement(q)){p.setInt(1,idNivel);try(ResultSet r=p.executeQuery()){while(r.next()){JsonObject b=new JsonObject();b.addProperty("nombre",r.getString(1));b.addProperty("descripcion",r.getString(2));b.addProperty("condiciones",r.getString(3));BigDecimal valor=r.getBigDecimal(4);if(valor!=null)b.addProperty("valor",valor);b.addProperty("puntos_requeridos",r.getInt(5));lista.add(b);}}}
        return lista;
    }
}
