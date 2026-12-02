package untrm.hotel_san_antonio.controlador;

import java.sql.Date;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import untrm.hotel_san_antonio.modelo.Beneficio;
import untrm.hotel_san_antonio.modelo.ClienteResumen;
import untrm.hotel_san_antonio.modelo.servicio.BeneficioService;
import untrm.hotel_san_antonio.modelo.servicio.ClienteCRMService;
import untrm.hotel_san_antonio.modelo.servicio.FidelizacionService;

public class BeneficioFormController {
    @FXML private ComboBox<Beneficio> cmbBeneficio;
    @FXML private Label lblCliente, lblNivel, lblPuntos, lblSeleccionado, lblDescripcion, lblEstado;
    @FXML private DatePicker dpDesde, dpHasta;
    @FXML private TextArea txtMotivo;
    private final BeneficioService servicio = new BeneficioService();
    private final ClienteCRMService clientes = new ClienteCRMService();
    private final FidelizacionService fidelizacion = new FidelizacionService();
    private int idHuesped;

    @FXML public void initialize() {
        if (cmbBeneficio != null) cmbBeneficio.valueProperty().addListener((obs, anterior, actual) -> mostrarDetalle(actual));
    }

    public void iniciar(int id) {
        idHuesped = id;
        cargarDatosCliente();
        cargarBeneficios();
    }

    private void cargarDatosCliente() {
        try {
            ClienteResumen cliente = clientes.porId(idHuesped);
            lblCliente.setText(cliente == null ? "Cliente #" + idHuesped : cliente.nombreCompleto());
            lblNivel.setText(cliente == null || cliente.nivel() == null ? "Sin nivel" : cliente.nivel());
            lblPuntos.setText(String.format("%,d", fidelizacion.saldo(idHuesped)));
        } catch (Exception e) { lblEstado.setText("No se pudo cargar el cliente: " + e.getMessage()); }
    }

    private void cargarBeneficios() {
        try { cmbBeneficio.setItems(FXCollections.observableArrayList(servicio.disponibles())); }
        catch (Exception e) { lblEstado.setText("No se pudieron cargar los beneficios: " + e.getMessage()); }
    }

    private void mostrarDetalle(Beneficio beneficio) {
        if (beneficio == null) {
            lblSeleccionado.setText("—");
            lblDescripcion.setText("Seleccione un beneficio para ver su descripción.");
            dpDesde.setValue(null); dpHasta.setValue(null);
            return;
        }
        lblSeleccionado.setText(beneficio.getNombre() + " · " + String.format("%,d pts", beneficio.getPuntosRequeridos()));
        lblDescripcion.setText(beneficio.getDescripcion() == null || beneficio.getDescripcion().isBlank() ? "Sin descripción registrada." : beneficio.getDescripcion());
        dpDesde.setValue(beneficio.getFechaInicio());
        dpHasta.setValue(beneficio.getFechaVencimiento());
    }

    @FXML private void asignar() {
        Beneficio beneficio = cmbBeneficio.getValue();
        if (beneficio == null) { lblEstado.setText("Seleccione un beneficio."); return; }

        try {
            Date vencimiento = dpHasta.getValue() == null ? null : Date.valueOf(dpHasta.getValue());
            servicio.asignar(idHuesped, beneficio.getIdBeneficio(), beneficio.getPuntosRequeridos(), vencimiento, (txtMotivo.getText() == null ? "" : txtMotivo.getText().trim()));
            lblEstado.setText("Beneficio asignado correctamente.");
            lblPuntos.setText(String.format("%,d", fidelizacion.saldo(idHuesped)));
        } catch (Exception e) {
            String mensaje = e.getMessage() == null ? "No se pudo asignar el beneficio." : e.getMessage();
            if (mensaje.toLowerCase().contains("puntos suficientes")) mostrarAdvertenciaPuntos();
            else lblEstado.setText(mensaje);
        }
    }

    private void mostrarAdvertenciaPuntos() {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle("Puntos insuficientes");
        alerta.setHeaderText("No se puede asignar el beneficio");
        alerta.setContentText("El cliente no tiene puntos suficientes.");
        alerta.getDialogPane().setStyle("-fx-border-color:#C62828; -fx-border-width:2; -fx-background-color:#FFF5F5;");
        javafx.scene.Node contenido = alerta.getDialogPane().lookup(".content.label");
        if (contenido != null) contenido.setStyle("-fx-text-fill:#B71C1C; -fx-font-size:16px; -fx-font-weight:bold;");
        alerta.showAndWait();
    }

    @FXML private void cerrar() { ((javafx.stage.Stage) lblCliente.getScene().getWindow()).close(); }
}