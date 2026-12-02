package untrm.hotel_san_antonio.modelo.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import untrm.hotel_san_antonio.modelo.ClienteResumen;
import untrm.hotel_san_antonio.modelo.ClienteMetricas;
import untrm.hotel_san_antonio.modelo.PerfilCliente;
import untrm.hotel_san_antonio.modelo.EstadiaCRM;
import untrm.hotel_san_antonio.modelo.ConsumoCRM;

/** Consultas agregadas del CRM; cada bloque de historiales se agrega antes de unirlo. */
public class ClienteCRMDAO {
    private static final String BASE = "SELECT h.id_huesped, CONCAT(h.tipo_documento, ' ', h.num_documento) documento, "
            + "CONCAT(h.nombres, ' ', h.apellidos) nombre, h.telefono, h.email, "
            + "COALESCE(r.estadias,0) estadias, COALESCE(r.noches,0) noches, COALESCE(r.gasto,0) + COALESCE(v.gasto,0) gasto, "
            + "r.ultima_visita, COALESCE(p.puntos,0) puntos, n.nombre nivel "
            + "FROM huesped h "
            + "LEFT JOIN (SELECT id_huesped, COUNT(*) estadias, SUM(DATEDIFF(fecha_checkout,fecha_checkin)) noches, "
            + "SUM(monto_total) gasto, MAX(fecha_checkout) ultima_visita FROM reserva WHERE estado='FINALIZADA' GROUP BY id_huesped) r ON r.id_huesped=h.id_huesped "
            + "LEFT JOIN (SELECT id_huesped, SUM(total) gasto FROM venta_tienda WHERE estado='ACTIVA' GROUP BY id_huesped) v ON v.id_huesped=h.id_huesped "
            + "LEFT JOIN (SELECT id_huesped, SUM(CASE WHEN tipo_saldo='CANJEABLE' THEN puntos ELSE 0 END) puntos, "
            + "SUM(CASE WHEN tipo_saldo='CATEGORIA' OR referencia_unica NOT LIKE '%:CANJEABLE' THEN puntos ELSE 0 END) puntos_categoria "
            + "FROM crm_movimiento_puntos GROUP BY id_huesped) p ON p.id_huesped=h.id_huesped "
            + "LEFT JOIN crm_nivel n ON n.estado='ACTIVO' AND n.id_nivel=(SELECT n2.id_nivel FROM crm_nivel n2 WHERE n2.estado='ACTIVO' "
            + "AND n2.estadias_minimas <= COALESCE(r.estadias,0) AND n2.puntos_minimos <= COALESCE(p.puntos_categoria,0) ORDER BY n2.orden_nivel DESC LIMIT 1) ";
    private static final String LISTADO = BASE
            + " WHERE (? IS NULL OR ? = '' OR CONCAT(h.nombres,' ',h.apellidos,' ',h.num_documento,' ',"
            + "COALESCE(h.telefono,''),' ',COALESCE(h.email,'')) LIKE ?) ORDER BY nombre LIMIT ? OFFSET ?";

    public List<ClienteResumen> listar(Connection con, String texto, int limite, int desplazamiento) throws SQLException {
        List<ClienteResumen> lista = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(LISTADO)) {
            String criterio = texto == null ? null : texto.trim();
            String q = criterio == null || criterio.isEmpty() ? "" : "%" + criterio + "%";
            ps.setString(1, criterio);
            ps.setString(2, criterio);
            ps.setString(3, q);
            ps.setInt(4, limite);
            ps.setInt(5, desplazamiento);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int estadias = rs.getInt("estadias");
                    lista.add(new ClienteResumen(rs.getInt("id_huesped"), rs.getString("documento"), rs.getString("nombre"),
                            rs.getString("telefono"), rs.getString("email"), estadias, rs.getInt("noches"),
                            rs.getBigDecimal("gasto"), rs.getDate("ultima_visita") == null ? null : rs.getDate("ultima_visita").toLocalDate(),
                            segmento(estadias), rs.getString("nivel") == null ? "Sin nivel" : rs.getString("nivel"), rs.getInt("puntos")));
                }
            }
        }
        return lista;
    }

    public int contar(Connection con, String texto) throws SQLException {
        String sql = "SELECT COUNT(*) FROM huesped h WHERE ? IS NULL OR ?='' OR CONCAT(h.nombres,' ',h.apellidos,' ',h.num_documento,' ',COALESCE(h.telefono,''),' ',COALESCE(h.email,'')) LIKE ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            String q = texto == null ? "" : "%" + texto.trim() + "%";
            ps.setString(1, texto); ps.setString(2, texto); ps.setString(3, q);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }

    public ClienteMetricas metricas(Connection con) throws SQLException {
        String sql = "SELECT COUNT(*), SUM(est=0), SUM(est BETWEEN 3 AND 9), SUM(est>=10), "
                + "SUM(est>0 AND ultima IS NOT NULL AND ultima < DATE_SUB(CURRENT_DATE,INTERVAL 1 YEAR)) "
                + "FROM (SELECT h.id_huesped, COALESCE(r.estadias,0) est, r.ultima_visita ultima FROM huesped h "
                + "LEFT JOIN (SELECT id_huesped,COUNT(*) estadias,MAX(fecha_checkout) ultima_visita FROM reserva "
                + "WHERE estado='FINALIZADA' GROUP BY id_huesped) r ON r.id_huesped=h.id_huesped) x";
        try (PreparedStatement ps=con.prepareStatement(sql); ResultSet rs=ps.executeQuery()) { rs.next();
            return new ClienteMetricas(rs.getInt(1),rs.getInt(2),rs.getInt(3),rs.getInt(4),rs.getInt(5)); }
    }

    public ClienteResumen porId(Connection con, int id) throws SQLException {
        try (PreparedStatement ps=con.prepareStatement(BASE + " WHERE h.id_huesped=?")) { ps.setInt(1,id); try(ResultSet rs=ps.executeQuery()) {
            if (!rs.next()) return null; int estadias=rs.getInt("estadias");
            return new ClienteResumen(rs.getInt("id_huesped"),rs.getString("documento"),rs.getString("nombre"),rs.getString("telefono"),rs.getString("email"),estadias,rs.getInt("noches"),rs.getBigDecimal("gasto"),rs.getDate("ultima_visita")==null?null:rs.getDate("ultima_visita").toLocalDate(),segmento(estadias),rs.getString("nivel")==null?"Sin nivel":rs.getString("nivel"),rs.getInt("puntos"));
        }}
    }

    public List<EstadiaCRM> estancias(Connection c,int id)throws SQLException{List<EstadiaCRM> r=new ArrayList<>();String q="SELECT r.id_reserva,r.fecha_checkin,r.fecha_checkout,h.numero,t.nombre,DATEDIFF(r.fecha_checkout,r.fecha_checkin),r.monto_total,r.estado FROM reserva r JOIN habitacion h ON h.id_habitacion=r.id_habitacion JOIN tipo_habitacion t ON t.id_tipo=h.id_tipo WHERE r.id_huesped=? ORDER BY r.fecha_checkin DESC";try(PreparedStatement p=c.prepareStatement(q)){p.setInt(1,id);try(ResultSet s=p.executeQuery()){while(s.next())r.add(new EstadiaCRM(String.format("R-%04d",s.getInt(1)),s.getDate(2).toLocalDate(),s.getDate(3).toLocalDate(),s.getString(4),s.getString(5),s.getInt(6),s.getBigDecimal(7),s.getString(8)));}}return r;}
    public List<ConsumoCRM> consumos(Connection c,int id)throws SQLException{List<ConsumoCRM> r=new ArrayList<>();String q="SELECT v.fecha_venta,COALESCE(c.nombre,'Tienda'),COALESCE(p.nombre,'Consumo'),d.subtotal,IF(v.id_comprobante IS NULL,'PENDIENTE','PAGADO') FROM venta_tienda v JOIN detalle_venta d ON d.id_venta=v.id_venta JOIN producto p ON p.id_producto=d.id_producto LEFT JOIN categoria c ON c.id_categoria=p.id_categoria WHERE v.id_huesped=? ORDER BY v.fecha_venta DESC";try(PreparedStatement p=c.prepareStatement(q)){p.setInt(1,id);try(ResultSet s=p.executeQuery()){while(s.next())r.add(new ConsumoCRM(s.getTimestamp(1).toLocalDateTime().toLocalDate(),s.getString(2),s.getString(3),s.getBigDecimal(4),s.getString(5)));}}return r;}

    public PerfilCliente perfil(Connection con, int idHuesped) throws SQLException {
        String sql = "SELECT id_perfil,id_huesped,estado_participacion,canal_contacto,consentimiento_comercial,fecha_consentimiento,consentimiento_whatsapp,fecha_consentimiento_whatsapp,fecha_revocacion_whatsapp FROM crm_perfil WHERE id_huesped=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) { ps.setInt(1,idHuesped); try(ResultSet rs=ps.executeQuery()){
            return rs.next() ? new PerfilCliente(rs.getInt(1),rs.getInt(2),rs.getString(3),rs.getString(4),rs.getBoolean(5),
                    rs.getTimestamp(6)==null?null:rs.getTimestamp(6).toLocalDateTime(),rs.getBoolean(7),
                    rs.getTimestamp(8)==null?null:rs.getTimestamp(8).toLocalDateTime(),rs.getTimestamp(9)==null?null:rs.getTimestamp(9).toLocalDateTime()) : null; }}
        catch (SQLException e) {
            if (!esMigracionWhatsappPendiente(e)) throw e;
            String anterior="SELECT id_perfil,id_huesped,estado_participacion,canal_contacto,consentimiento_comercial,fecha_consentimiento FROM crm_perfil WHERE id_huesped=?";
            try(PreparedStatement ps=con.prepareStatement(anterior)){ps.setInt(1,idHuesped);try(ResultSet rs=ps.executeQuery()){return rs.next()?new PerfilCliente(rs.getInt(1),rs.getInt(2),rs.getString(3),rs.getString(4),rs.getBoolean(5),rs.getTimestamp(6)==null?null:rs.getTimestamp(6).toLocalDateTime()):null;}}
        }
    }

    public void guardarPerfil(Connection con, PerfilCliente p) throws SQLException {
        String sql = "INSERT INTO crm_perfil(id_huesped,estado_participacion,canal_contacto,consentimiento_comercial,fecha_consentimiento,consentimiento_whatsapp,fecha_consentimiento_whatsapp,fecha_revocacion_whatsapp) VALUES(?,?,?,?,?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE estado_participacion=VALUES(estado_participacion),canal_contacto=VALUES(canal_contacto),consentimiento_comercial=VALUES(consentimiento_comercial),fecha_consentimiento=VALUES(fecha_consentimiento),consentimiento_whatsapp=VALUES(consentimiento_whatsapp),fecha_consentimiento_whatsapp=VALUES(fecha_consentimiento_whatsapp),fecha_revocacion_whatsapp=VALUES(fecha_revocacion_whatsapp)";
        try (PreparedStatement ps=con.prepareStatement(sql)){ps.setInt(1,p.getIdHuesped());ps.setString(2,p.getEstadoParticipacion());ps.setString(3,p.getCanalContacto());
            ps.setBoolean(4,p.isConsentimientoComercial()); if(p.getFechaConsentimiento()==null)ps.setNull(5,java.sql.Types.TIMESTAMP);else ps.setTimestamp(5,java.sql.Timestamp.valueOf(p.getFechaConsentimiento()));
            ps.setBoolean(6,p.isConsentimientoWhatsapp()); if(p.getFechaConsentimientoWhatsapp()==null)ps.setNull(7,java.sql.Types.TIMESTAMP);else ps.setTimestamp(7,java.sql.Timestamp.valueOf(p.getFechaConsentimientoWhatsapp())); if(p.getFechaRevocacionWhatsapp()==null)ps.setNull(8,java.sql.Types.TIMESTAMP);else ps.setTimestamp(8,java.sql.Timestamp.valueOf(p.getFechaRevocacionWhatsapp())); ps.executeUpdate();}
        catch(SQLException e){
            if(!esMigracionWhatsappPendiente(e))throw e;
            String anterior="INSERT INTO crm_perfil(id_huesped,estado_participacion,canal_contacto,consentimiento_comercial,fecha_consentimiento) VALUES(?,?,?,?,?) ON DUPLICATE KEY UPDATE estado_participacion=VALUES(estado_participacion),canal_contacto=VALUES(canal_contacto),consentimiento_comercial=VALUES(consentimiento_comercial),fecha_consentimiento=VALUES(fecha_consentimiento)";
            try(PreparedStatement ps=con.prepareStatement(anterior)){ps.setInt(1,p.getIdHuesped());ps.setString(2,p.getEstadoParticipacion());ps.setString(3,p.getCanalContacto());ps.setBoolean(4,p.isConsentimientoComercial());if(p.getFechaConsentimiento()==null)ps.setNull(5,java.sql.Types.TIMESTAMP);else ps.setTimestamp(5,java.sql.Timestamp.valueOf(p.getFechaConsentimiento()));ps.executeUpdate();}
        }
    }

    private boolean esMigracionWhatsappPendiente(SQLException e){String m=e.getMessage()==null?"":e.getMessage().toLowerCase();return m.contains("consentimiento_whatsapp")||m.contains("fecha_consentimiento_whatsapp")||m.contains("fecha_revocacion_whatsapp");}

    public static String segmento(int estadias) { return estadias == 0 ? "Nuevo" : estadias >= 10 ? "VIP" : estadias >= 3 ? "Frecuente" : "Activo"; }
}
