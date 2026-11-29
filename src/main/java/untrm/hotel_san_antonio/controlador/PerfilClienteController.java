package untrm.hotel_san_antonio.controlador;

import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.DatePicker;
import javafx.collections.FXCollections;
import java.time.LocalDate;
import untrm.hotel_san_antonio.controlador.util.Navegacion;
import untrm.hotel_san_antonio.modelo.PreferenciaHuesped;
import untrm.hotel_san_antonio.modelo.SeguimientoCliente;
import untrm.hotel_san_antonio.modelo.EstadiaCRM;
import untrm.hotel_san_antonio.modelo.ConsumoCRM;
import untrm.hotel_san_antonio.controlador.util.Alertas;
import untrm.hotel_san_antonio.modelo.PerfilCliente;
import untrm.hotel_san_antonio.modelo.ClienteResumen;
import untrm.hotel_san_antonio.modelo.servicio.ClienteCRMService;
import untrm.hotel_san_antonio.modelo.servicio.FidelizacionService;

public class PerfilClienteController {
    @FXML private Label lblCliente, lblEstado, lblCanal, lblConsentimiento, lblPuntos, lblError;
    @FXML private Label lblNombre, lblDocumento, lblTelefono, lblEmail, lblEstadias, lblNoches, lblGasto, lblNivel, lblSegmento;
    @FXML private Label lblResumenNombre, lblResumenDocumento, lblResumenTelefono, lblResumenEmail, lblResumenEstadias, lblResumenNoches, lblResumenGasto, lblResumenPuntos, lblResumenNivel;
    @FXML private TableView<PreferenciaHuesped> tablaPreferencias;
    @FXML private TableView<SeguimientoCliente> tablaSeguimientos;
    @FXML private TableView<EstadiaCRM> tablaEstancias;
    @FXML private TableView<ConsumoCRM> tablaConsumos;
    @FXML private TextField txtTipoPreferencia, txtValorPreferencia, txtCanalSeguimiento, txtTipoSeguimiento, txtDescripcionSeguimiento;
    @FXML private DatePicker fechaSeguimiento;
    private final ClienteCRMService clientes = new ClienteCRMService();
    private final FidelizacionService fidelizacion = new FidelizacionService();
    private int idHuesped;

    public void iniciar(int id) { idHuesped = id; cargar(); }

    @FXML public void initialize() {
        columna(tablaPreferencias, "Preferencia", PreferenciaHuesped::getTipo, 150);
        columna(tablaPreferencias, "Detalle", PreferenciaHuesped::getValor, 260);
        columna(tablaPreferencias, "Estado", PreferenciaHuesped::getEstado, 110);
        columna(tablaSeguimientos, "Fecha", s -> s.getFechaRegistro() == null ? "" : s.getFechaRegistro().toLocalDate().toString(), 120);
        columna(tablaSeguimientos, "Canal", SeguimientoCliente::getCanal, 110);
        columna(tablaSeguimientos, "Tipo", SeguimientoCliente::getTipo, 130);
        columna(tablaSeguimientos, "Descripción", SeguimientoCliente::getDescripcion, 360);
        columna(tablaEstancias, "Reserva", EstadiaCRM::codigo, 100); columna(tablaEstancias, "Ingreso", e -> e.ingreso().toString(), 110); columna(tablaEstancias, "Salida", e -> e.salida().toString(), 110); columna(tablaEstancias, "Habitación", e -> e.habitacion(), 100); columna(tablaEstancias, "Noches", e -> String.valueOf(e.noches()), 80); columna(tablaEstancias, "Importe", e -> "S/ " + e.importe(), 110); columna(tablaEstancias, "Estado", EstadiaCRM::estado, 110);
        columna(tablaConsumos, "Fecha", e -> e.fecha().toString(), 110); columna(tablaConsumos, "Categoría", ConsumoCRM::categoria, 130); columna(tablaConsumos, "Concepto", ConsumoCRM::concepto, 260); columna(tablaConsumos, "Importe", e -> "S/ " + e.importe(), 110); columna(tablaConsumos, "Estado", ConsumoCRM::estado, 110);
    }

    private <T,V> void columna(TableView<T> tabla, String titulo, java.util.function.Function<T,V> valor, double ancho) {
        TableColumn<T,String> columna = new TableColumn<>(titulo); columna.setPrefWidth(ancho);
        columna.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(String.valueOf(valor.apply(c.getValue()))));
        tabla.getColumns().add(columna);
    }

    private void cargar() {
        try {
            var resumen = clientes.perfil(idHuesped);
            PerfilCliente perfil = resumen;
            ClienteResumen cliente = clientes.porId(idHuesped);
            lblCliente.setText(cliente == null ? "Cliente #" + idHuesped : cliente.nombreCompleto());
            if (cliente != null) { lblNombre.setText(cliente.nombreCompleto()); lblDocumento.setText(cliente.documento()); lblTelefono.setText(cliente.telefono()); lblEmail.setText(cliente.email()); lblEstadias.setText(String.valueOf(cliente.estadias())); lblNoches.setText(String.valueOf(cliente.noches())); lblGasto.setText("S/ " + cliente.gasto()); lblNivel.setText(cliente.nivel()); lblSegmento.setText(cliente.segmento()); lblResumenNombre.setText(cliente.nombreCompleto()); lblResumenDocumento.setText(cliente.documento()); lblResumenTelefono.setText(cliente.telefono()); lblResumenEmail.setText(cliente.email()); lblResumenEstadias.setText(String.valueOf(cliente.estadias())); lblResumenNoches.setText(String.valueOf(cliente.noches())); lblResumenGasto.setText("S/ " + cliente.gasto()); lblResumenPuntos.setText(String.valueOf(cliente.puntos())); lblResumenNivel.setText(cliente.nivel()); }
            lblEstado.setText(perfil == null ? "SIN PERFIL" : perfil.getEstadoParticipacion());
            lblCanal.setText(perfil == null || perfil.getCanalContacto() == null ? "No definido" : perfil.getCanalContacto());
            lblConsentimiento.setText(perfil != null && perfil.isConsentimientoComercial() ? "Sí" : "No");
            lblPuntos.setText(String.valueOf(fidelizacion.saldo(idHuesped)));
            cargarActividad();
            lblError.setText("");
        } catch (SQLException | RuntimeException e) { lblError.setText(e.getMessage()); }
    }

    @FXML private void actualizar() { cargar(); }
    private void cargarActividad() {
        try {
            tablaPreferencias.setItems(FXCollections.observableArrayList(clientes.preferencias(idHuesped)));
            tablaSeguimientos.setItems(FXCollections.observableArrayList(clientes.seguimientos(idHuesped)));
            tablaEstancias.setItems(FXCollections.observableArrayList(clientes.estancias(idHuesped)));
            tablaConsumos.setItems(FXCollections.observableArrayList(clientes.consumos(idHuesped)));
        } catch (SQLException | RuntimeException e) { lblError.setText(e.getMessage()); }
    }
    @FXML private void agregarPreferencia() {
        try {
            if (txtTipoPreferencia.getText().isBlank() || txtValorPreferencia.getText().isBlank()) throw new IllegalArgumentException("Indica el tipo y detalle de la preferencia.");
            PreferenciaHuesped p=new PreferenciaHuesped(); p.setIdHuesped(idHuesped); p.setTipo(txtTipoPreferencia.getText().trim()); p.setValor(txtValorPreferencia.getText().trim());
            clientes.registrarPreferencia(p); txtTipoPreferencia.clear(); txtValorPreferencia.clear(); cargarActividad();
        } catch (SQLException | RuntimeException e) { lblError.setText(e.getMessage()); }
    }
    @FXML private void agregarSeguimiento() {
        try {
            if (txtTipoSeguimiento.getText().isBlank() || txtCanalSeguimiento.getText().isBlank() || txtDescripcionSeguimiento.getText().isBlank()) throw new IllegalArgumentException("Completa tipo, canal y descripción.");
            SeguimientoCliente s=new SeguimientoCliente(); s.setIdHuesped(idHuesped); s.setTipo(txtTipoSeguimiento.getText().trim()); s.setCanal(txtCanalSeguimiento.getText().trim()); s.setDescripcion(txtDescripcionSeguimiento.getText().trim()); s.setEstado("ABIERTO"); s.setProximaFecha(fechaSeguimiento.getValue());
            clientes.registrarSeguimiento(s); txtTipoSeguimiento.clear(); txtCanalSeguimiento.clear(); txtDescripcionSeguimiento.clear(); fechaSeguimiento.setValue(null); cargarActividad();
        } catch (SQLException | RuntimeException e) { lblError.setText(e.getMessage()); }
    }
    @FXML private void gestionarBeneficio() {
        try { Navegacion.abrirModal("/untrm/hotel_san_antonio/vista/nuevos/crm/beneficio_form.fxml", "Gestionar beneficio", (BeneficioFormController c) -> c.iniciar(idHuesped)); }
        catch (Exception e) { lblError.setText(e.getMessage()); }
    }
    @FXML private void cerrar() { ((javafx.stage.Stage) lblCliente.getScene().getWindow()).close(); }
}
