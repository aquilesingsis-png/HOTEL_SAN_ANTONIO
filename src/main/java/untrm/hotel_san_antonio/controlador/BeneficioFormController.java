package untrm.hotel_san_antonio.controlador;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import untrm.hotel_san_antonio.modelo.Beneficio;
import untrm.hotel_san_antonio.modelo.servicio.BeneficioService;

public class BeneficioFormController {
    @FXML private ComboBox<Beneficio> cmbBeneficio;
    @FXML private Label lblCliente, lblEstado;
    private final BeneficioService servicio = new BeneficioService();
    private int idHuesped;
    public void iniciar(int id) { idHuesped = id; lblCliente.setText("Cliente #" + id); cargar(); }
    @FXML public void initialize() { cargar(); }
    private void cargar() { try { cmbBeneficio.setItems(FXCollections.observableArrayList(servicio.disponibles())); } catch (Exception e) { lblEstado.setText(e.getMessage()); } }
    @FXML private void asignar() {
        Beneficio b = cmbBeneficio.getValue();
        if (b == null) { lblEstado.setText("Seleccione un beneficio."); return; }
        try { servicio.asignar(idHuesped, b.getIdBeneficio(), b.getPuntosRequeridos(), null, "Asignación desde CRM"); lblEstado.setText("Beneficio asignado correctamente."); }
        catch (Exception e) { lblEstado.setText(e.getMessage()); }
    }
    @FXML private void cerrar() { ((javafx.stage.Stage) lblCliente.getScene().getWindow()).close(); }
}
