package untrm.hotel_san_antonio.controlador;

import java.awt.Desktop;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import untrm.hotel_san_antonio.controlador.util.Alertas;
import untrm.hotel_san_antonio.modelo.HistorialNotificacion;
import untrm.hotel_san_antonio.modelo.WhatsAppConfig;
import untrm.hotel_san_antonio.modelo.servicio.WhatsAppConfigService;

/** Panel administrativo Rewards. La pantalla solo presenta datos persistidos y diagnósticos reales. */
public class WhatsAppConfigController {
    @FXML private ComboBox<String> cmbModo, cmbEstadoHistorial;
    @FXML private TextField txtNombre, txtVersion, txtRemitente, txtPhoneId, txtWabaId,
            txtPlantillaPrueba, txtIdiomaPrueba, txtPlantillaAscenso, txtIdiomaAscenso,
            txtIntervalo, txtIntentos, txtBuscarHistorial;
    @FXML private DatePicker dpDesde, dpHasta;
    @FXML private Label lblIntegracion, lblEnviados, lblEntregados, lblPendientes, lblNoEntregados,
            lblActividadEstado, lblEstado, lblCredencial, lblDiagnostico, lblCuentaEstado,
            lblDatosEstado, lblAutomatizacionEstado, lblWebhookEstado;
    @FXML private CheckBox chkActivo;
    @FXML private ToggleButton tglAscenso;
    @FXML private TableView<String[]> tablaNumeros;
    @FXML private TableColumn<String[],String> colNombre, colTelefono, colEstadoMeta, colEstadoLocal;
    @FXML private TableView<HistorialNotificacion> tablaHistorial;
    @FXML private TableView<HistorialNotificacion> tablaActividad;
    private final WhatsAppConfigService servicio = new WhatsAppConfigService();

    @FXML public void initialize() {
        cmbModo.getItems().setAll("PRUEBA", "PRODUCCION");
        cmbEstadoHistorial.getItems().setAll("TODOS", "PENDIENTE", "PROCESANDO", "ACEPTADA", "ENTREGADA",
                "ERROR_TEMPORAL", "ERROR_PERMANENTE", "RESULTADO_INCIERTO", "CANCELADA");
        cmbEstadoHistorial.setValue("TODOS");
        colNombre.setCellValueFactory(x -> new SimpleStringProperty(x.getValue()[0]));
        colTelefono.setCellValueFactory(x -> new SimpleStringProperty(x.getValue()[1]));
        colEstadoMeta.setCellValueFactory(x -> new SimpleStringProperty(x.getValue()[2]));
        colEstadoLocal.setCellValueFactory(x -> new SimpleStringProperty(x.getValue()[3]));
        configurarTablaHistorial();
        configurarTablaActividad();
        cargar();
    }

    private void configurarTablaHistorial() {
        tablaHistorial.getColumns().clear();
        String[] titulos = {"Cliente", "Ascenso de categoría", "Fecha", "Estado", "Intentos", "Detalle"};
        for (int i = 0; i < titulos.length; i++) {
            final int k = i;
            TableColumn<HistorialNotificacion,String> c = new TableColumn<>(titulos[i]);
            c.setCellValueFactory(x -> new SimpleStringProperty(valor(x.getValue(), k)));
            c.setPrefWidth(new double[]{190,170,145,135,70,280}[i]);
            tablaHistorial.getColumns().add(c);
        }
    }

    private void configurarTablaActividad() {
        tablaActividad.getColumns().clear();
        String[] titulos = {"Cliente", "Ascenso de categoría", "Fecha", "Estado"};
        for (int i = 0; i < titulos.length; i++) {
            final int k = i;
            TableColumn<HistorialNotificacion,String> c = new TableColumn<>(titulos[i]);
            c.setCellValueFactory(x -> new SimpleStringProperty(valor(x.getValue(), k)));
            c.setPrefWidth(new double[]{190,170,145,135}[i]);
            tablaActividad.getColumns().add(c);
        }
    }

    @FXML private void cargar() {
        cargarDiagnostico();
        try {
            WhatsAppConfig c = servicio.obtener();
            tablaNumeros.getItems().setAll(servicio.numerosPrueba());
            if (c != null) cargarConfiguracion(c);
            actualizarMetricas();
            cargarHistorial();
        } catch (Exception e) {
            lblEstado.setText("No se pudo cargar la configuración");
            lblActividadEstado.setText("Sin datos: " + mensaje(e));
            tablaNumeros.getItems().clear();
        }
    }

    private void cargarDiagnostico() {
        lblDiagnostico.setText("Comprobando Aiven y n8n…");
        Task<String> tarea = new Task<>() { @Override protected String call() { return servicio.diagnostico(); } };
        tarea.setOnSucceeded(e -> {
            String[] partes = tarea.getValue().split("\n", -1);
            String aiven = partes.length > 0 ? partes[0] : "Aiven: sin respuesta";
            String n8n = partes.length > 1 ? partes[1] : "n8n: sin respuesta";
            lblDiagnostico.setText(aiven + "\n" + n8n);
            lblDatosEstado.setText(aiven.contains("conectado") ? "Conectada" : "No verificable");
            lblAutomatizacionEstado.setText(n8n.contains("conectado") ? "Disponible" : "No disponible");
        });
        tarea.setOnFailed(e -> {
            String detalle = mensaje(tarea.getException());
            lblDiagnostico.setText("Diagnóstico no verificable: " + detalle);
            lblDatosEstado.setText("No verificable");
            lblAutomatizacionEstado.setText("No verificable");
        });
        Thread hilo = new Thread(tarea, "whatsapp-diagnostico");
        hilo.setDaemon(true);
        hilo.start();
    }

    private void cargarConfiguracion(WhatsAppConfig c) {
        chkActivo.setSelected(c.activo());
        cmbModo.setValue(c.modo());
        tglAscenso.setSelected(c.activo());
        txtNombre.setText(c.nombreComercial()); txtVersion.setText(c.versionGraph()); txtRemitente.setText(c.numeroRemitente());
        txtPhoneId.setText(c.phoneNumberId()); txtWabaId.setText(c.wabaId()); txtPlantillaPrueba.setText(c.plantillaPrueba());
        txtIdiomaPrueba.setText(c.idiomaPrueba()); txtPlantillaAscenso.setText(c.plantillaAscenso()); txtIdiomaAscenso.setText(c.idiomaAscenso());
        txtIntervalo.setText(String.valueOf(c.intervaloMinutos())); txtIntentos.setText(String.valueOf(c.maxIntentos()));
        lblIntegracion.setText(c.activo() ? "Activa" : "Inactiva");
        lblIntegracion.getStyleClass().removeAll("status-ok", "status-warn");
        lblIntegracion.getStyleClass().add(c.activo() ? "status-ok" : "status-warn");
        lblEstado.setText(c.activo() ? "Configuración activa" : "Integración inactiva");
        lblCredencial.setText(c.referenciaCredencial() + " · " + c.estadoCredencial());
        lblAutomatizacionEstado.setText(c.activo() ? "Activa" : "Inactiva");
    }

    private void actualizarMetricas() throws Exception {
        int[] m = servicio.metricas();
        lblEnviados.setText(String.valueOf(m[0])); lblEntregados.setText(String.valueOf(m[1]));
        lblPendientes.setText(String.valueOf(m[2])); lblNoEntregados.setText(String.valueOf(m[3]));
        lblActividadEstado.setText("Indicadores actualizados desde crm_notificacion");
    }

    @FXML private void cargarHistorial() {
        try {
            String estado = "TODOS".equals(cmbEstadoHistorial.getValue()) ? "" : cmbEstadoHistorial.getValue();
            String texto = txtBuscarHistorial.getText();
            LocalDate desde = dpDesde.getValue(), hasta = dpHasta.getValue();
            List<HistorialNotificacion> datos = servicio.historial(estado, texto).stream()
                    .filter(x -> desde == null || x.fechaCreacion() == null || !x.fechaCreacion().toLocalDate().isBefore(desde))
                    .filter(x -> hasta == null || x.fechaCreacion() == null || !x.fechaCreacion().toLocalDate().isAfter(hasta))
                    .toList();
            tablaHistorial.setItems(FXCollections.observableArrayList(datos));
            tablaActividad.setItems(FXCollections.observableArrayList(datos.stream().limit(5).toList()));
            lblActividadEstado.setText("Registros visibles: " + datos.size());
        } catch (Exception e) { lblActividadEstado.setText("Error de consulta: " + mensaje(e)); }
    }

    @FXML private void guardar() {
        try {
            WhatsAppConfig c = new WhatsAppConfig(chkActivo.isSelected(), cmbModo.getValue(), txtNombre.getText().trim(), txtVersion.getText().trim(),
                    txtRemitente.getText().trim(), txtPhoneId.getText().trim(), txtWabaId.getText().trim(), txtPlantillaPrueba.getText().trim(),
                    txtIdiomaPrueba.getText().trim(), txtPlantillaAscenso.getText().trim(), txtIdiomaAscenso.getText().trim(),
                    "WHATSAPP_META_BEARER", "GESTIONADA_EN_N8N", Integer.parseInt(txtIntervalo.getText().trim()), Integer.parseInt(txtIntentos.getText().trim()));
            servicio.guardar(c);
            Alertas.mostrarInfo("WhatsApp Rewards", "Configuración guardada. El token continúa gestionado por n8n.");
            cargar();
        } catch (Exception e) { Alertas.mostrarError("WhatsApp Rewards", mensaje(e)); }
    }

    @FXML private void alternarIntegracion() { chkActivo.setSelected(tglAscenso.isSelected()); guardar(); }
    @FXML private void desactivar() { chkActivo.setSelected(false); tglAscenso.setSelected(false); guardar(); }
    @FXML private void verificarConexion() { cargarDiagnostico(); }
    @FXML private void verificarCuenta() {
        lblCuentaEstado.setText("Verificando configuración Meta…");
        Task<String> tarea = new Task<>() { @Override protected String call() throws Exception { return servicio.verificarCuentaMeta(); } };
        tarea.setOnSucceeded(e -> lblCuentaEstado.setText(tarea.getValue()));
        tarea.setOnFailed(e -> lblCuentaEstado.setText("Meta: no verificable · " + mensaje(tarea.getException())));
        Thread hilo = new Thread(tarea, "whatsapp-cuenta-meta"); hilo.setDaemon(true); hilo.start();
    }
    @FXML private void verificarDatos() { cargar(); }
    @FXML private void verificarAutomatizacion() { cargarDiagnostico(); }
    @FXML private void consultarWebhook() { lblWebhookEstado.setText("No verificable: Meta requiere una URL HTTPS pública autorizada."); }
    @FXML private void enviarPrueba() {
        try {
            String[] s = tablaNumeros.getSelectionModel().getSelectedItem();
            if (s == null) throw new IllegalArgumentException("Seleccione un destinatario autorizado.");
            if (!"AUTORIZADO".equals(s[2]) || !"ACTIVO".equals(s[3])) throw new IllegalStateException("El destinatario debe estar autorizado por Meta y activo localmente.");
            servicio.encolarMensajePrueba(s[1]);
            Alertas.mostrarInfo("Prueba WhatsApp", "Envío individual encolado para " + s[0] + ". n8n lo procesará con hello_world en_US.");
            cargar();
        } catch (Exception e) { Alertas.mostrarError("Prueba WhatsApp", mensaje(e)); }
    }

    @FXML private void abrirCredencialesN8n() {
        try {
            if (!Desktop.isDesktopSupported()) throw new IllegalStateException("No se puede abrir el navegador en esta sesión.");
            Desktop.getDesktop().browse(URI.create("http://127.0.0.1:5678/credentials"));
        } catch (Exception e) { Alertas.mostrarError("Credenciales n8n", mensaje(e)); }
    }

    @FXML private void agregarDestinatario() {
        try {
            TextInputDialog n = new TextInputDialog(); n.setTitle("Nuevo destinatario"); n.setHeaderText("Nombre autorizado"); n.setContentText("Nombre:");
            var rn = n.showAndWait(); if (rn.isEmpty() || rn.get().isBlank()) return;
            TextInputDialog t = new TextInputDialog("+"); t.setTitle("Nuevo destinatario"); t.setHeaderText("Teléfono internacional"); t.setContentText("Teléfono:");
            var rt = t.showAndWait(); if (rt.isEmpty()) return;
            servicio.agregarNumero(rn.get(), rt.get()); cargar();
        } catch (Exception e) { Alertas.mostrarError("Destinatarios", mensaje(e)); }
    }

    @FXML private void editarDestinatario() {
        try {
            String[] s = tablaNumeros.getSelectionModel().getSelectedItem(); if (s == null) throw new IllegalArgumentException("Seleccione un destinatario.");
            Dialog<ButtonType> dialogo = new Dialog<>(); dialogo.setTitle("Editar destinatario autorizado");
            GridPane formulario = new GridPane(); formulario.setHgap(10); formulario.setVgap(9); formulario.setPadding(new javafx.geometry.Insets(12));
            TextField nombre = new TextField(s[0]); TextField telefono = new TextField(s[1]);
            ComboBox<String> estadoLocal = new ComboBox<>(FXCollections.observableArrayList("ACTIVO", "INACTIVO")); estadoLocal.setValue(s[3]);
            ComboBox<String> estadoMeta = new ComboBox<>(FXCollections.observableArrayList("PENDIENTE", "AUTORIZADO", "RECHAZADO")); estadoMeta.setValue(s[2]);
            Label fecha = new Label(s.length > 4 ? s[4] : "—");
            if ("AUTORIZADO".equals(s[2])) estadoMeta.setDisable(true);
            formulario.addRow(0, new Label("Nombre del destinatario"), nombre);
            formulario.addRow(1, new Label("Número telefónico"), telefono);
            formulario.addRow(2, new Label("Estado local"), estadoLocal);
            formulario.addRow(3, new Label("Autorización Meta"), estadoMeta);
            formulario.addRow(4, new Label("Fecha de confirmación"), fecha);
            dialogo.getDialogPane().setContent(formulario); dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, ButtonType.OK);
            dialogo.showAndWait().ifPresent(resultado -> { if (resultado == ButtonType.OK) try {
                servicio.editarNumero(s[1], nombre.getText(), telefono.getText(), "ACTIVO".equals(estadoLocal.getValue()), estadoMeta.getValue()); cargar();
            } catch (Exception e) { Alertas.mostrarError("Destinatarios", mensaje(e)); } });
        } catch (Exception e) { Alertas.mostrarError("Destinatarios", mensaje(e)); }
    }

    @FXML private void alternarDestinatario() {
        try { String[] s = tablaNumeros.getSelectionModel().getSelectedItem(); if (s == null) throw new IllegalArgumentException("Seleccione un destinatario."); servicio.cambiarNumero(s[1], "INACTIVO".equals(s[3])); cargar(); }
        catch (Exception e) { Alertas.mostrarError("Destinatarios", mensaje(e)); }
    }

    @FXML private void confirmarAutorizacionMeta() {
        try {
            String[] s = tablaNumeros.getSelectionModel().getSelectedItem(); if (s == null) throw new IllegalArgumentException("Seleccione un destinatario.");
            WhatsAppConfig c = servicio.obtener();
            if (c == null || !"PRUEBA".equals(c.modo())) throw new IllegalStateException("La confirmación manual solo está permitida en modo PRUEBA.");
            if ("AUTORIZADO".equals(s[2])) { Alertas.mostrarInfo("Autorización Meta", "Este número ya fue confirmado y conserva su autorización vigente."); return; }
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION, "¿Confirma que este número está autorizado como destinatario de prueba en la plataforma Meta?", ButtonType.CANCEL, ButtonType.OK);
            confirmacion.setTitle("Confirmar autorización Meta"); confirmacion.setHeaderText(s[0] + " · " + s[1]);
            confirmacion.showAndWait().ifPresent(r -> { if (r == ButtonType.OK) try { servicio.confirmarAutorizacion(s[1]); cargar(); } catch (Exception e) { Alertas.mostrarError("Autorización Meta", mensaje(e)); } });
        } catch (Exception e) { Alertas.mostrarError("Autorización Meta", mensaje(e)); }
    }

    private String valor(HistorialNotificacion n, int i) {
        return switch (i) {
            case 0 -> n.huesped();
            case 1 -> n.categoriaAnterior() + " → " + n.categoriaNueva();
            case 2 -> n.fechaCreacion() == null ? "—" : n.fechaCreacion().toString();
            case 3 -> estadoLegible(n.estado());
            case 4 -> String.valueOf(n.intentos());
            default -> n.ultimoError() == null || n.ultimoError().isBlank() ? "Sin observaciones" : n.ultimoError();
        };
    }

    private String estadoLegible(String estado) {
        return switch (estado == null ? "" : estado) {
            case "PENDIENTE" -> "Pendiente"; case "PROCESANDO" -> "Procesando"; case "ACEPTADA" -> "Enviado a WhatsApp";
            case "ENTREGADA" -> "Entregado"; case "ERROR_TEMPORAL", "ERROR_PERMANENTE" -> "Error";
            case "RESULTADO_INCIERTO" -> "Resultado incierto"; case "CANCELADA" -> "Cancelado"; default -> "Sin estado";
        };
    }

    private String mensaje(Throwable e) { return e == null || e.getMessage() == null ? "Error no especificado" : e.getMessage(); }
}

