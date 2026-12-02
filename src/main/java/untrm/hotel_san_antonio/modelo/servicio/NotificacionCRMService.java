package untrm.hotel_san_antonio.modelo.servicio;

import java.sql.Connection;
import java.sql.SQLException;
import untrm.hotel_san_antonio.modelo.dao.NotificacionCRMDAO;

/** Fachada para operaciones de outbox; el envío queda delegado a n8n. */
public class NotificacionCRMService {
    private final NotificacionCRMDAO dao = new NotificacionCRMDAO();

    public void registrarAscenso(Connection conexion, int idHuesped, Integer idReserva,
            int usuario, String referenciaOperacion) throws SQLException {
        dao.registrarAscenso(conexion, idHuesped, idReserva, usuario, referenciaOperacion);
    }
}
