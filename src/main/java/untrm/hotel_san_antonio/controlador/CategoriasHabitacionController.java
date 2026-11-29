package untrm.hotel_san_antonio.controlador;

import java.math.BigDecimal;
import javafx.beans.property.SimpleStringProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import untrm.hotel_san_antonio.modelo.TipoHabitacion;
import untrm.hotel_san_antonio.modelo.servicio.CategoriaHabitacionService;
import untrm.hotel_san_antonio.modelo.util.Registro;

public class CategoriasHabitacionController {
    @FXML private TableView<TipoHabitacion> tabla;
    @FXML private TableColumn<TipoHabitacion,String> colNombre, colCapacidad, colPrecio, colNivel;
    @FXML private Spinner<Integer> spNivel;
    @FXML private TextField txtNombre, txtCapacidad, txtPrecio;
    @FXML private Button btnGuardar;
    @FXML private Button btnBajaTipo;
    @FXML private Label lblEstado;
    private final CategoriaHabitacionService servicio = new CategoriaHabitacionService();

    @FXML private void initialize() {
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        colCapacidad.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getCapacidad())));
        colPrecio.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPrecioBase().toPlainString()));
        colNivel.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNivelCategoria() == null
                ? "Sin configurar" : d.getValue().getNivelCategoria().toString()));
        spNivel.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1));
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, antes, ahora) -> {
            btnGuardar.setDisable(ahora == null);
            btnBajaTipo.setDisable(ahora == null);
            if (ahora != null) spNivel.getValueFactory().setValue(
                    ahora.getNivelCategoria() == null ? 1 : ahora.getNivelCategoria());
            if (ahora != null) {
                txtNombre.setText(ahora.getNombre());
                txtCapacidad.setText(String.valueOf(ahora.getCapacidad()));
                txtPrecio.setText(ahora.getPrecioBase().toPlainString());
            }
        });
        actualizar();
    }

    @FXML private void actualizar() {
        long inicio = System.nanoTime();
        Task<java.util.List<TipoHabitacion>> tarea = new Task<>() {
            @Override protected java.util.List<TipoHabitacion> call() throws Exception { return servicio.listar(); }
        };
        tarea.setOnSucceeded(e -> {
            tabla.getItems().setAll(tarea.getValue());
            long milisegundos = (System.nanoTime() - inicio) / 1_000_000;
            lblEstado.setText("Volumen exacto: " + tarea.getValue().size()
                    + " tipos de habitación · tiempo de respuesta: " + milisegundos + " ms.");
        });
        tarea.setOnFailed(e -> {
            Registro.fallo("CategoriasHabitacionController.actualizar", tarea.getException());
            lblEstado.setText("No se pudieron cargar los tipos de habitación.");
        });
        ejecutar(tarea);
    }

    @FXML private void guardar() {
        TipoHabitacion seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblEstado.setText("Seleccione un tipo de habitación antes de guardar.");
            return;
        }
        int nivel = spNivel.getValue();
        Task<Void> tarea = new Task<>() {
            @Override protected Void call() throws Exception {
                servicio.guardarNivel(seleccionado.getIdTipo(), nivel); return null;
            }
        };
        tarea.setOnSucceeded(e -> {
            lblEstado.setText("Nivel guardado. Los nuevos cambios de habitación usarán este orden.");
            actualizar();
        });
        tarea.setOnFailed(e -> {
            Registro.fallo("CategoriasHabitacionController.guardar", tarea.getException());
            lblEstado.setText("No se pudo guardar el nivel.");
        });
        ejecutar(tarea);
    }

    @FXML
    private void nuevoTipo() {
        tabla.getSelectionModel().clearSelection();
        txtNombre.clear();
        txtCapacidad.clear();
        txtPrecio.clear();
        txtNombre.requestFocus();
        lblEstado.setText("Modo alta: complete los datos del nuevo tipo.");
    }

    @FXML
    private void guardarTipo() {
        try {
            int capacidad = Integer.parseInt(txtCapacidad.getText().trim());
            BigDecimal precio = new BigDecimal(txtPrecio.getText().trim().replace(',', '.'));
            TipoHabitacion seleccionado = tabla.getSelectionModel().getSelectedItem();
            ejecutarCambio(() -> servicio.guardarTipo(seleccionado == null ? null : seleccionado.getIdTipo(),
                    txtNombre.getText(), capacidad, precio), "Tipo guardado correctamente.");
        } catch (NumberFormatException error) {
            lblEstado.setText("Capacidad y tarifa deben ser valores numéricos válidos.");
        }
    }

    @FXML
    private void bajaTipo() {
        TipoHabitacion seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblEstado.setText("Seleccione un tipo de habitación antes de darlo de baja.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Dar de baja el tipo «" + seleccionado.getNombre()
                + "»? Solo procede si no tiene habitaciones vinculadas.");
        confirmacion.setHeaderText("Baja de tipo de habitación");
        confirmacion.showAndWait().filter(r -> r == javafx.scene.control.ButtonType.OK).ifPresent(r ->
                ejecutarCambio(() -> servicio.eliminarTipo(seleccionado.getIdTipo()),
                        "Tipo dado de baja correctamente."));
    }

    private void ejecutarCambio(TareaBase cambio, String mensajeExito) {
        Task<Void> tarea = new Task<>() {
            @Override protected Void call() throws Exception {
                cambio.ejecutar();
                return null;
            }
        };
        tarea.setOnSucceeded(e -> {
            lblEstado.setText(mensajeExito);
            nuevoTipo();
            actualizar();
        });
        tarea.setOnFailed(e -> {
            Registro.fallo("CategoriasHabitacionController.cambioTipo", tarea.getException());
            lblEstado.setText(tarea.getException().getMessage());
        });
        ejecutar(tarea);
    }

    @FunctionalInterface
    private interface TareaBase {
        void ejecutar() throws Exception;
    }

    private void ejecutar(Task<?> tarea) {
        Thread hilo = new Thread(tarea, "categorias-habitacion-db");
        hilo.setDaemon(true); hilo.start();
    }
}
