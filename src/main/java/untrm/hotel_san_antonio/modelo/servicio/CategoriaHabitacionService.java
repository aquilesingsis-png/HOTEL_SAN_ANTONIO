package untrm.hotel_san_antonio.modelo.servicio;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import untrm.hotel_san_antonio.modelo.dao.AuditoriaDAO;
import untrm.hotel_san_antonio.modelo.dao.HabitacionDAO;
import untrm.hotel_san_antonio.modelo.TipoHabitacion;
import untrm.hotel_san_antonio.modelo.conexion.ConexionBD;
import untrm.hotel_san_antonio.modelo.seguridad.Permisos;
import untrm.hotel_san_antonio.modelo.seguridad.SesionActual;

public class CategoriaHabitacionService {
    private final HabitacionDAO habitaciones = new HabitacionDAO();
    private final AuditoriaDAO auditoria = new AuditoriaDAO();

    public List<TipoHabitacion> listar() throws SQLException {
        Permisos.requerir("ADMINISTRADOR");
        try (Connection con = ConexionBD.conectar()) { return habitaciones.listarTipos(con); }
    }

    public void guardarNivel(int idTipo, int nivel) throws SQLException {
        Permisos.requerir("ADMINISTRADOR");
        if (nivel < 1 || nivel > 100) throw new IllegalArgumentException("El nivel debe estar entre 1 y 100.");
        try (Connection con = ConexionBD.conectar()) {
            con.setAutoCommit(false);
            try {
                Integer anterior = habitaciones.nivelCategoria(con, idTipo);
                if (anterior != null && anterior == nivel) return;
                habitaciones.actualizarNivelCategoria(con, idTipo, nivel);
                auditoria.registrar(con, SesionActual.getUsuario().getIdUsuario(),
                        "TIPO_NIVEL", "tipo_habitacion", idTipo,
                        String.valueOf(anterior) + " → " + nivel);
                con.commit();
            } catch (SQLException | RuntimeException error) {
                con.rollback(); throw error;
            }
        }
    }

    /** Alta o edición de un tipo de habitación desde la interfaz administrativa. */
    public void guardarTipo(Integer idTipo, String nombre, int capacidad, BigDecimal precioBase) throws SQLException {
        Permisos.requerir("ADMINISTRADOR");
        String nombreLimpio = nombre == null ? "" : nombre.trim();
        if (nombreLimpio.isEmpty() || nombreLimpio.length() > 30) {
            throw new IllegalArgumentException("El nombre debe tener entre 1 y 30 caracteres.");
        }
        if (capacidad < 1 || capacidad > 99) {
            throw new IllegalArgumentException("La capacidad debe estar entre 1 y 99 personas.");
        }
        if (precioBase == null || precioBase.signum() <= 0 || precioBase.scale() > 2) {
            throw new IllegalArgumentException("La tarifa debe ser mayor que cero y tener hasta 2 decimales.");
        }
        try (Connection con = ConexionBD.conectar()) {
            con.setAutoCommit(false);
            try {
                if (idTipo == null) {
                    int nuevoId = habitaciones.insertarTipo(con, nombreLimpio, capacidad, precioBase);
                    auditoria.registrar(con, SesionActual.getUsuario().getIdUsuario(), "TIPO_ALTA",
                            "tipo_habitacion", nuevoId, nombreLimpio);
                } else if (!habitaciones.actualizarTipo(con, idTipo, nombreLimpio, capacidad, precioBase)) {
                    throw new IllegalArgumentException("El tipo de habitación ya no existe.");
                } else {
                    auditoria.registrar(con, SesionActual.getUsuario().getIdUsuario(), "TIPO_EDICION",
                            "tipo_habitacion", idTipo, nombreLimpio);
                }
                con.commit();
            } catch (SQLException | RuntimeException error) {
                con.rollback();
                throw error;
            }
        }
    }

    /** Baja segura: no permite dejar habitaciones apuntando a un tipo inexistente. */
    public void eliminarTipo(int idTipo) throws SQLException {
        Permisos.requerir("ADMINISTRADOR");
        try (Connection con = ConexionBD.conectar()) {
            con.setAutoCommit(false);
            try {
                int vinculadas = habitaciones.contarHabitacionesPorTipo(con, idTipo);
                if (vinculadas > 0) {
                    throw new IllegalStateException("No se puede dar de baja este tipo: tiene "
                            + vinculadas + " habitación(es) vinculada(s).");
                }
                if (!habitaciones.eliminarTipo(con, idTipo)) {
                    throw new IllegalArgumentException("El tipo de habitación ya no existe.");
                }
                auditoria.registrar(con, SesionActual.getUsuario().getIdUsuario(), "TIPO_BAJA",
                        "tipo_habitacion", idTipo, "Tipo eliminado desde la interfaz");
                con.commit();
            } catch (SQLException | RuntimeException error) {
                con.rollback();
                throw error;
            }
        }
    }
}
