package untrm.hotel_san_antonio.controlador;

import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import untrm.hotel_san_antonio.controlador.util.Alertas;
import untrm.hotel_san_antonio.modelo.PerfilCliente;
import untrm.hotel_san_antonio.modelo.servicio.ClienteCRMService;
import untrm.hotel_san_antonio.modelo.servicio.FidelizacionService;

public class PerfilClienteController {
    @FXML private Label lblCliente, lblEstado, lblCanal, lblConsentimiento, lblPuntos, lblError;
    private final ClienteCRMService clientes = new ClienteCRMService();
    private final FidelizacionService fidelizacion = new FidelizacionService();
    private int idHuesped;

    public void iniciar(int id) { idHuesped = id; cargar(); }

    @FXML public void initialize() { }

    private void cargar() {
        try {
            var resumen = clientes.perfil(idHuesped);
            PerfilCliente perfil = resumen;
            lblCliente.setText("Cliente #" + idHuesped);
            lblEstado.setText(perfil == null ? "SIN PERFIL" : perfil.getEstadoParticipacion());
            lblCanal.setText(perfil == null || perfil.getCanalContacto() == null ? "No definido" : perfil.getCanalContacto());
            lblConsentimiento.setText(perfil != null && perfil.isConsentimientoComercial() ? "Sí" : "No");
            lblPuntos.setText(String.valueOf(fidelizacion.saldo(idHuesped)));
            lblError.setText("");
        } catch (SQLException | RuntimeException e) { lblError.setText(e.getMessage()); }
    }

    @FXML private void actualizar() { cargar(); }
    @FXML private void cerrar() { ((javafx.stage.Stage) lblCliente.getScene().getWindow()).close(); }
}
