package untrm.hotel_san_antonio.controlador;

import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.print.PrinterJob;
import javafx.stage.FileChooser;
import javafx.scene.layout.VBox;
import javafx.scene.control.TabPane;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.layout.GridPane;
import javafx.collections.FXCollections;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import untrm.hotel_san_antonio.controlador.util.Navegacion;
import untrm.hotel_san_antonio.modelo.PreferenciaHuesped;
import untrm.hotel_san_antonio.modelo.SeguimientoCliente;
import untrm.hotel_san_antonio.modelo.EstadiaCRM;
import untrm.hotel_san_antonio.modelo.ConsumoCRM;
import untrm.hotel_san_antonio.controlador.util.Alertas;
import untrm.hotel_san_antonio.modelo.PerfilCliente;
import untrm.hotel_san_antonio.modelo.ClienteResumen;
import untrm.hotel_san_antonio.modelo.MovimientoPuntos;
import untrm.hotel_san_antonio.modelo.Beneficio;
import untrm.hotel_san_antonio.modelo.servicio.ClienteCRMService;
import untrm.hotel_san_antonio.modelo.servicio.FidelizacionService;
import untrm.hotel_san_antonio.modelo.servicio.HuespedService;
import untrm.hotel_san_antonio.modelo.servicio.BeneficioService;
import untrm.hotel_san_antonio.controlador.util.ExportarArchivo;
import untrm.hotel_san_antonio.modelo.util.PdfTabla;
import untrm.hotel_san_antonio.modelo.util.TablaExportable;
import untrm.hotel_san_antonio.modelo.util.XlsxTabla;
import untrm.hotel_san_antonio.modelo.CredencialQR;
import untrm.hotel_san_antonio.modelo.servicio.CredencialQRService;
import untrm.hotel_san_antonio.modelo.servicio.TarjetaSocioService;

public class PerfilClienteController {
    @FXML private VBox root;
    @FXML private TabPane tabsPerfil;
    @FXML private Label lblCliente, lblEstado, lblCanal, lblConsentimiento, lblPuntos, lblError;
    @FXML private javafx.scene.control.CheckBox chkConsentimientoWhatsapp;
    @FXML private Label lblNombre, lblDocumento, lblTelefono, lblEmail, lblEstadias, lblNoches, lblGasto, lblNivel, lblSegmento;
    @FXML private Label lblResumenNombre, lblResumenDocumento, lblResumenTelefono, lblResumenEmail, lblResumenEstadias, lblResumenNoches, lblResumenGasto, lblResumenPuntos, lblResumenNivel;
    @FXML private Label lblHabitacionFavorita, lblUltimaEstadia, lblPromedioNoches, lblTotalReservas, lblTotalNoches, lblPromedioEstadias, lblEstadiasCompletadas;
    @FXML private Label lblConsumoTotal, lblTicketPromedio, lblConsumoEstancia, lblCategoriaFrecuente, lblConsumoPeriodo, lblResumenConsumoEstancia, lblResumenTicket;
    @FXML private Label lblNivelFidelizacion, lblSaldoFidelizacion, lblMovimientosPuntos, lblBeneficiosUsados, lblSiguienteNivel, lblProgresoPuntos;
    @FXML private Label lblCodigoSocio, lblEstadoTarjeta, lblFechaEmision;
    @FXML private Button btnAfiliarRewards, btnEmitirTarjetaRewards, btnReimprimirTarjetaRewards, btnRevocarTarjetaRewards;
    @FXML private javafx.scene.control.ProgressBar barraProgresoFidelizacion;
    @FXML private TableView<MovimientoPuntos> tablaMovimientosPuntos;
    @FXML private TableView<Beneficio> tablaBeneficiosDisponibles;
    @FXML private TableView<PreferenciaHuesped> tablaPreferencias;
    @FXML private TableView<SeguimientoCliente> tablaSeguimientos, tablaTimelineSeguimientos;
    @FXML private TableView<EstadiaCRM> tablaEstancias;
    @FXML private TableView<ConsumoCRM> tablaConsumos;
    @FXML private TextField txtTipoPreferencia, txtValorPreferencia, txtCanalSeguimiento, txtTipoSeguimiento;
    @FXML private TextArea txtDescripcionSeguimiento;
    @FXML private DatePicker fechaSeguimiento;
    @FXML private javafx.scene.control.ComboBox<String> cmbEstadiasFecha, cmbEstadiasEstado, cmbConsumoPeriodo, cmbTimelinePeriodo, cmbSeguimientoCanal, cmbSeguimientoEstado;
    private final ClienteCRMService clientes = new ClienteCRMService();
    private final FidelizacionService fidelizacion = new FidelizacionService();
    private final BeneficioService beneficios = new BeneficioService();
    private final HuespedService huespedes = new HuespedService();
    private final CredencialQRService credencialesQR = new CredencialQRService();
    private final TarjetaSocioService tarjetas = new TarjetaSocioService();
    private untrm.hotel_san_antonio.modelo.Huesped ultimoHuespedRewards;
    private CredencialQR ultimaCredencialRewards;
    private String ultimoContenidoQRRewards;
    private int idHuesped;
    private java.util.List<EstadiaCRM> estanciasCargadas = java.util.List.of();
    private java.util.List<ConsumoCRM> consumosCargados = java.util.List.of();
    private java.util.List<SeguimientoCliente> seguimientosCargados = java.util.List.of();

    public void iniciar(int id) { idHuesped = id; cargar(); }

    @FXML public void initialize() {
        if (root != null) {
            Runnable responsive = () -> {
                boolean compacto = root.getWidth() > 0 && root.getWidth() < 1120;
                root.getStyleClass().removeAll("crm-compact", "crm-wide");
                root.getStyleClass().add(compacto ? "crm-compact" : "crm-wide");
            };
            root.widthProperty().addListener((obs, antes, ahora) -> responsive.run());
            javafx.application.Platform.runLater(responsive);
        }

        if (tablaEstancias != null) tablaEstancias.setPrefHeight(220);
        columna(tablaPreferencias, "Preferencia", PreferenciaHuesped::getTipo, 150);
        columna(tablaPreferencias, "Detalle", PreferenciaHuesped::getValor, 260);
        columna(tablaPreferencias, "Estado", PreferenciaHuesped::getEstado, 110);
        columna(tablaSeguimientos, "Fecha", s -> s.getFechaRegistro() == null ? "" : s.getFechaRegistro().toLocalDate().toString(), 120);
        columna(tablaSeguimientos, "Canal", SeguimientoCliente::getCanal, 110);
        columna(tablaSeguimientos, "Tipo", SeguimientoCliente::getTipo, 130);
        columna(tablaSeguimientos, "Descripción", SeguimientoCliente::getDescripcion, 360);
        columna(tablaTimelineSeguimientos, "Fecha", s -> s.getFechaRegistro() == null ? "" : s.getFechaRegistro().toLocalDate().toString(), 105);
        columna(tablaTimelineSeguimientos, "Canal", SeguimientoCliente::getCanal, 100);
        columna(tablaTimelineSeguimientos, "Interacción", SeguimientoCliente::getDescripcion, 330);
        columna(tablaTimelineSeguimientos, "Próximo", s -> s.getProximaFecha() == null ? "Sin fecha" : s.getProximaFecha().toString(), 110);
        columna(tablaEstancias, "Reserva", EstadiaCRM::codigo, 100); columna(tablaEstancias, "Ingreso", e -> e.ingreso().toString(), 110); columna(tablaEstancias, "Salida", e -> e.salida().toString(), 110); columna(tablaEstancias, "Habitación", e -> e.habitacion(), 100); columna(tablaEstancias, "Noches", e -> String.valueOf(e.noches()), 80); columna(tablaEstancias, "Importe", e -> "S/ " + e.importe(), 110); columna(tablaEstancias, "Estado", EstadiaCRM::estado, 110);
        columna(tablaConsumos, "Fecha", e -> e.fecha().toString(), 110); columna(tablaConsumos, "Categoría", ConsumoCRM::categoria, 130); columna(tablaConsumos, "Concepto", ConsumoCRM::concepto, 260); columna(tablaConsumos, "Importe", e -> "S/ " + e.importe(), 110); columna(tablaConsumos, "Estado", ConsumoCRM::estado, 110);
        columna(tablaMovimientosPuntos, "Fecha", m -> m.getFechaRegistro() == null ? "" : m.getFechaRegistro().toLocalDate().toString(), 105);
        columna(tablaMovimientosPuntos, "Concepto", MovimientoPuntos::getDescripcion, 220);
        columna(tablaMovimientosPuntos, "Movimiento", m -> (m.getPuntos() >= 0 ? "+" : "") + String.format("%,d pts", m.getPuntos()), 120);
        columna(tablaMovimientosPuntos, "Saldo", m -> String.format("%,d pts", m.getPuntos()), 105);
        columna(tablaBeneficiosDisponibles, "Beneficio", Beneficio::getNombre, 190);
        columna(tablaBeneficiosDisponibles, "Detalle", Beneficio::getDescripcion, 240);
        columna(tablaBeneficiosDisponibles, "Puntos", b -> String.format("%,d pts", b.getPuntosRequeridos()), 105);
        if (cmbEstadiasFecha != null) { cmbEstadiasFecha.getItems().setAll("Todas las fechas", "Últimos 7 días", "Últimos 30 días", "Últimos 3 meses", "Últimos 12 meses"); cmbEstadiasFecha.setValue("Todas las fechas"); cmbEstadiasFecha.valueProperty().addListener((o,a,b) -> aplicarFiltrosEstancias()); }
        if (cmbEstadiasEstado != null) { cmbEstadiasEstado.getItems().setAll("Todos los estados", "FINALIZADA", "PENDIENTE", "CANCELADA"); cmbEstadiasEstado.setValue("Todos los estados"); cmbEstadiasEstado.valueProperty().addListener((o,a,b) -> aplicarFiltrosEstancias()); }
        if (cmbConsumoPeriodo != null) { cmbConsumoPeriodo.getItems().setAll("Últimos 12 meses", "Últimos 30 días", "Últimos 3 meses", "Últimos 6 meses"); cmbConsumoPeriodo.setValue("Últimos 12 meses"); cmbConsumoPeriodo.valueProperty().addListener((o,a,b) -> aplicarFiltrosConsumos()); }
        if (cmbTimelinePeriodo != null) { cmbTimelinePeriodo.getItems().setAll("Últimos 6 meses", "Últimos 30 días", "Último año", "Todo el historial"); cmbTimelinePeriodo.setValue("Últimos 6 meses"); cmbTimelinePeriodo.valueProperty().addListener((o,a,b) -> aplicarFiltrosSeguimientos()); }
        if (cmbSeguimientoCanal != null) { cmbSeguimientoCanal.getItems().setAll("Todos los canales", "Teléfono", "Correo", "Mensaje"); cmbSeguimientoCanal.setValue("Todos los canales"); cmbSeguimientoCanal.valueProperty().addListener((o,a,b) -> aplicarFiltrosSeguimientos()); }
        if (cmbSeguimientoEstado != null) { cmbSeguimientoEstado.getItems().setAll("Todos los estados", "ABIERTO", "COMPLETADO", "RESPONDIDO"); cmbSeguimientoEstado.setValue("Todos los estados"); cmbSeguimientoEstado.valueProperty().addListener((o,a,b) -> aplicarFiltrosSeguimientos()); }
    }

    private <T,V> void columna(TableView<T> tabla, String titulo, java.util.function.Function<T,V> valor, double ancho) {
        if (tabla == null) return;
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
            if (chkConsentimientoWhatsapp != null) chkConsentimientoWhatsapp.setSelected(perfil != null && perfil.isConsentimientoWhatsapp());
            lblPuntos.setText(String.valueOf(fidelizacion.saldo(idHuesped)));
             actualizarTarjetaRewards();
            actualizarFidelizacion();
            cargarActividad();
            lblError.setText("");
        } catch (SQLException | RuntimeException e) { lblError.setText(e.getMessage()); }
    }

    private void actualizarTarjetaRewards() {
        if (lblEstadoTarjeta == null) return;
        try {
            CredencialQR tarjeta = credencialesQR.activa(idHuesped);
            boolean afiliado = clientes.perfil(idHuesped) != null;
            lblEstadoTarjeta.setText(tarjeta == null ? (afiliado ? "Afiliado · sin tarjeta" : "Sin afiliación") : "ACTIVA");
            lblCodigoSocio.setText(tarjeta == null ? "—" : String.valueOf(tarjeta.id()));
            lblFechaEmision.setText(tarjeta == null || tarjeta.fechaEmision() == null ? "—" : tarjeta.fechaEmision().toLocalDate().toString());
            if (btnAfiliarRewards != null) btnAfiliarRewards.setDisable(afiliado);
            if (btnEmitirTarjetaRewards != null) btnEmitirTarjetaRewards.setDisable(tarjeta != null);
            if (btnReimprimirTarjetaRewards != null) btnReimprimirTarjetaRewards.setDisable(ultimoContenidoQRRewards == null);
            if (btnRevocarTarjetaRewards != null) btnRevocarTarjetaRewards.setDisable(tarjeta == null);
        } catch (SQLException | RuntimeException e) {
            lblEstadoTarjeta.setText("Migración QR pendiente");
            lblCodigoSocio.setText("—");
            lblFechaEmision.setText("—");
            if (btnAfiliarRewards != null) btnAfiliarRewards.setDisable(true);
            if (btnEmitirTarjetaRewards != null) btnEmitirTarjetaRewards.setDisable(true);
            if (btnReimprimirTarjetaRewards != null) btnReimprimirTarjetaRewards.setDisable(true);
            if (btnRevocarTarjetaRewards != null) btnRevocarTarjetaRewards.setDisable(true);
        }
    }

    @FXML private void afiliarRewards() {
        try {
            credencialesQR.afiliar(idHuesped);
            Alertas.mostrarInfo("San Antonio Rewards", "El huésped fue afiliado al programa.");
            actualizarTarjetaRewards();
        } catch (Exception e) { lblError.setText(e.getMessage()); }
    }

    @FXML private void emitirTarjetaRewards() {
        try {
            var huesped = huespedes.buscarPorId(idHuesped);
            if (huesped == null) throw new IllegalStateException("No se encontró el huésped.");
            var emision = credencialesQR.emitir(idHuesped);
            ultimoHuespedRewards = huesped;
            ultimaCredencialRewards = emision.credencial();
            ultimoContenidoQRRewards = emision.contenidoQR();
            imprimirYGuardarTarjeta(false);
            actualizarTarjetaRewards();
        } catch (Exception e) {
            lblError.setText(e.getMessage());
        }
    }

    /** Reutiliza el perfil y abre la ventana responsiva de tarjeta tras un registro. */
    public void mostrarTarjetaEmitida(CredencialQRService.Emision emision, untrm.hotel_san_antonio.modelo.Huesped huesped) {
        mostrarTarjetaEmitida(emision, huesped, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    /** Abre la tarjeta automática sin volver a emitir credenciales ni registrar el alojamiento. */
    public void mostrarTarjetaEmitida(CredencialQRService.Emision emision, untrm.hotel_san_antonio.modelo.Huesped huesped,
            BigDecimal importePagado, BigDecimal importePendiente) {
        if (emision == null || huesped == null) return;
        ultimoHuespedRewards = huesped;
        ultimaCredencialRewards = emision.credencial();
        ultimoContenidoQRRewards = emision.contenidoQR();
        BigDecimal pagado = importePagado == null ? BigDecimal.ZERO : importePagado.max(BigDecimal.ZERO);
        BigDecimal pendiente = importePendiente == null ? BigDecimal.ZERO : importePendiente.max(BigDecimal.ZERO);
        javafx.application.Platform.runLater(() -> mostrarVentanaTarjeta(emision, huesped, pagado, pendiente));
    }

    private void mostrarVentanaTarjeta(CredencialQRService.Emision emision,
            untrm.hotel_san_antonio.modelo.Huesped huesped, BigDecimal pagado, BigDecimal pendiente) {
        java.nio.file.Path temporal = null;
        java.nio.file.Path posterior = null;
        try {
            temporal = tarjetas.generarTemporal(huesped, emision.credencial(), emision.contenidoQR());
            posterior = tarjetas.generarTemporalPosterior(huesped, emision.credencial(), emision.contenidoQR());
            javafx.stage.Stage owner = root != null && root.getScene() != null
                    ? (javafx.stage.Stage) root.getScene().getWindow() : null;
            Dialog<Void> dialogo = new Dialog<>();
            dialogo.setTitle("San Antonio Rewards · Tarjeta de socio");
            dialogo.setResizable(true);
            if (owner != null) dialogo.initOwner(owner);

            javafx.geometry.Rectangle2D pantalla = javafx.stage.Screen.getPrimary().getVisualBounds();
            double ancho = Math.max(720, pantalla.getWidth() * 0.88);
            double alto = Math.max(560, pantalla.getHeight() * 0.88);
            DialogPane pane = dialogo.getDialogPane();
            pane.setPrefSize(Math.min(ancho, pantalla.getWidth() * 0.92), Math.min(alto, pantalla.getHeight() * 0.92));
            pane.setHeader(null);
            pane.getButtonTypes().clear();
            pane.setStyle("-fx-background-color: #fffdf9; -fx-padding: 18;");

            ImageView tarjeta = new ImageView(new Image(temporal.toUri().toString()));
            tarjeta.setPreserveRatio(true);
            // La tarjeta física se mantiene en una escala legible, sin ocupar toda la ventana.
            tarjeta.setFitWidth(Math.min(640, Math.max(480, ancho - 260)));
            tarjeta.setSmooth(true);
            javafx.scene.layout.StackPane tarjetaBox = new javafx.scene.layout.StackPane(tarjeta);
            tarjetaBox.setStyle("-fx-background-color: #f8f1e7; -fx-padding: 10; -fx-border-color: #ead7b6; -fx-border-radius: 8; -fx-background-radius: 8;");
            ImageView tarjetaPosterior = new ImageView(new Image(posterior.toUri().toString()));
            tarjetaPosterior.setPreserveRatio(true); tarjetaPosterior.setFitWidth(tarjeta.getFitWidth()); tarjetaPosterior.setSmooth(true);
            javafx.scene.layout.StackPane posteriorBox = new javafx.scene.layout.StackPane(tarjetaPosterior);
            posteriorBox.setStyle("-fx-background-color: #f8f1e7; -fx-padding: 10; -fx-border-color: #ead7b6; -fx-border-radius: 8; -fx-background-radius: 8;");

            String nivel = lblNivel == null || lblNivel.getText() == null || lblNivel.getText().isBlank() ? "Clásico" : lblNivel.getText();
            int categoria = 0;
            int canjeables = 0;
            try {
                categoria = fidelizacion.saldoCategoria(huesped.getIdHuesped());
                canjeables = fidelizacion.saldo(huesped.getIdHuesped());
            } catch (SQLException ignored) {
                // La tarjeta sigue pudiendo visualizarse aunque la consulta de resumen falle.
            }

            javafx.scene.layout.GridPane datos = new javafx.scene.layout.GridPane();
            datos.setHgap(28); datos.setVgap(8);
            datos.setStyle("-fx-padding: 4 0 0 0;");
            agregarDatoTarjeta(datos, 0, 0, "Código de socio", String.format("HSA-%06d", emision.credencial().id()));
            agregarDatoTarjeta(datos, 1, 0, "Miembro desde", emision.credencial().fechaEmision() == null ? "—" : String.valueOf(emision.credencial().fechaEmision().toLocalDate().getYear()));
            agregarDatoTarjeta(datos, 0, 1, "Categoría actual", nivel);
            agregarDatoTarjeta(datos, 1, 1, "Consumo elegible pagado", "S/ " + pagado.setScale(2, RoundingMode.HALF_UP).toPlainString());
            agregarDatoTarjeta(datos, 0, 2, "Primeros puntos de categoría", "+" + categoria);
            agregarDatoTarjeta(datos, 1, 2, "Puntos canjeables", String.valueOf(canjeables));
            agregarDatoTarjeta(datos, 0, 3, "Puntos pendientes", pendiente.signum() > 0 ? "Por confirmar" : "0");

            javafx.scene.control.ProgressBar progreso = new javafx.scene.control.ProgressBar(barraProgresoFidelizacion == null ? 0 : barraProgresoFidelizacion.getProgress());
            progreso.setMaxWidth(Double.MAX_VALUE);
            progreso.setPrefHeight(12);
            javafx.scene.control.Label textoProgreso = new javafx.scene.control.Label(lblProgresoPuntos == null ? "Progreso hacia el siguiente rango" : lblProgresoPuntos.getText());
            textoProgreso.setStyle("-fx-text-fill: #725b45; -fx-font-size: 12px;");

            javafx.scene.layout.HBox acciones = new javafx.scene.layout.HBox(8);
            acciones.setAlignment(javafx.geometry.Pos.CENTER);
            javafx.scene.control.Button imprimir = botonTarjeta("▣  Imprimir tarjeta", true);
            javafx.scene.control.Button descargar = botonTarjeta("⇩  Descargar tarjeta", false);
            javafx.scene.control.Button verPerfil = botonTarjeta("Ver perfil", false);
            javafx.scene.control.Button finalizar = botonTarjeta("Finalizar", false);
            javafx.scene.layout.HBox.setHgrow(imprimir, javafx.scene.layout.Priority.ALWAYS);
            javafx.scene.layout.HBox.setHgrow(descargar, javafx.scene.layout.Priority.ALWAYS);
            javafx.scene.layout.HBox.setHgrow(verPerfil, javafx.scene.layout.Priority.ALWAYS);
            javafx.scene.layout.HBox.setHgrow(finalizar, javafx.scene.layout.Priority.ALWAYS);
            imprimir.setMaxWidth(Double.MAX_VALUE); descargar.setMaxWidth(Double.MAX_VALUE); verPerfil.setMaxWidth(Double.MAX_VALUE); finalizar.setMaxWidth(Double.MAX_VALUE);
            acciones.getChildren().addAll(imprimir, descargar, verPerfil, finalizar);

            javafx.scene.control.Label frenteTitulo = new javafx.scene.control.Label("Parte delantera");
            javafx.scene.control.Label posteriorTitulo = new javafx.scene.control.Label("Parte posterior");
            frenteTitulo.setStyle("-fx-text-fill: #725b45; -fx-font-size: 12px;");
            posteriorTitulo.setStyle("-fx-text-fill: #725b45; -fx-font-size: 12px;");
            javafx.scene.layout.VBox contenido = new javafx.scene.layout.VBox(12, frenteTitulo, tarjetaBox, posteriorTitulo, posteriorBox, datos,
                    new javafx.scene.control.Separator(), new javafx.scene.control.Label("Progreso hacia la siguiente categoría"), progreso, textoProgreso, acciones);
            contenido.setFillWidth(true);
            javafx.scene.control.ScrollPane desplazamiento = new javafx.scene.control.ScrollPane(contenido);
            desplazamiento.setFitToWidth(true);
            desplazamiento.setHbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER);
            desplazamiento.setVbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.ALWAYS);
            desplazamiento.setPannable(true);
            desplazamiento.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
            pane.setContent(desplazamiento);

            java.nio.file.Path archivoTemporal = temporal;
            java.nio.file.Path archivoPosterior = posterior;
            boolean[] cierreSolicitado = {false};
            imprimir.setOnAction(e -> imprimirTarjetasVentana(tarjeta, tarjetaPosterior, dialogo));
            descargar.setOnAction(e -> descargarTarjetasVentana(archivoTemporal, archivoPosterior, dialogo));
            verPerfil.setOnAction(e -> mostrarPerfilDespues(dialogo));
            finalizar.setOnAction(e -> mostrarPerfilDespues(dialogo));
            // Fuerza el cierre real del X nativo y evita que el perfil quede oculto.
            dialogo.setOnCloseRequest(e -> {
                if (!cierreSolicitado[0]) {
                    e.consume();
                    cierreSolicitado[0] = true;
                    dialogo.close();
                }
            });
            dialogo.setOnHidden(e -> {
                try { java.nio.file.Files.deleteIfExists(archivoTemporal); java.nio.file.Files.deleteIfExists(archivoPosterior); }
                catch (java.io.IOException ignored) {}
                // El cierre nativo X también debe devolver al perfil, no dejarlo oculto.
                if (owner != null) {
                    owner.show();
                    owner.toFront();
                }
            });
            // Durante el registro se ve primero la tarjeta; el perfil aparece después de una acción.
            if (owner != null) owner.hide();
            dialogo.show();
        } catch (Exception e) {
            if (temporal != null) try { java.nio.file.Files.deleteIfExists(temporal); } catch (java.io.IOException ignored) {}
            if (posterior != null) try { java.nio.file.Files.deleteIfExists(posterior); } catch (java.io.IOException ignored) {}
            if (lblError != null) lblError.setText(e.getMessage());
        }
    }

    private void agregarDatoTarjeta(javafx.scene.layout.GridPane datos, int columna, int fila, String titulo, String valor) {
        javafx.scene.layout.VBox bloque = new javafx.scene.layout.VBox(2);
        Label etiqueta = new Label(titulo); etiqueta.setStyle("-fx-text-fill: #725b45; -fx-font-size: 12px;");
        Label dato = new Label(valor); dato.setStyle("-fx-text-fill: #3b210f; -fx-font-size: 17px; -fx-font-weight: bold;");
        bloque.getChildren().addAll(etiqueta, dato);
        datos.add(bloque, columna, fila);
    }

    private javafx.scene.control.Button botonTarjeta(String texto, boolean principal) {
        javafx.scene.control.Button boton = new javafx.scene.control.Button(texto);
        boton.setStyle(principal
                ? "-fx-background-color: #b8862d; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12 18;"
                : "-fx-background-color: white; -fx-text-fill: #3b210f; -fx-border-color: #d6b06c; -fx-padding: 12 18;");
        return boton;
    }

    private void imprimirTarjetasVentana(ImageView frente, ImageView posterior, Dialog<?> dialogo) {
        PrinterJob trabajo = PrinterJob.createPrinterJob();
        if (trabajo == null || !trabajo.printPage(frente) || !trabajo.printPage(posterior) || !trabajo.endJob()) {
            Alertas.mostrarAdvertencia("San Antonio Rewards", "No se pudo enviar la tarjeta a una impresora disponible. Puedes reintentar sin registrar nuevamente al huésped.");
            return;
        }
        Alertas.mostrarInfo("San Antonio Rewards", "Tarjeta enviada a la impresora.");
        mostrarPerfilDespues(dialogo);
    }

    private void descargarTarjetasVentana(java.nio.file.Path frente, java.nio.file.Path posterior, Dialog<?> dialogo) {
        FileChooser selector = new FileChooser();
        selector.setTitle("Guardar tarjeta San Antonio Rewards");
        selector.setInitialFileName("tarjeta_rewards_" + idHuesped + "_frente.png");
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imagen PNG", "*.png"));
        java.io.File destino = selector.showSaveDialog(dialogo.getDialogPane().getScene().getWindow());
        if (destino == null) return;
        try {
            java.nio.file.Files.copy(frente, destino.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            java.nio.file.Path destinoPosterior = destino.toPath().resolveSibling(
                    destino.getName().replaceFirst("(?i)\\.png$", "_posterior.png"));
            java.nio.file.Files.copy(posterior, destinoPosterior, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            if (java.awt.Desktop.isDesktopSupported()) java.awt.Desktop.getDesktop().open(destino.getParentFile());
            mostrarPerfilDespues(dialogo);
        } catch (Exception e) {
            Alertas.mostrarError("Descarga", "No se pudo guardar o abrir la carpeta de la tarjeta.\n\n" + e.getMessage());
        }
    }

    private void mostrarPerfilDespues(Dialog<?> dialogo) {
        dialogo.close();
        if (root != null && root.getScene() != null && root.getScene().getWindow() != null) {
            javafx.stage.Window ventana = root.getScene().getWindow();
            if (ventana instanceof javafx.stage.Stage stage) {
                stage.show();
                stage.toFront();
            }
        }
    }

    @FXML private void reimprimirTarjetaRewards() {
        try {
            if (ultimoHuespedRewards == null || ultimaCredencialRewards == null || ultimoContenidoQRRewards == null) {
                Alertas.mostrarAdvertencia("San Antonio Rewards", "La reimpresión solo está disponible mientras esta sesión conserva el código QR.");
                return;
            }
            imprimirYGuardarTarjeta(true);
        } catch (Exception e) { lblError.setText(e.getMessage()); }
    }

    private void imprimirYGuardarTarjeta(boolean reimpresion) throws java.io.IOException {
        java.nio.file.Path temporal = tarjetas.generarTemporal(ultimoHuespedRewards, ultimaCredencialRewards, ultimoContenidoQRRewards);
        try {
            FileChooser selector = new FileChooser();
            selector.setTitle("Guardar tarjeta San Antonio Rewards");
            selector.setInitialFileName("tarjeta_rewards_" + idHuesped + ".png");
            selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imagen PNG", "*.png"));
            java.io.File destino = selector.showSaveDialog(lblCliente.getScene().getWindow());
            if (destino != null) java.nio.file.Files.copy(temporal, destino.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            ImageView vista = new ImageView(new Image(temporal.toUri().toString()));
            vista.setPreserveRatio(true); vista.setFitWidth(620);
            PrinterJob trabajo = PrinterJob.createPrinterJob();
            if (trabajo == null || !trabajo.printPage(vista) || !trabajo.endJob()) {
                throw new IllegalStateException("No se pudo enviar la tarjeta a una impresora disponible.");
            }
            Alertas.mostrarInfo("San Antonio Rewards", (reimpresion ? "Tarjeta reimpresa" : "Tarjeta emitida")
                    + " y enviada a la impresora." + (destino == null ? "" : " También se guardó el PNG seleccionado."));
        } finally {
            java.nio.file.Files.deleteIfExists(temporal);
        }
    }

    @FXML private void revocarTarjetaRewards() {
        try {
            credencialesQR.revocar(idHuesped, "Revocación solicitada desde el perfil");
            Alertas.mostrarInfo("San Antonio Rewards", "La tarjeta fue revocada. Los puntos y la afiliación se conservaron.");
            actualizarTarjetaRewards();
        } catch (Exception e) { lblError.setText(e.getMessage()); }
    }

    private void actualizarFidelizacion() {
        try {
            var movimientos = fidelizacion.movimientos(idHuesped);
            int saldo = fidelizacion.saldo(idHuesped);
            int puntosCategoria = fidelizacion.saldoCategoria(idHuesped);
            var asignados = beneficios.delCliente(idHuesped);
            if (tablaMovimientosPuntos != null) tablaMovimientosPuntos.setItems(FXCollections.observableArrayList(movimientos));
            if (tablaBeneficiosDisponibles != null) tablaBeneficiosDisponibles.setItems(FXCollections.observableArrayList(beneficios.disponibles()));
            long usados = asignados.stream().filter(a -> "CANJEADO".equalsIgnoreCase(a.getEstado()) || a.getPuntosUtilizados() > 0).count();
            if (lblNivelFidelizacion != null) lblNivelFidelizacion.setText(lblNivel == null ? "Sin nivel" : lblNivel.getText());
            if (lblSaldoFidelizacion != null) lblSaldoFidelizacion.setText(String.format("%,d pts", saldo));
            if (lblMovimientosPuntos != null) lblMovimientosPuntos.setText(String.valueOf(movimientos.size()));
            if (lblBeneficiosUsados != null) lblBeneficiosUsados.setText(String.valueOf(usados));
            var niveles = fidelizacion.niveles().stream().sorted(java.util.Comparator.comparingInt(n -> n.getPuntosMinimos())).toList();
            var actual = niveles.stream().filter(n -> n.getNombre().equalsIgnoreCase(lblNivel == null ? "" : lblNivel.getText())).findFirst().orElse(null);
            var siguiente = actual == null ? niveles.stream().findFirst().orElse(null) : niveles.stream().filter(n -> n.getPuntosMinimos() > actual.getPuntosMinimos()).findFirst().orElse(null);
            int meta = siguiente == null ? Math.max(1, puntosCategoria) : siguiente.getPuntosMinimos();
            double progreso = siguiente == null ? 1d : Math.max(0d, Math.min(1d, puntosCategoria / (double) meta));
            if (barraProgresoFidelizacion != null) barraProgresoFidelizacion.setProgress(progreso);
            if (lblSiguienteNivel != null) lblSiguienteNivel.setText(siguiente == null ? "Nivel máximo" : siguiente.getNombre());
            if (lblProgresoPuntos != null) lblProgresoPuntos.setText(String.format("%,d de %,d puntos de categoría", puntosCategoria, meta));
        } catch(SQLException|RuntimeException e){ if(lblError!=null)lblError.setText(e.getMessage()); }
    }

    @FXML private void actualizar() { cargar(); }
    @FXML private void actualizarConsentimientoWhatsapp() { try { clientes.actualizarConsentimientoWhatsapp(idHuesped, chkConsentimientoWhatsapp.isSelected()); cargar(); } catch (Exception e) { if (lblError != null) lblError.setText(e.getMessage()); } }
    @FXML private void editarPerfil() {
        try {
            var h=huespedes.buscarPorId(idHuesped); if(h==null)throw new IllegalStateException("No se encontró el huésped.");
            Dialog<ButtonType> d=new Dialog<>(); d.setTitle("Editar perfil del huésped"); DialogPane p=d.getDialogPane(); GridPane g=new GridPane(); g.setHgap(10); g.setVgap(10);
            TextField nombres=new TextField(h.getNombres()), apellidos=new TextField(h.getApellidos()), telefono=new TextField(h.getTelefono()==null?"":h.getTelefono()), email=new TextField(h.getEmail()==null?"":h.getEmail());
            g.addRow(0,new Label("Nombres"),nombres); g.addRow(1,new Label("Apellidos"),apellidos); g.addRow(2,new Label("Teléfono"),telefono); g.addRow(3,new Label("Correo"),email); p.setContent(g); p.getButtonTypes().addAll(ButtonType.CANCEL,ButtonType.OK);
            d.showAndWait().ifPresent(b->{if(b==ButtonType.OK)try{if(nombres.getText().isBlank()||apellidos.getText().isBlank())throw new IllegalArgumentException("Nombres y apellidos son obligatorios.");huespedes.actualizarPerfil(idHuesped,nombres.getText().trim(),apellidos.getText().trim(),telefono.getText().trim(),email.getText().trim());cargar();}catch(Exception e){lblError.setText(e.getMessage());}});
        } catch(Exception e){lblError.setText(e.getMessage());}
    }
    private void cargarActividad() {
        try {
            if (tablaPreferencias != null) tablaPreferencias.setItems(FXCollections.observableArrayList(clientes.preferencias(idHuesped)));
            seguimientosCargados = clientes.seguimientos(idHuesped);
            estanciasCargadas = clientes.estancias(idHuesped);
            consumosCargados = clientes.consumos(idHuesped);
            aplicarFiltrosSeguimientos();
            aplicarFiltrosEstancias();
            aplicarFiltrosConsumos();
            actualizarInsights();
            actualizarConsumos();
        } catch (SQLException | RuntimeException e) { lblError.setText(e.getMessage()); }
    }
    private LocalDate fechaDesde(String periodo, LocalDate referencia) {
        if (periodo == null || periodo.startsWith("Todas") || periodo.startsWith("Todo")) return null;
        if (periodo.contains("7 días")) return referencia.minusDays(7);
        if (periodo.contains("30 días")) return referencia.minusDays(30);
        if (periodo.contains("3 meses")) return referencia.minusMonths(3);
        if (periodo.contains("6 meses")) return referencia.minusMonths(6);
        if (periodo.contains("12 meses") || periodo.contains("año")) return referencia.minusMonths(12);
        return null;
    }
    private void aplicarFiltrosEstancias() {
        if (tablaEstancias == null) return;
        LocalDate desde=fechaDesde(cmbEstadiasFecha == null ? null : cmbEstadiasFecha.getValue(), LocalDate.now());
        String estado=cmbEstadiasEstado == null ? "Todos los estados" : cmbEstadiasEstado.getValue();
        var filtradas=estanciasCargadas.stream().filter(e -> desde == null || !e.ingreso().isBefore(desde)).filter(e -> estado == null || estado.startsWith("Todos") || estado.equalsIgnoreCase(e.estado())).toList();
        tablaEstancias.setItems(FXCollections.observableArrayList(filtradas)); actualizarInsights();
    }
    private void aplicarFiltrosConsumos() {
        if (tablaConsumos == null) return;
        LocalDate desde=fechaDesde(cmbConsumoPeriodo == null ? null : cmbConsumoPeriodo.getValue(), LocalDate.now());
        tablaConsumos.setItems(FXCollections.observableArrayList(consumosCargados.stream().filter(c -> desde == null || !c.fecha().isBefore(desde)).toList())); actualizarConsumos();
    }
    private void aplicarFiltrosSeguimientos() {
        if (tablaSeguimientos == null) return;
        LocalDate desde=fechaDesde(cmbTimelinePeriodo == null ? null : cmbTimelinePeriodo.getValue(), LocalDate.now());
        String canal=cmbSeguimientoCanal == null ? "Todos los canales" : cmbSeguimientoCanal.getValue();
        String estado=cmbSeguimientoEstado == null ? "Todos los estados" : cmbSeguimientoEstado.getValue();
        var filtrados=seguimientosCargados.stream().filter(s -> desde == null || s.getFechaRegistro() == null || !s.getFechaRegistro().toLocalDate().isBefore(desde)).filter(s -> canal == null || canal.startsWith("Todos") || canal.equalsIgnoreCase(s.getCanal())).filter(s -> estado == null || estado.startsWith("Todos") || estado.equalsIgnoreCase(s.getEstado())).toList();
        tablaSeguimientos.setItems(FXCollections.observableArrayList(filtrados)); if(tablaTimelineSeguimientos != null) tablaTimelineSeguimientos.setItems(FXCollections.observableArrayList(filtrados));
    }
    @FXML private void limpiarFiltrosEstancias() {
        if (cmbEstadiasFecha != null) cmbEstadiasFecha.setValue("Todas las fechas");
        if (cmbEstadiasEstado != null) cmbEstadiasEstado.setValue("Todos los estados");
    }
    private void actualizarConsumos() {
        if (tablaConsumos == null || tablaConsumos.getItems().isEmpty()) return;
        var consumos=tablaConsumos.getItems(); java.math.BigDecimal total=consumos.stream().map(ConsumoCRM::importe).filter(java.util.Objects::nonNull).reduce(java.math.BigDecimal.ZERO,java.math.BigDecimal::add); double promedio=total.doubleValue()/consumos.size();
        String categoria=consumos.stream().collect(java.util.stream.Collectors.groupingBy(ConsumoCRM::categoria,java.util.stream.Collectors.counting())).entrySet().stream().max(java.util.Map.Entry.comparingByValue()).map(java.util.Map.Entry::getKey).orElse("Sin categoría");
        if(lblConsumoTotal!=null)lblConsumoTotal.setText("S/ "+total); if(lblTicketPromedio!=null)lblTicketPromedio.setText(String.format("S/ %.2f",promedio)); if(lblConsumoEstancia!=null)lblConsumoEstancia.setText("S/ "+total); if(lblCategoriaFrecuente!=null)lblCategoriaFrecuente.setText(categoria); if(lblConsumoPeriodo!=null)lblConsumoPeriodo.setText("S/ "+total); if(lblResumenConsumoEstancia!=null)lblResumenConsumoEstancia.setText("S/ "+total); if(lblResumenTicket!=null)lblResumenTicket.setText(String.format("S/ %.2f",promedio));
    }
    private void actualizarInsights() {
        if (tablaEstancias == null || tablaEstancias.getItems().isEmpty()) return;
        var estancias=tablaEstancias.getItems(); var frecuencias=new java.util.HashMap<String,Integer>();
        for(var e:estancias)frecuencias.merge(e.habitacion(),1,Integer::sum);
        String favorita=frecuencias.entrySet().stream().max(java.util.Map.Entry.comparingByValue()).map(java.util.Map.Entry::getKey).orElse("No registrada");
        var ultima=estancias.stream().max(java.util.Comparator.comparing(EstadiaCRM::ingreso)).orElse(estancias.get(0)); double promedio=estancias.stream().mapToInt(EstadiaCRM::noches).average().orElse(0);
        if(lblHabitacionFavorita!=null)lblHabitacionFavorita.setText(favorita); if(lblUltimaEstadia!=null)lblUltimaEstadia.setText(ultima.ingreso()+" - "+ultima.salida()); if(lblPromedioNoches!=null)lblPromedioNoches.setText(String.format("%.1f noches por estadía",promedio));
        if(lblTotalReservas!=null)lblTotalReservas.setText(String.valueOf(estancias.size())); if(lblTotalNoches!=null)lblTotalNoches.setText(String.valueOf(estancias.stream().mapToInt(EstadiaCRM::noches).sum())); if(lblPromedioEstadias!=null)lblPromedioEstadias.setText(String.format("%.1f",promedio)); if(lblEstadiasCompletadas!=null){long completadas=estancias.stream().filter(e->"FINALIZADA".equalsIgnoreCase(e.estado())||"COMPLETADA".equalsIgnoreCase(e.estado())).count();lblEstadiasCompletadas.setText(estancias.isEmpty()?"0 %":String.format("%.0f %%",completadas*100.0/estancias.size()));}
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
    @FXML private void exportarConsumos() {
        if (tablaConsumos == null || tablaConsumos.getItems().isEmpty()) {
            Alertas.mostrarInfo("Exportar consumos", "No hay consumos para exportar.");
            return;
        }
        ChoiceDialog<String> dialogo = new ChoiceDialog<>("Excel (.xlsx)", "Excel (.xlsx)", "PDF (.pdf)");
        dialogo.setTitle("Exportar consumos");
        dialogo.setHeaderText("Selecciona el formato de exportación");
        dialogo.setContentText("Formato:");
        dialogo.showAndWait().ifPresent(formato -> {
            boolean pdf = formato.startsWith("PDF");
            String extension = pdf ? "pdf" : "xlsx";
            String descripcion = pdf ? "Documento PDF" : "Libro de Excel";
            ExportarArchivo.guardar(tablaConsumos.getScene().getWindow(),
                    "consumos_" + idHuesped + "_" + LocalDate.now(), extension, descripcion,
                    () -> pdf ? PdfTabla.generar(armarTablaConsumos()) : XlsxTabla.generar(armarTablaConsumos()));
        });
    }

    private TablaExportable armarTablaConsumos() {
        var filas = new java.util.ArrayList<java.util.List<String>>();
        java.math.BigDecimal total = java.math.BigDecimal.ZERO;
        for (ConsumoCRM consumo : tablaConsumos.getItems()) {
            java.math.BigDecimal importe = consumo.importe() == null ? java.math.BigDecimal.ZERO : consumo.importe();
            total = total.add(importe);
            filas.add(java.util.List.of(consumo.fecha().toString(), consumo.categoria(), consumo.concepto(),
                    "S/ " + importe.toPlainString(), consumo.estado()));
        }
        return new TablaExportable("Consumos y transacciones", "Consumos",
                java.util.List.of("Cliente: " + lblCliente.getText(), "Emitido: " + LocalDate.now()),
                java.util.List.of("Fecha", "Categoría", "Concepto", "Importe", "Estado"), filas,
                java.util.Set.of(3), new double[] {1.1, 1.5, 3.5, 1.3, 1.3},
                java.util.List.of(new String[] {"Total consumido", "S/ " + total.toPlainString()},
                        new String[] {"Registros", String.valueOf(filas.size())}));
    }
    @FXML private void nuevaReserva() { try { Navegacion.abrirVentana("/untrm/hotel_san_antonio/vista/Reserva/Nueva_reserva.fxml", "Nueva reserva"); } catch (Exception e) { lblError.setText(e.getMessage()); } }
    @FXML private void cerrar() { ((javafx.stage.Stage) lblCliente.getScene().getWindow()).close(); }
}
