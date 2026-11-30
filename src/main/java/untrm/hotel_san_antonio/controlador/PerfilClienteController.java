package untrm.hotel_san_antonio.controlador;

import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;
import javafx.scene.control.DatePicker;
import javafx.scene.layout.VBox;
import javafx.scene.control.TabPane;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.layout.GridPane;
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

public class PerfilClienteController {
    @FXML private VBox root;
    @FXML private TabPane tabsPerfil;
    @FXML private Label lblCliente, lblEstado, lblCanal, lblConsentimiento, lblPuntos, lblError;
    @FXML private Label lblNombre, lblDocumento, lblTelefono, lblEmail, lblEstadias, lblNoches, lblGasto, lblNivel, lblSegmento;
    @FXML private Label lblResumenNombre, lblResumenDocumento, lblResumenTelefono, lblResumenEmail, lblResumenEstadias, lblResumenNoches, lblResumenGasto, lblResumenPuntos, lblResumenNivel;
    @FXML private Label lblHabitacionFavorita, lblUltimaEstadia, lblPromedioNoches, lblTotalReservas, lblTotalNoches, lblPromedioEstadias, lblEstadiasCompletadas;
    @FXML private Label lblConsumoTotal, lblTicketPromedio, lblConsumoEstancia, lblCategoriaFrecuente, lblConsumoPeriodo, lblResumenConsumoEstancia, lblResumenTicket;
    @FXML private Label lblNivelFidelizacion, lblSaldoFidelizacion, lblMovimientosPuntos, lblBeneficiosUsados, lblSiguienteNivel, lblProgresoPuntos;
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
            lblPuntos.setText(String.valueOf(fidelizacion.saldo(idHuesped)));
            actualizarFidelizacion();
            cargarActividad();
            lblError.setText("");
        } catch (SQLException | RuntimeException e) { lblError.setText(e.getMessage()); }
    }
    private void actualizarFidelizacion() {
        try {
            var movimientos = fidelizacion.movimientos(idHuesped);
            int saldo = fidelizacion.saldo(idHuesped);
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
            int meta = siguiente == null ? Math.max(1, saldo) : siguiente.getPuntosMinimos();
            double progreso = siguiente == null ? 1d : Math.max(0d, Math.min(1d, saldo / (double) meta));
            if (barraProgresoFidelizacion != null) barraProgresoFidelizacion.setProgress(progreso);
            if (lblSiguienteNivel != null) lblSiguienteNivel.setText(siguiente == null ? "Nivel máximo" : siguiente.getNombre());
            if (lblProgresoPuntos != null) lblProgresoPuntos.setText(String.format("%,d de %,d puntos", saldo, meta));
        } catch(SQLException|RuntimeException e){ if(lblError!=null)lblError.setText(e.getMessage()); }
    }

    @FXML private void actualizar() { cargar(); }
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
