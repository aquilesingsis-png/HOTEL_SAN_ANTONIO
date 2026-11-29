package untrm.hotel_san_antonio.modelo.servicio;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Base64;
import java.util.HexFormat;
import untrm.hotel_san_antonio.modelo.dao.AuditoriaDAO;
import untrm.hotel_san_antonio.modelo.dao.RecuperacionDAO;
import untrm.hotel_san_antonio.modelo.dao.UsuarioDAO;
import untrm.hotel_san_antonio.modelo.Usuario;
import untrm.hotel_san_antonio.modelo.conexion.ConexionBD;
import untrm.hotel_san_antonio.modelo.seguridad.PasswordUtil;
import untrm.hotel_san_antonio.modelo.seguridad.Permisos;
import untrm.hotel_san_antonio.modelo.seguridad.SesionActual;

/** Recuperación asistida por administrador cuando no existe SMTP configurado. */
public class RecuperacionService {
    /** Códigos incorrectos seguidos que anulan el código vigente de un usuario. */
    public static final int MAX_INTENTOS = 5;
    private static final SecureRandom AZAR = new SecureRandom();

    private final UsuarioDAO usuarios = new UsuarioDAO();
    private final RecuperacionDAO tokens = new RecuperacionDAO();
    private final AuditoriaDAO auditoria = new AuditoriaDAO();

    public String emitirToken(String nombreUsuario) throws SQLException {
        Permisos.requerir("ADMINISTRADOR");
        byte[] azar = new byte[32];
        AZAR.nextBytes(azar);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(azar);
        try (Connection con = ConexionBD.conectar()) {
            con.setAutoCommit(false);
            try {
                Usuario destinatario = usuarios.buscarPorUsuario(con, nombreUsuario.trim());
                if (destinatario == null) throw new IllegalArgumentException("Usuario activo no encontrado.");
                tokens.anularPendientes(con, destinatario.getIdUsuario());
                tokens.insertar(con, destinatario.getIdUsuario(), digest(token));
                usuarios.limpiarIntentosRecuperacion(con, destinatario.getIdUsuario());
                auditoria.registrar(con, SesionActual.getUsuario().getIdUsuario(),
                        "RECUPERACION_EMITIR", "usuario", destinatario.getIdUsuario(), null);
                con.commit();
                return token;
            } catch (SQLException | RuntimeException error) {
                con.rollback();
                throw error;
            }
        }
    }

    public void restablecer(String nombreUsuario, String token, String nueva) throws SQLException {
        if (nombreUsuario == null || nombreUsuario.isBlank() || token == null || token.isBlank())
            throw new IllegalArgumentException("Usuario o token inválido.");
        PasswordUtil.validarNueva(nueva);
        String hashToken = digest(token.trim());
        try (Connection con = ConexionBD.conectar()) {
            con.setAutoCommit(false);
            try {
                Usuario usuario = usuarios.buscarPorUsuario(con, nombreUsuario.trim());
                if (usuario == null) throw new IllegalArgumentException("Usuario o token inválido.");
                RecuperacionDAO.TokenPendiente valido = null;
                for (var candidato : tokens.vigentes(con, usuario.getIdUsuario())) {
                    if (MessageDigest.isEqual(hashToken.getBytes(StandardCharsets.US_ASCII),
                            candidato.hash().getBytes(StandardCharsets.US_ASCII))) valido = candidato;
                }
                if (valido == null) {
                    // se anota el intento ANTES de avisar del error, para que no se pierda al revertir
                    boolean anulado = usuarios.registrarFalloRecuperacion(con, usuario.getIdUsuario()) >= MAX_INTENTOS;
                    if (anulado) {
                        tokens.anularPendientes(con, usuario.getIdUsuario());
                        usuarios.limpiarIntentosRecuperacion(con, usuario.getIdUsuario());
                        auditoria.registrar(con, usuario.getIdUsuario(), "RECUPERACION_BLOQUEADA", "usuario",
                                usuario.getIdUsuario(), MAX_INTENTOS + " códigos incorrectos seguidos");
                    }
                    con.commit();
                    throw new IllegalArgumentException(anulado
                            ? "Demasiados intentos. El código fue anulado: pida uno nuevo al administrador."
                            : "Usuario o token inválido.");
                }
                usuarios.limpiarIntentosRecuperacion(con, usuario.getIdUsuario());
                usuarios.actualizarContrasena(con, usuario.getIdUsuario(), PasswordUtil.hash(nueva));
                usuarios.limpiarIntentos(con, usuario.getIdUsuario()); // con la clave nueva ya no hay bloqueo
                tokens.usar(con, valido.id());
                auditoria.registrar(con, usuario.getIdUsuario(), "CONTRASENA_RESTABLECIDA",
                        "usuario", usuario.getIdUsuario(), "Mediante token temporal de administrador");
                con.commit();
            } catch (SQLException | RuntimeException error) {
                con.rollback();
                throw error;
            }
        }
    }

    private String digest(String texto) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception error) {
            throw new IllegalStateException("No se pudo procesar el token.", error);
        }
    }
}
