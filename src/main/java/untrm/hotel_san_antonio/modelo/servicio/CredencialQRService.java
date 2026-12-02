package untrm.hotel_san_antonio.modelo.servicio;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Base64;
import untrm.hotel_san_antonio.modelo.CredencialQR;
import untrm.hotel_san_antonio.modelo.conexion.ConexionBD;
import untrm.hotel_san_antonio.modelo.dao.AuditoriaDAO;
import untrm.hotel_san_antonio.modelo.dao.CredencialQRDAO;
import untrm.hotel_san_antonio.modelo.seguridad.Permisos;
import untrm.hotel_san_antonio.modelo.seguridad.SesionActual;

/** Emisión y validación de credenciales QR opacas; el token nunca se guarda en texto plano. */
public class CredencialQRService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String PREFIJO = "HSA:1:";
    private final CredencialQRDAO dao = new CredencialQRDAO();
    private final AuditoriaDAO auditoria = new AuditoriaDAO();

    public record Emision(CredencialQR credencial, String contenidoQR) { }

    public void afiliar(int idHuesped) throws SQLException {
        Permisos.requerir("ADMINISTRADOR", "RECEPCIONISTA");
        try (var c = ConexionBD.conectar()) {
            c.setAutoCommit(false);
            try {
                try (var p = c.prepareStatement("INSERT INTO crm_perfil(id_huesped,estado_participacion) "
                        + "VALUES(?,'ACTIVO') ON DUPLICATE KEY UPDATE estado_participacion='ACTIVO'")) {
                    p.setInt(1, idHuesped);
                    p.executeUpdate();
                }
                auditoria.registrar(c, usuario(), "CRM_AFILIAR", "crm_perfil", idHuesped,
                        "Afiliación a San Antonio Rewards");
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public Emision emitir(int idHuesped) throws SQLException {
        Permisos.requerir("ADMINISTRADOR", "RECEPCIONISTA");
        String token = generarToken();
        try (var c = ConexionBD.conectar()) {
            c.setAutoCommit(false);
            try {
                if (dao.activa(c, idHuesped, true) != null) {
                    throw new IllegalStateException("El huésped ya tiene una tarjeta Rewards activa.");
                }
                asegurarAfiliacion(c, idHuesped);
                long id = dao.insertar(c, idHuesped, hash(token), usuario());
                auditoria.registrar(c, usuario(), "CRM_QR_EMITIR", "crm_credencial_qr", (int) id,
                        "Credencial QR emitida");
                CredencialQR credencial = dao.activa(c, idHuesped, false);
                c.commit();
                return new Emision(credencial, token);
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public CredencialQR activa(int idHuesped) throws SQLException {
        Permisos.requerir("ADMINISTRADOR", "RECEPCIONISTA");
        try (var c = ConexionBD.conectar()) {
            return dao.activa(c, idHuesped, false);
        }
    }

    public int identificar(String contenidoQR) throws SQLException {
        String token = validarContenido(contenidoQR);
        try (var c = ConexionBD.conectar()) {
            c.setAutoCommit(false);
            try {
                CredencialQR credencial = dao.porHash(c, hash(token));
                if (credencial == null) throw new IllegalArgumentException("La tarjeta QR no es válida o fue revocada.");
                dao.registrarUso(c, credencial.id());
                auditoria.registrar(c, usuario(), "CRM_QR_IDENTIFICAR", "crm_credencial_qr",
                        (int) credencial.id(), "Credencial QR utilizada");
                c.commit();
                return credencial.idHuesped();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void revocar(int idHuesped, String motivo) throws SQLException {
        Permisos.requerir("ADMINISTRADOR");
        try (var c = ConexionBD.conectar()) {
            c.setAutoCommit(false);
            try {
                dao.revocar(c, idHuesped, usuario(), motivo == null ? "Revocación autorizada" : motivo.trim());
                auditoria.registrar(c, usuario(), "CRM_QR_REVOCAR", "crm_credencial_qr", idHuesped,
                        motivo == null ? "Revocación autorizada" : motivo.trim());
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private void asegurarAfiliacion(java.sql.Connection c, int idHuesped) throws SQLException {
        try (var p = c.prepareStatement("INSERT INTO crm_perfil(id_huesped,estado_participacion) VALUES(?,'ACTIVO') "
                + "ON DUPLICATE KEY UPDATE estado_participacion='ACTIVO'")) {
            p.setInt(1, idHuesped);
            p.executeUpdate();
        }
    }

    private String generarToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return PREFIJO + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String validarContenido(String contenido) {
        if (contenido == null || !contenido.startsWith(PREFIJO) || contenido.length() < 40
                || contenido.length() > 80 || contenido.indexOf('\n') >= 0 || contenido.indexOf('\r') >= 0) {
            throw new IllegalArgumentException("El contenido escaneado no es una credencial San Antonio Rewards.");
        }
        return contenido.trim();
    }

    private String hash(String valor) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(valor.getBytes(StandardCharsets.UTF_8));
            StringBuilder out = new StringBuilder(64);
            for (byte b : digest) out.append(String.format("%02x", b));
            return out.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no está disponible.", e);
        }
    }

    private int usuario() { return SesionActual.getUsuario().getIdUsuario(); }
}
