package untrm.hotel_san_antonio.modelo.servicio;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;
import untrm.hotel_san_antonio.modelo.HistorialNotificacion;
import untrm.hotel_san_antonio.modelo.WhatsAppConfig;
import untrm.hotel_san_antonio.modelo.conexion.ConexionBD;
import untrm.hotel_san_antonio.modelo.dao.WhatsAppConfigDAO;
import untrm.hotel_san_antonio.modelo.dao.AuditoriaDAO;
import untrm.hotel_san_antonio.modelo.seguridad.Permisos;
import untrm.hotel_san_antonio.modelo.seguridad.SesionActual;
import untrm.hotel_san_antonio.modelo.util.Registro;

/** Operaciones administrativas de WhatsApp Rewards. Nunca contiene tokens. */
public class WhatsAppConfigService {
    private final WhatsAppConfigDAO dao = new WhatsAppConfigDAO();
    private final AuditoriaDAO auditoria = new AuditoriaDAO();
    private int usuario() { return SesionActual.getUsuario().getIdUsuario(); }

    public WhatsAppConfig obtener() throws SQLException {
        Permisos.requerir("ADMINISTRADOR");
        try (Connection c = ConexionBD.conectar()) { return dao.obtener(c); }
    }

    public void guardar(WhatsAppConfig x) throws SQLException {
        Permisos.requerir("ADMINISTRADOR");
        if (x == null || !("PRUEBA".equals(x.modo()) || "PRODUCCION".equals(x.modo())))
            throw new IllegalArgumentException("Modo inválido.");
        if ("PRODUCCION".equals(x.modo()) && x.activo())
            throw new IllegalStateException("La activación de producción requiere validación administrativa.");
        if (x.intervaloMinutos() < 1 || x.maxIntentos() < 1 || x.maxIntentos() > 10)
            throw new IllegalArgumentException("Intervalo o máximo de intentos inválido.");
        try (Connection c = ConexionBD.conectar()) { dao.guardar(c, x, usuario()); }
    }

    public List<String[]> numerosPrueba() throws SQLException {
        Permisos.requerir("ADMINISTRADOR");
        try (Connection c = ConexionBD.conectar()) { return dao.numerosPrueba(c); }
    }

    public void agregarNumero(String nombre, String telefono) throws SQLException {
        Permisos.requerir("ADMINISTRADOR");
        String t = telefono == null ? "" : telefono.replaceAll("[^+0-9]", "");
        if (nombre == null || nombre.isBlank() || !t.matches("\\+[1-9][0-9]{7,14}"))
            throw new IllegalArgumentException("Indique un nombre y un teléfono internacional válido.");
        try (Connection c = ConexionBD.conectar()) { dao.agregarNumero(c, nombre.trim(), t, usuario()); }
    }

    public void cambiarNumero(String telefono, boolean activo) throws SQLException {
        Permisos.requerir("ADMINISTRADOR");
        try (Connection c = ConexionBD.conectar()) { dao.cambiarNumero(c, telefono, activo, usuario()); }
    }

    public void editarNumero(String original, String nombre, String telefono, boolean activo, String autorizacion) throws SQLException {
        Permisos.requerir("ADMINISTRADOR");
        String t = telefono == null ? "" : telefono.replaceAll("[^+0-9]", "");
        if (nombre == null || nombre.isBlank() || !t.matches("\\+[1-9][0-9]{7,14}")
                || !("PENDIENTE".equals(autorizacion) || "AUTORIZADO".equals(autorizacion) || "RECHAZADO".equals(autorizacion)))
            throw new IllegalArgumentException("Indique un nombre y un teléfono internacional válido.");
        try (Connection c = ConexionBD.conectar()) { c.setAutoCommit(false); try { if ("AUTORIZADO".equals(autorizacion) && !dao.estaAutorizado(c, original)) throw new IllegalStateException("La autorización Meta se confirma únicamente con el botón Confirmar autorización Meta."); int id = dao.editarNumero(c, original, nombre.trim(), t, activo, autorizacion, usuario()); auditoria.registrar(c, usuario(), "WHATSAPP_DESTINATARIO_EDITAR", "crm_whatsapp_numeros_prueba", id, "Edición de destinatario y estado de autorización"); c.commit(); } catch (SQLException | RuntimeException e) { c.rollback(); throw e; } }
    }

    public void confirmarAutorizacion(String telefono) throws SQLException {
        Permisos.requerir("ADMINISTRADOR");
        try (Connection c = ConexionBD.conectar()) { c.setAutoCommit(false); try {
            WhatsAppConfig config = dao.obtener(c);
            if (config == null || !"PRUEBA".equals(config.modo()))
                throw new IllegalStateException("La confirmación manual solo está permitida en modo PRUEBA.");
            int id = dao.confirmarAutorizacion(c, telefono, usuario());
            auditoria.registrar(c, usuario(), "WHATSAPP_DESTINATARIO_AUTORIZAR", "crm_whatsapp_numeros_prueba", id, "Confirmación manual posterior a comprobación en Meta");
            c.commit();
        } catch (SQLException | RuntimeException e) { c.rollback(); throw e; } }
    }

    /** Encola un solo envío real de prueba; n8n lo procesa con la configuración PRUEBA existente. */
    public void encolarMensajePrueba(String telefono) throws SQLException {
        Permisos.requerir("ADMINISTRADOR");
        String t = telefono == null ? "" : telefono.replaceAll("[^+0-9]", "");
        if (!t.matches("\\+[1-9][0-9]{7,14}")) throw new IllegalArgumentException("El teléfono seleccionado no es válido.");
        try (Connection c = ConexionBD.conectar()) {
            c.setAutoCommit(false);
            try {
                WhatsAppConfig config = dao.obtener(c);
                if (config == null || !"PRUEBA".equals(config.modo())) throw new IllegalStateException("El envío de prueba solo está permitido en modo PRUEBA.");
                if (!"hello_world".equalsIgnoreCase(config.plantillaPrueba()) || !"en_US".equalsIgnoreCase(config.idiomaPrueba()))
                    throw new IllegalStateException("La prueba requiere la plantilla hello_world en_US.");
                int idHuesped = dao.huespedAutorizadoParaPrueba(c, t);
                String evento = "PRUEBA_WHATSAPP:" + java.util.UUID.randomUUID();
                String q = "INSERT INTO crm_notificacion(id_evento,id_huesped,tipo_evento,canal,estado,payload_json,idempotency_key) VALUES(?,?,?,'WHATSAPP','PENDIENTE',CAST(? AS JSON),?)";
                try (PreparedStatement p = c.prepareStatement(q)) {
                    p.setString(1, evento); p.setInt(2, idHuesped); p.setString(3, "PRUEBA_INTEGRACION");
                    p.setString(4, "{\"categoria_anterior\":\"Prueba\",\"categoria_nueva\":\"Prueba\",\"puntos_disponibles\":0,\"beneficios\":[]}"); p.setString(5, evento); p.executeUpdate();
                }
                auditoria.registrar(c, usuario(), "WHATSAPP_PRUEBA_ENCOLAR", "crm_notificacion", idHuesped, "Envío individual de prueba encolado para " + t);
                c.commit();
            } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
        }
    }

    public List<HistorialNotificacion> historial(String estado, String texto) throws SQLException {
        Permisos.requerir("ADMINISTRADOR");
        String filtroEstado = estado == null ? "" : estado.trim();
        String filtroTexto = texto == null ? "" : texto.trim();
        String q = "SELECT n.id_notificacion,n.id_huesped,COALESCE(CONCAT_WS(' ',h.nombres,h.apellidos),CONCAT('Huésped #',n.id_huesped)), "
                + "COALESCE(JSON_UNQUOTE(JSON_EXTRACT(n.payload_json,'$.categoria_anterior')),''), "
                + "COALESCE(JSON_UNQUOTE(JSON_EXTRACT(n.payload_json,'$.categoria_nueva')),''), "
                + "COALESCE(h.telefono,''),n.tipo_evento,n.estado,n.fecha_creacion,n.fecha_envio,n.fecha_entrega,n.intentos,n.identificador_proveedor,n.ultimo_error_sanitizado "
                + "FROM crm_notificacion n LEFT JOIN huesped h ON h.id_huesped=n.id_huesped LEFT JOIN crm_perfil p ON p.id_huesped=n.id_huesped "
                + "WHERE (?='' OR n.estado=?) AND (?='' OR CONCAT_WS(' ',h.nombres,h.apellidos) LIKE ?) ORDER BY n.fecha_creacion DESC LIMIT 500";
        List<HistorialNotificacion> salida = new ArrayList<>();
        try (Connection c = ConexionBD.conectar(); PreparedStatement p = c.prepareStatement(q)) {
            p.setString(1, filtroEstado); p.setString(2, filtroEstado); p.setString(3, filtroTexto); p.setString(4, "%" + filtroTexto + "%");
            try (java.sql.ResultSet r = p.executeQuery()) { while (r.next()) salida.add(new HistorialNotificacion(r.getLong(1),r.getInt(2),r.getString(3),r.getString(4),r.getString(5),r.getString(6),r.getString(7),r.getString(8),r.getTimestamp(9)==null?null:r.getTimestamp(9).toLocalDateTime(),r.getTimestamp(10)==null?null:r.getTimestamp(10).toLocalDateTime(),r.getTimestamp(11)==null?null:r.getTimestamp(11).toLocalDateTime(),r.getInt(12),r.getString(13),r.getString(14))); }
        }
        return salida;
    }

    /** Indicadores del panel Rewards: derivados exclusivamente de la outbox persistente. */
    public int[] metricas() throws SQLException {
        Permisos.requerir("ADMINISTRADOR");
        String q = "SELECT "
                + "COALESCE(SUM(estado IN ('ACEPTADA','ENTREGADA')),0),"
                + "COALESCE(SUM(estado='ENTREGADA'),0),"
                + "COALESCE(SUM(estado IN ('PENDIENTE','PROCESANDO')),0),"
                + "COALESCE(SUM(estado IN ('ERROR_TEMPORAL','ERROR_PERMANENTE','RESULTADO_INCIERTO','CANCELADA')),0) "
                + "FROM crm_notificacion WHERE canal='WHATSAPP'";
        try (Connection c = ConexionBD.conectar(); PreparedStatement p = c.prepareStatement(q); java.sql.ResultSet r = p.executeQuery()) {
            r.next();
            return new int[]{r.getInt(1), r.getInt(2), r.getInt(3), r.getInt(4)};
        }
    }

    /** Comprueba Aiven y n8n sin incluir secretos en el resultado. */
    public String diagnostico() {
        Permisos.requerir("ADMINISTRADOR");
        StringBuilder r = new StringBuilder();
        try (Connection c = ConexionBD.conectar()) {
            r.append("Aiven: conectado (TLS) · ").append(c.getCatalog());
        } catch (Exception e) {
            String detalle = mensajeSeguro(e);
            Registro.fallo("WhatsAppConfigService.diagnostico.aiven: " + detalle, new IllegalStateException(detalle));
            r.append("Aiven: error · ").append(detalle);
        }
        r.append("\n").append(estadoN8n());
        return r.toString();
    }

    /** Verifica el endpoint local sin heredar proxy ni ocultar el motivo técnico. */
    private String estadoN8n() {
        HttpURLConnection conexion = null;
        try {
            URL url = URI.create("http://127.0.0.1:5678/healthz").toURL();
            conexion = (HttpURLConnection) url.openConnection(Proxy.NO_PROXY);
            conexion.setRequestMethod("GET");
            conexion.setConnectTimeout(3000);
            conexion.setReadTimeout(5000);
            conexion.setInstanceFollowRedirects(false);
            conexion.setUseCaches(false);
            int codigo = conexion.getResponseCode();
            String cuerpo = leerCuerpo(codigo >= 400 ? conexion.getErrorStream() : conexion.getInputStream());
            String estado = extraerEstadoHealth(cuerpo);
            if (codigo == 200 && (estado.isBlank() || "ok".equalsIgnoreCase(estado) || "healthy".equalsIgnoreCase(estado))) {
                return "n8n: conectado (127.0.0.1:5678) · HTTP 200 · estado=" + (estado.isBlank() ? "respuesta válida" : estado);
            }
            String detalle = "HTTP " + codigo + (estado.isBlank() ? "" : " · estado=" + estado);
            Registro.fallo("WhatsAppConfigService.diagnostico.n8n: " + detalle, new IllegalStateException(detalle));
            return "n8n: respuesta no válida · " + detalle;
        } catch (Exception e) {
            String detalle = mensajeSeguro(e);
            Registro.fallo("WhatsAppConfigService.diagnostico.n8n: " + detalle, new IllegalStateException(detalle));
            return "n8n: no disponible · " + detalle;
        } finally {
            if (conexion != null) conexion.disconnect();
        }
    }

    private String leerCuerpo(InputStream entrada) throws java.io.IOException {
        if (entrada == null) return "";
        try (InputStream in = entrada; BufferedReader lector = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            StringBuilder cuerpo = new StringBuilder(); String linea;
            while ((linea = lector.readLine()) != null && cuerpo.length() < 2000) cuerpo.append(linea);
            return cuerpo.toString();
        }
    }

    private String extraerEstadoHealth(String cuerpo) {
        if (cuerpo == null) return "";
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\\"status\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"", java.util.regex.Pattern.CASE_INSENSITIVE).matcher(cuerpo);
        return m.find() ? m.group(1) : "";
    }

    /** Meta no puede verificarse desde JavaFX porque el bearer permanece gestionado exclusivamente por n8n. */
    public String verificarCuentaMeta() throws SQLException {
        Permisos.requerir("ADMINISTRADOR");
        WhatsAppConfig c = obtener();
        if (c == null) return "Meta: no verificable · no existe configuración WhatsApp.";
        if (c.phoneNumberId() == null || c.phoneNumberId().isBlank() || c.wabaId() == null || c.wabaId().isBlank())
            return "Meta: no verificable · faltan Phone Number ID o WABA ID.";
        return "Meta: no verificable desde JavaFX · la credencial " + c.referenciaCredencial() + " permanece gestionada en n8n.";
    }

    private String mensajeSeguro(Exception e) {
        String m = e.getMessage();
        if (m == null || m.isBlank()) return e.getClass().getSimpleName();
        return m.replaceAll("(?i)(password|token|secret|key)=[^& ]+", "$1=<redacted>")
                .replaceAll("(?i)Bearer\\s+[A-Za-z0-9._~-]+", "Bearer <redacted>")
                .replaceAll("[\\r\\n]+", " ");
    }
}
