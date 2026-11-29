package untrm.hotel_san_antonio.controlador;

import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import untrm.hotel_san_antonio.controlador.util.Alertas;
import untrm.hotel_san_antonio.modelo.PerfilCliente;
import untrm.hotel_san_antonio.modelo.ClienteResumen;
import untrm.hotel_san_antonio.modelo.servicio.ClienteCRMService;
import untrm.hotel_san_antonio.modelo.servicio.FidelizacionService;

public class PerfilClienteController {
    @FXML private Label lblCliente, lblEstado, lblCanal, lblConsentimiento, lblPuntos, lblError;
    @FXML private Label lblNombre, lblDocumento, lblTelefono, lblEmail, lblEstadias, lblNoches, lblGasto, lblNivel, lblSegmento;
    private final ClienteCRMService clientes = new ClienteCRMService();
    private final FidelizacionService fidelizacion = new FidelizacionService();
    private int idHuesped;

    public void iniciar(int id) { idHuesped = id; cargar(); }

    @FXML public void initialize() { }

    private void cargar() {
        try {
            var resumen = clientes.perfil(idHuesped);
            PerfilCliente perfil = resumen;
            ClienteResumen cliente = clientes.porId(idHuesped);
            lblCliente.setText(cliente == null ? "Cliente #" + idHuesped : cliente.nombreCompleto());
            if (cliente != null) { lblNombre.setText(cliente.nombreCompleto()); lblDocumento.setText(cliente.documento()); lblTelefono.setText(cliente.telefono()); lblEmail.setText(cliente.email()); lblEstadias.setText(String.valueOf(cliente.estadias())); lblNoches.setText(String.valueOf(cliente.noches())); lblGasto.setText("S/ " + cliente.gasto()); lblNivel.setText(cliente.nivel()); lblSegmento.setText(cliente.segmento()); }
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
