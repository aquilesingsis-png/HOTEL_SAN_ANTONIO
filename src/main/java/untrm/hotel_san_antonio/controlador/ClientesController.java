package untrm.hotel_san_antonio.controlador;

import java.io.IOException;
import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import untrm.hotel_san_antonio.controlador.util.Alertas;
import untrm.hotel_san_antonio.controlador.util.Consulta;
import untrm.hotel_san_antonio.controlador.util.Navegacion;
import untrm.hotel_san_antonio.modelo.ClienteResumen;
import untrm.hotel_san_antonio.modelo.ClienteMetricas;
import untrm.hotel_san_antonio.modelo.servicio.ClienteCRMService;

public class ClientesController {
    private static final String PERFIL = "/untrm/hotel_san_antonio/vista/nuevos/crm/perfil_cliente.fxml";
    @FXML private TableView<ClienteResumen> tabla;
    @FXML private TextField txtBuscar;
    @FXML private Label lblResumen, lblError;
    @FXML private Label lblTotal, lblNuevos, lblFrecuentes, lblVip, lblInactivos;
    @FXML private Button btnAnterior, btnSiguiente;
    private final ClienteCRMService servicio = new ClienteCRMService();
    private final Consulta<Object> consulta = new Consulta<>();
    private int pagina = 1;
    private final int tamanio = 20;
    private int total;
    private final PauseTransition esperaBusqueda = new PauseTransition(Duration.millis(350));

    @FXML public void initialize() {
        // Mantiene la lista compacta para que el área visible muestre aproximadamente 8 filas.
        tabla.setFixedCellSize(38);
        columna("Cliente", ClienteResumen::nombreCompleto, 220);
        columna("Documento", ClienteResumen::documento, 130);
        columna("Contacto", ClienteResumen::telefono, 130);
        columna("Estadías", c -> String.valueOf(c.estadias()), 80);
        columna("Noches", c -> String.valueOf(c.noches()), 80);
        columna("Gasto", c -> c.gasto() == null ? "0.00" : c.gasto().toPlainString(), 100);
        columna("Segmento", ClienteResumen::segmento, 120);
        columna("Nivel", ClienteResumen::nivel, 100);
        columna("Puntos", c -> String.valueOf(c.puntos()), 80);
        txtBuscar.textProperty().addListener((observable, anterior, actual) -> {
            esperaBusqueda.stop();
            esperaBusqueda.setOnFinished(evento -> { pagina = 1; cargar(); });
            esperaBusqueda.playFromStart();
        });
        cargar();
    }

    private <T> void columna(String titulo, java.util.function.Function<ClienteResumen, T> valor, double ancho) {
        TableColumn<ClienteResumen, String> c = new TableColumn<>(titulo);
        c.setPrefWidth(ancho);
        c.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                String.valueOf(valor.apply(d.getValue()))));
        tabla.getColumns().add(c);
    }

    @FXML private void buscar() { esperaBusqueda.stop(); pagina = 1; cargar(); }
    @FXML private void anterior() { if (pagina > 1) { pagina--; cargar(); } }
    @FXML private void siguiente() { if (pagina * tamanio < total) { pagina++; cargar(); } }
    @FXML private void abrirPerfil() {
        ClienteResumen seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) { Alertas.mostrarAdvertencia("Clientes", "Seleccione un cliente."); return; }
        try { Navegacion.abrirVentana(PERFIL, "Perfil del cliente", (PerfilClienteController c) -> c.iniciar(seleccionado.idHuesped())); }
        catch (Exception e) { Alertas.mostrarError("Clientes", "No se pudo abrir el perfil del cliente.\n\n" + (e.getMessage() == null ? e.toString() : e.getMessage())); }
    }

    /** Reutiliza el formulario oficial donde el sistema registra un huésped y su primera reserva. */
    @FXML private void nuevoCliente() {
        try {
            Navegacion.abrirVentana("/untrm/hotel_san_antonio/vista/Reserva/Nueva_reserva.fxml", "Registrar huésped");
        } catch (IOException | SecurityException e) {
            Alertas.mostrarError("Registrar huésped", "No se pudo abrir el formulario de registro.\n\n" + e.getMessage());
        }
    }

    private void cargar() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim();
        consulta.lanzar(tabla, () -> {
            total = servicio.contar(texto);
            return servicio.listar(texto, pagina, tamanio);
        }, resultado -> {
            @SuppressWarnings("unchecked") var lista = (java.util.List<ClienteResumen>) resultado;
            tabla.setItems(FXCollections.observableArrayList(lista));
            lblResumen.setText("Página " + pagina + " · " + total + " clientes");
            btnAnterior.setDisable(pagina == 1); btnSiguiente.setDisable(pagina * tamanio >= total);
            lblError.setText("");
        }, error -> lblError.setText(error.getMessage()));
        new Consulta<ClienteMetricas>().lanzar(null, servicio::metricas, m -> {
            lblTotal.setText(String.valueOf(m.total())); lblNuevos.setText(String.valueOf(m.nuevos()));
            lblFrecuentes.setText(String.valueOf(m.frecuentes())); lblVip.setText(String.valueOf(m.vip())); lblInactivos.setText(String.valueOf(m.inactivos()));
        }, error -> lblError.setText(error.getMessage()));
    }
}
