package untrm.hotel_san_antonio.controlador;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.ColorPicker;
import javafx.scene.paint.Color;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Alert;
import javafx.scene.control.DialogPane;
import javafx.scene.control.TableCell;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.HBox;
import untrm.hotel_san_antonio.modelo.NivelFidelizacion;
import untrm.hotel_san_antonio.modelo.ReglaFidelizacion;
import untrm.hotel_san_antonio.modelo.Beneficio;
import untrm.hotel_san_antonio.modelo.servicio.FidelizacionService;
import untrm.hotel_san_antonio.modelo.servicio.BeneficioService;

public class FidelizacionController {
    @FXML private VBox root;
    @FXML private TableView<NivelFidelizacion> tablaNiveles;
    @FXML private TableView<ReglaFidelizacion> tablaReglas;
    @FXML private FlowPane tarjetasNiveles;
    @FXML private Label lblEstado;
    @FXML private Label lblMiembros, lblPuntos, lblAsignados, lblUtilizados;
    @FXML private Label lblDistribucionTotal, lblDistribucionBronce, lblDistribucionPlata, lblDistribucionOro, lblDistribucionPlatino;
    @FXML private TableView<Beneficio> tablaBeneficios;
    @FXML private ListView<Beneficio> listaBeneficios;
    @FXML private TextField txtBuscarBeneficio;
    @FXML private ComboBox<String> cmbNivelBeneficio, cmbEstadoBeneficio;
    @FXML private Label lblCantidadBeneficios, lblDetalleNombre, lblDetalleDescripcion, lblDetalleNivel, lblDetallePuntos, lblDetalleVigencia, lblDetalleEstado;
    @FXML private BarChart<String, Number> graficoResumen;
    @FXML private PieChart graficoDistribucion;
    @FXML private VBox contenedorBeneficiosUsados;
    @FXML private Label lblTasaCanje;
    @FXML private Label lblStatsMiembros, lblStatsPuntos;
    @FXML private ComboBox<String> cmbPeriodoEstadisticas;
    @FXML private DatePicker fechaExactaEstadisticas;
    @FXML private Label lblReglaImporte, lblReglaActiva, lblReglaEstado, lblReglaTotal;
    private final FidelizacionService servicio = new FidelizacionService();
    private final BeneficioService beneficios = new BeneficioService();
    private java.util.List<Beneficio> beneficiosCargados = java.util.List.of();
    private final java.util.Map<Integer, String> nombresNivel = new java.util.HashMap<>();

    @FXML public void initialize() { configurar(); configurarResponsive(); cargar(); }
    private void configurarResponsive() {
        if (root == null) return;
        Runnable actualizar = () -> {
            boolean compacto = root.getWidth() > 0 && root.getWidth() < 1150;
            root.getStyleClass().removeAll("crm-compact", "crm-wide");
            root.getStyleClass().add(compacto ? "crm-compact" : "crm-wide");
            if (tablaNiveles != null) tablaNiveles.setFixedCellSize(compacto ? 36 : 42);
        };
        root.widthProperty().addListener((obs, anterior, actual) -> actualizar.run());
        actualizar.run();
    }
    private void configurar() {
        if (tablaNiveles != null) {
            tablaNiveles.setFixedCellSize(42);
            tablaNiveles.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        }
        columnaNivel();
        col(tablaNiveles, "▣  Estadías\nmínimas", n -> String.valueOf(n.getEstadiasMinimas()), 120);
        col(tablaNiveles, "◎  Puntos\nmínimos", n -> String.format("%,d", n.getPuntosMinimos()), 120);
        columnaBeneficioNivel();
        columnaEstadoNivel();
        columnaAccionesNiveles();
        col(tablaReglas, "Regla", ReglaFidelizacion::getNombre, 180);
        col(tablaReglas, "Puntos por importe", r -> String.valueOf(r.getImportePorPunto()), 120);
        col(tablaReglas, "Fecha inicio", r -> String.valueOf(r.getFechaInicio()), 110);
        col(tablaReglas, "Fecha fin", r -> r.getFechaFin() == null ? "Vigente" : String.valueOf(r.getFechaFin()), 110);
        col(tablaReglas, "Estado", ReglaFidelizacion::getEstado, 110);
        if (tablaBeneficios != null) {
            col(tablaBeneficios, "Beneficio", Beneficio::getNombre, 220);
            col(tablaBeneficios, "Tipo", Beneficio::getTipoBeneficio, 120);
            col(tablaBeneficios, "Puntos", b -> String.valueOf(b.getPuntosRequeridos()), 100);
        }
        if (listaBeneficios != null) {
            listaBeneficios.setCellFactory(v -> new ListCell<>() {
                @Override protected void updateItem(Beneficio b, boolean empty) {
                    super.updateItem(b, empty);
                    if (empty || b == null) { setText(null); setGraphic(null); }
                    else {
                        Label nombre = new Label(b.getNombre()); nombre.setStyle("-fx-font-weight:bold;-fx-text-fill:#3B210F;");
                        Label descripcion = new Label(b.getDescripcion() == null ? "" : b.getDescripcion()); descripcion.setWrapText(true);
                        Label meta = new Label((b.getPuntosRequeridos() == 0 ? "Sin puntos" : b.getPuntosRequeridos() + " puntos") + "   ·   " + (b.getEstado() == null ? "" : b.getEstado())); meta.setStyle("-fx-text-fill:#6D6258;");
                        VBox texto = new VBox(3, nombre, descripcion, meta); texto.setMaxWidth(Double.MAX_VALUE);
                        Label icono = new Label("🎁"); icono.getStyleClass().add("crm-icon");
                        HBox fila = new HBox(12, icono, texto); fila.setStyle("-fx-padding:12;-fx-background-color:#FFFDF9;-fx-border-color:#E8D6B8;-fx-border-radius:10;-fx-background-radius:10;");
                        setGraphic(fila);
                    }
                }
            });
            listaBeneficios.getSelectionModel().selectedItemProperty().addListener((o, anterior, actual) -> mostrarBeneficio(actual));
        }
        if (cmbNivelBeneficio != null) cmbNivelBeneficio.getItems().setAll("Todos", "Bronce", "Plata", "Oro", "Platino");
        if (cmbEstadoBeneficio != null) cmbEstadoBeneficio.getItems().setAll("Todos", "Activo", "Inactivo");
        if (cmbNivelBeneficio != null) cmbNivelBeneficio.setValue("Todos");
        if (cmbEstadoBeneficio != null) cmbEstadoBeneficio.setValue("Todos");
        if (txtBuscarBeneficio != null) txtBuscarBeneficio.textProperty().addListener((o, a, b) -> filtrarBeneficios());
        if (cmbNivelBeneficio != null) cmbNivelBeneficio.valueProperty().addListener((o, a, b) -> filtrarBeneficios());
        if (cmbEstadoBeneficio != null) cmbEstadoBeneficio.valueProperty().addListener((o, a, b) -> filtrarBeneficios());
        if (cmbPeriodoEstadisticas != null) {
            cmbPeriodoEstadisticas.getItems().setAll("Hoy", "Semanal", "Mensual", "Quincenal", "Trimestral", "Semestral", "Anual", "Fecha exacta");
            cmbPeriodoEstadisticas.setValue("Mensual");
            cmbPeriodoEstadisticas.valueProperty().addListener((o, anterior, actual) -> {
                if (fechaExactaEstadisticas == null) return;
                if ("Hoy".equals(actual)) fechaExactaEstadisticas.setValue(java.time.LocalDate.now());
                else if (!"Fecha exacta".equals(actual)) fechaExactaEstadisticas.setValue(null);
            });
        }
        if (fechaExactaEstadisticas != null) {
            fechaExactaEstadisticas.valueProperty().addListener((o, anterior, actual) -> {
                if (actual != null && cmbPeriodoEstadisticas != null) cmbPeriodoEstadisticas.setValue("Fecha exacta");
            });
        }
        if (tablaReglas != null) tablaReglas.getSelectionModel().selectedItemProperty().addListener((o, anterior, actual) -> {
            if (actual != null && lblEstado != null) lblEstado.setText("Regla seleccionada: " + actual.getNombre());
        });
    }
    private <T,V> void col(TableView<T> tabla, String titulo, java.util.function.Function<T,V> valor, double ancho) {
        TableColumn<T,String> c = new TableColumn<>(titulo); c.setPrefWidth(ancho);
        c.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(String.valueOf(valor.apply(d.getValue()))));
        tabla.getColumns().add(c);
    }
    private String iconoNivel(NivelFidelizacion n) {
        if (n == null || n.getNombre() == null) return "★";
        return switch (n.getNombre().toLowerCase()) { case "bronce" -> "♛"; case "plata" -> "♢"; case "oro" -> "♕"; case "platino" -> "✦"; default -> "★"; };
    }
    private void columnaNivel() {
        TableColumn<NivelFidelizacion, Void> columna = new TableColumn<>("Nivel"); columna.setPrefWidth(155);
        columna.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Void item, boolean empty) { super.updateItem(item, empty); if (empty) setGraphic(null); else { NivelFidelizacion n=getTableView().getItems().get(getIndex()); Label texto=new Label(iconoNivel(n)+"  "+n.getNombre()); texto.setStyle("-fx-font-weight:bold;-fx-font-size:12px;-fx-text-fill:#3b210f;"); HBox chip=new HBox(texto); chip.setAlignment(javafx.geometry.Pos.CENTER_LEFT); chip.setMaxHeight(27); chip.setStyle("-fx-background-color:"+colorNivel(n)+";-fx-background-radius:10;-fx-padding:4px 8px;"); setGraphic(chip); } }
        }); tablaNiveles.getColumns().add(columna);
    }
    private String colorNivel(NivelFidelizacion n) { String nombre=n.getNombre()==null?"":n.getNombre().toLowerCase(); return switch(nombre) { case "bronce" -> "#efd0a6"; case "plata" -> "#dedede"; case "oro" -> "#ffe6a2"; case "platino" -> "#e1dbe6"; default -> "#f5e6c8"; }; }
    private void columnaBeneficioNivel() {
        TableColumn<NivelFidelizacion, Void> columna = new TableColumn<>("🎁  Beneficio principal"); columna.setPrefWidth(300);
        columna.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Void item, boolean empty) { super.updateItem(item, empty); if (empty) setGraphic(null); else { NivelFidelizacion n=getTableView().getItems().get(getIndex()); Label icono=new Label("🎁"); Label texto=new Label(n.getDescripcion()==null?"Según configuración":n.getDescripcion()); texto.setWrapText(true); HBox fila=new HBox(10,icono,texto); fila.setAlignment(javafx.geometry.Pos.CENTER_LEFT); setGraphic(fila); } }
        }); tablaNiveles.getColumns().add(columna);
    }
    private void columnaEstadoNivel() {
        TableColumn<NivelFidelizacion, Void> columna = new TableColumn<>("Estado"); columna.setPrefWidth(105);
        columna.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Void item, boolean empty) { super.updateItem(item, empty); if (empty) setGraphic(null); else { NivelFidelizacion n=getTableView().getItems().get(getIndex()); Label estado=new Label("●  "+(n.getEstado()==null?"ACTIVO":n.getEstado())); estado.setStyle("-fx-background-color:#d9f3d0;-fx-background-radius:12;-fx-padding:5px 9px;-fx-text-fill:#28752b;-fx-font-weight:bold;"); setGraphic(estado); } }
        }); tablaNiveles.getColumns().add(columna);
    }
    private void columnaAccionesNiveles() {
        TableColumn<NivelFidelizacion, Void> acciones = new TableColumn<>("Acciones"); acciones.setPrefWidth(120);
        acciones.setCellFactory(columna -> new TableCell<>() {
            private final Button editar = new Button("✎"); private final Button eliminar = new Button("🗑"); private final HBox botones = new HBox(6, editar, eliminar);
            { editar.getStyleClass().add("crm-table-action"); eliminar.getStyleClass().add("crm-table-action"); editar.setTooltip(new javafx.scene.control.Tooltip("Editar nivel")); eliminar.setTooltip(new javafx.scene.control.Tooltip("Eliminar nivel")); }
            @Override protected void updateItem(Void item, boolean empty) { super.updateItem(item, empty); if (empty) { setGraphic(null); editar.setOnAction(null); eliminar.setOnAction(null); } else { NivelFidelizacion nivel = getTableView().getItems().get(getIndex()); editar.setOnAction(e -> editarNivel(nivel)); eliminar.setOnAction(e -> eliminarNivel(nivel)); setGraphic(botones); } }
        }); tablaNiveles.getColumns().add(acciones);
    }
    private void cargar() {
        try { var niveles = servicio.niveles(); nombresNivel.clear(); niveles.forEach(n -> nombresNivel.put(n.getIdNivel(), n.getNombre())); if (tablaNiveles != null) tablaNiveles.setItems(FXCollections.observableArrayList(niveles)); actualizarDistribucion(); cargarDistribucionGrafica(); cargarBeneficiosUsados(); var reglas=servicio.reglas(); tablaReglas.setItems(FXCollections.observableArrayList(reglas)); if(!reglas.isEmpty()) { var activa=reglas.get(0); if(lblReglaImporte!=null) lblReglaImporte.setText("S/ " + activa.getImportePorPunto()); if(lblReglaActiva!=null) lblReglaActiva.setText(activa.getNombre()); if(lblReglaEstado!=null) lblReglaEstado.setText(activa.getEstado()); } if(lblReglaTotal!=null) lblReglaTotal.setText(String.valueOf(reglas.size())); beneficiosCargados = beneficios.disponibles(); if (listaBeneficios != null) filtrarBeneficios(); int[] m=servicio.estadisticas(); lblMiembros.setText(String.valueOf(m[0])); lblPuntos.setText(String.valueOf(m[1])); lblAsignados.setText(String.valueOf(m[2])); lblUtilizados.setText(String.valueOf(m[3])); if(lblStatsMiembros!=null) lblStatsMiembros.setText(String.format("%,d",m[0])); if(lblStatsPuntos!=null) lblStatsPuntos.setText(String.format("%,d",m[1])); cargarGrafico(m); lblEstado.setText("Configuración cargada"); }
        catch (Exception e) { lblEstado.setText(e.getMessage()); }
    }
    private void actualizarDistribucion() throws java.sql.SQLException {
        var datos = servicio.distribucionMiembros(); int total = datos.values().stream().mapToInt(Integer::intValue).sum();
        if (lblDistribucionTotal != null) lblDistribucionTotal.setText(String.format("%,d", total));
        actualizarDistribucion(lblDistribucionBronce, datos.getOrDefault("Bronce", 0), total);
        actualizarDistribucion(lblDistribucionPlata, datos.getOrDefault("Plata", 0), total);
        actualizarDistribucion(lblDistribucionOro, datos.getOrDefault("Oro", 0), total);
        actualizarDistribucion(lblDistribucionPlatino, datos.getOrDefault("Platino", 0), total);
    }
    private void actualizarDistribucion(Label etiqueta, int cantidad, int total) { if (etiqueta != null) etiqueta.setText(String.format("%.1f%%  (%,d)", total == 0 ? 0 : cantidad * 100.0 / total, cantidad)); }
    private void cargarDistribucionGrafica() throws java.sql.SQLException {
        if (graficoDistribucion == null) return;
        graficoDistribucion.getData().clear();
        for (var dato : servicio.distribucionMiembros().entrySet()) graficoDistribucion.getData().add(new PieChart.Data(dato.getKey(), dato.getValue()));
    }
    private void cargarBeneficiosUsados() throws java.sql.SQLException {
        if (contenedorBeneficiosUsados == null) return;
        contenedorBeneficiosUsados.getChildren().clear();
        for (String[] dato : servicio.beneficiosMasUsados()) {
            Label nombre = new Label(dato[0]); nombre.setMaxWidth(Double.MAX_VALUE); HBox.setHgrow(nombre, javafx.scene.layout.Priority.ALWAYS);
            Label canjes = new Label(dato[1]); Label valor = new Label("S/ " + dato[2]);
            HBox fila = new HBox(10, new Label("🎁"), nombre, canjes, valor); fila.getStyleClass().add("crm-stat-row"); contenedorBeneficiosUsados.getChildren().add(fila);
        }
        if (contenedorBeneficiosUsados.getChildren().isEmpty()) contenedorBeneficiosUsados.getChildren().add(new Label("No hay canjes registrados en la base de datos."));
    }
    private void filtrarBeneficios() {
        if (listaBeneficios == null) return;
        String texto = txtBuscarBeneficio == null ? "" : txtBuscarBeneficio.getText().trim().toLowerCase();
        String nivel = cmbNivelBeneficio == null || cmbNivelBeneficio.getValue() == null ? "Todos" : cmbNivelBeneficio.getValue();
        String estado = cmbEstadoBeneficio == null || cmbEstadoBeneficio.getValue() == null ? "Todos" : cmbEstadoBeneficio.getValue();
        var filtrados = beneficiosCargados.stream()
                .filter(b -> texto.isBlank() || ((b.getNombre() == null ? "" : b.getNombre()) + " " + (b.getDescripcion() == null ? "" : b.getDescripcion()) + " " + (b.getTipoBeneficio() == null ? "" : b.getTipoBeneficio())).toLowerCase().contains(texto))
                .filter(b -> "Todos".equals(nivel) || (b.getIdNivel() != null && nivel.equalsIgnoreCase(nombresNivel.getOrDefault(b.getIdNivel(), ""))))
                .filter(b -> "Todos".equals(estado) || (b.getEstado() != null && b.getEstado().equalsIgnoreCase(estado)))
                .toList();
        listaBeneficios.setItems(FXCollections.observableArrayList(filtrados));
        if (lblCantidadBeneficios != null) lblCantidadBeneficios.setText(filtrados.size() + " beneficios");
        if (!filtrados.isEmpty()) listaBeneficios.getSelectionModel().selectFirst(); else mostrarBeneficio(null);
    }
    private void mostrarBeneficio(Beneficio b) {
        if (lblDetalleNombre == null) return;
        lblDetalleNombre.setText(b == null ? "Seleccione un beneficio" : b.getNombre());
        lblDetalleDescripcion.setText(b == null ? "Seleccione una fila para ver su detalle." : String.valueOf(b.getDescripcion()));
        lblDetalleNivel.setText(b == null ? "—" : (b.getIdNivel() == null ? "Todos los niveles" : nombresNivel.getOrDefault(b.getIdNivel(), "Nivel configurado")));
        lblDetallePuntos.setText(b == null ? "—" : String.format("%,d puntos", b.getPuntosRequeridos()));
        lblDetalleVigencia.setText(b == null || b.getFechaVencimiento() == null ? "Sin fecha de vencimiento" : b.getFechaVencimiento().toString());
        lblDetalleEstado.setText(b == null ? "—" : String.valueOf(b.getEstado()));
    }
    private void cargarGrafico(int[] m) {
        graficoResumen.getData().clear(); XYChart.Series<String,Number> serie=new XYChart.Series<>();
        serie.setName("Datos actuales"); serie.getData().add(new XYChart.Data<>("Miembros",m[0])); serie.getData().add(new XYChart.Data<>("Puntos",m[1])); serie.getData().add(new XYChart.Data<>("Asignados",m[2])); serie.getData().add(new XYChart.Data<>("Utilizados",m[3])); graficoResumen.getData().add(serie);
        lblTasaCanje.setText(m[1] == 0 ? "0 %" : String.format("%.1f %%", (m[3] * 100.0) / m[1]));
    }
    private void construirTarjetas(java.util.List<NivelFidelizacion> niveles) {
        tarjetasNiveles.getChildren().clear();
        String[] iconos = {"♙", "♢", "♛", "✦"};
        for (int i=0; i<niveles.size(); i++) {
            NivelFidelizacion n=niveles.get(i); String color=n.getColorVisual()==null?"#A87425":n.getColorVisual();
            VBox tarjeta=new VBox(8); tarjeta.setPrefWidth(245); tarjeta.setPrefHeight(150);
            tarjeta.setStyle("-fx-background-color:"+color+"; -fx-background-radius:10; -fx-padding:18; -fx-effect:dropshadow(gaussian, rgba(0,0,0,0.22), 8, 0.2, 0, 2);");
            javafx.scene.control.Label icono=new javafx.scene.control.Label(i<iconos.length?iconos[i]:"★"); icono.setStyle("-fx-font-size:28px; -fx-text-fill:white;");
            javafx.scene.control.Label nombre=new javafx.scene.control.Label(n.getNombre()); nombre.setStyle("-fx-font-size:20px; -fx-font-weight:bold; -fx-text-fill:white;");
            javafx.scene.control.Label detalle=new javafx.scene.control.Label(n.getDescripcion()+"\nDesde "+n.getEstadiasMinimas()+" estadías"); detalle.setWrapText(true); detalle.setStyle("-fx-text-fill:white; -fx-font-size:12px;");
            tarjeta.getChildren().addAll(icono,nombre,detalle); tarjetasNiveles.getChildren().add(tarjeta);
        }
    }
    @FXML private void actualizar() { cargar(); }
    @FXML private void nuevoNivel() { mostrarFormularioNivel(null); }
    private void editarNivel(NivelFidelizacion nivel) { mostrarFormularioNivel(nivel); }
    private void mostrarFormularioNivel(NivelFidelizacion actual) {
        Dialog<ButtonType> d = new Dialog<>(); d.setTitle(actual == null ? "Nuevo nivel de fidelización" : "Editar nivel de fidelización");
        DialogPane p = d.getDialogPane(); VBox box = new VBox(9); box.setPrefWidth(420);
        TextField nombre = new TextField(actual == null ? "" : actual.getNombre()); nombre.setPromptText("Ej. Diamante");
        TextField descripcion = new TextField(actual == null ? "" : actual.getDescripcion()); descripcion.setPromptText("Beneficio principal del nivel");
        TextField orden = new TextField(actual == null ? "" : String.valueOf(actual.getOrdenNivel())); orden.setPromptText("Orden de clasificación");
        TextField estadias = new TextField(actual == null ? "0" : String.valueOf(actual.getEstadiasMinimas())); estadias.setPromptText("Estadías mínimas");
        TextField puntos = new TextField(actual == null ? "0" : String.valueOf(actual.getPuntosMinimos())); puntos.setPromptText("Puntos mínimos");
        Color colorInicial;
        try { colorInicial = Color.web(actual == null || actual.getColorVisual() == null || actual.getColorVisual().isBlank() ? "#A87425" : actual.getColorVisual()); }
        catch (IllegalArgumentException ex) { colorInicial = Color.web("#A87425"); }
        ColorPicker color = new ColorPicker(colorInicial);
        color.setPromptText("Seleccionar color");
        color.setTooltip(new javafx.scene.control.Tooltip("Selecciona el color visual del nivel"));
        color.setMaxWidth(Double.MAX_VALUE);
        box.getChildren().addAll(new Label("Nombre del nivel *"),nombre,new Label("Beneficio principal"),descripcion,new Label("Orden *"),orden,new Label("Estadías mínimas *"),estadias,new Label("Puntos mínimos *"),puntos,new Label("Color visual"),color);
        p.setContent(box); p.getButtonTypes().addAll(ButtonType.CANCEL,ButtonType.OK); d.setResultConverter(b -> b);
        d.showAndWait().ifPresent(b -> { if (b == ButtonType.OK) try { int ord=Integer.parseInt(orden.getText().trim()); int est=Integer.parseInt(estadias.getText().trim()); int pts=Integer.parseInt(puntos.getText().trim()); String colorHex = String.format("#%02X%02X%02X", Math.round((float) (color.getValue().getRed() * 255)), Math.round((float) (color.getValue().getGreen() * 255)), Math.round((float) (color.getValue().getBlue() * 255))); if(actual == null) servicio.crearNivel(nombre.getText(),descripcion.getText(),ord,est,pts,colorHex); else servicio.actualizarNivel(actual.getIdNivel(),nombre.getText(),descripcion.getText(),ord,est,pts,colorHex); cargar(); } catch (Exception e) { lblEstado.setText(e.getMessage()); } });
    }
    private void eliminarNivel(NivelFidelizacion nivel) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar el nivel «" + nivel.getNombre() + "»?", ButtonType.CANCEL, ButtonType.OK); confirmacion.setTitle("Eliminar nivel"); confirmacion.setHeaderText("Confirmar eliminación");
        confirmacion.showAndWait().filter(b -> b == ButtonType.OK).ifPresent(b -> { try { servicio.eliminarNivel(nivel.getIdNivel()); cargar(); } catch (Exception e) { lblEstado.setText("No se puede eliminar: " + e.getMessage()); } });
    }
    @FXML private void nuevoBeneficio() {
        Dialog<ButtonType> d = new Dialog<>(); d.setTitle("Nuevo beneficio");
        DialogPane p = d.getDialogPane(); VBox box = new VBox(10); box.setPrefWidth(430);
        TextField nombre = new TextField(); nombre.setPromptText("Nombre del beneficio");
        TextField descripcion = new TextField(); descripcion.setPromptText("Descripción");
        ComboBox<String> tipo = new ComboBox<>(FXCollections.observableArrayList("ALOJAMIENTO","DESCUENTO","CORTESIA","SERVICIO","ESTADIA")); tipo.getSelectionModel().selectFirst();
        ComboBox<String> nivel = new ComboBox<>(FXCollections.observableArrayList("Bronce","Plata","Oro","Platino")); nivel.getSelectionModel().selectFirst();
        TextField puntos = new TextField("0");
        box.getChildren().addAll(new Label("Nombre del beneficio"),nombre,new Label("Descripción"),descripcion,new Label("Tipo"),tipo,new Label("Nivel requerido"),nivel,new Label("Puntos requeridos"),puntos);
        p.setContent(box); p.getButtonTypes().addAll(ButtonType.CANCEL,ButtonType.OK); d.setResultConverter(b -> b);
        d.showAndWait().ifPresent(b -> { if (b == ButtonType.OK) try { servicio.crearBeneficio(nombre.getText(),descripcion.getText(),tipo.getValue(),nivel.getValue(),Integer.parseInt(puntos.getText().trim())); cargar(); } catch (Exception e) { lblEstado.setText(e.getMessage()); } });
    }
}
