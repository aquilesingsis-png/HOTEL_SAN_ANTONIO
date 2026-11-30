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
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.HBox;
import untrm.hotel_san_antonio.modelo.NivelFidelizacion;
import untrm.hotel_san_antonio.modelo.ReglaFidelizacion;
import untrm.hotel_san_antonio.modelo.Beneficio;
import untrm.hotel_san_antonio.modelo.servicio.FidelizacionService;
import untrm.hotel_san_antonio.modelo.servicio.BeneficioService;

public class FidelizacionController {
    @FXML private TableView<NivelFidelizacion> tablaNiveles;
    @FXML private TableView<ReglaFidelizacion> tablaReglas;
    @FXML private FlowPane tarjetasNiveles;
    @FXML private Label lblEstado;
    @FXML private Label lblMiembros, lblPuntos, lblAsignados, lblUtilizados;
    @FXML private TableView<Beneficio> tablaBeneficios;
    @FXML private ListView<Beneficio> listaBeneficios;
    @FXML private TextField txtBuscarBeneficio;
    @FXML private ComboBox<String> cmbNivelBeneficio, cmbEstadoBeneficio;
    @FXML private Label lblCantidadBeneficios, lblDetalleNombre, lblDetalleDescripcion, lblDetalleNivel, lblDetallePuntos, lblDetalleVigencia, lblDetalleEstado;
    @FXML private BarChart<String, Number> graficoResumen;
    @FXML private Label lblTasaCanje;
    private final FidelizacionService servicio = new FidelizacionService();
    private final BeneficioService beneficios = new BeneficioService();
    private java.util.List<Beneficio> beneficiosCargados = java.util.List.of();

    @FXML public void initialize() { configurar(); cargar(); }
    private void configurar() {
        col(tablaReglas, "Regla", ReglaFidelizacion::getNombre, 180);
        col(tablaReglas, "Puntos por importe", r -> String.valueOf(r.getImportePorPunto()), 120);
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
    }
    private <T,V> void col(TableView<T> tabla, String titulo, java.util.function.Function<T,V> valor, double ancho) {
        TableColumn<T,String> c = new TableColumn<>(titulo); c.setPrefWidth(ancho);
        c.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(String.valueOf(valor.apply(d.getValue()))));
        tabla.getColumns().add(c);
    }
    private void cargar() {
        try { var niveles = servicio.niveles(); construirTarjetas(niveles); tablaReglas.setItems(FXCollections.observableArrayList(servicio.reglas())); beneficiosCargados = beneficios.disponibles(); if (listaBeneficios != null) filtrarBeneficios(); int[] m=servicio.estadisticas(); lblMiembros.setText(String.valueOf(m[0])); lblPuntos.setText(String.valueOf(m[1])); lblAsignados.setText(String.valueOf(m[2])); lblUtilizados.setText(String.valueOf(m[3])); cargarGrafico(m); lblEstado.setText("Configuración cargada"); }
        catch (Exception e) { lblEstado.setText(e.getMessage()); }
    }
    private void filtrarBeneficios() {
        if (listaBeneficios == null) return;
        String texto = txtBuscarBeneficio == null ? "" : txtBuscarBeneficio.getText().trim().toLowerCase();
        String nivel = cmbNivelBeneficio == null || cmbNivelBeneficio.getValue() == null ? "Todos" : cmbNivelBeneficio.getValue();
        String estado = cmbEstadoBeneficio == null || cmbEstadoBeneficio.getValue() == null ? "Todos" : cmbEstadoBeneficio.getValue();
        var filtrados = beneficiosCargados.stream().filter(b -> texto.isBlank() || (b.getNombre() + " " + b.getDescripcion()).toLowerCase().contains(texto)).filter(b -> "Todos".equals(nivel) || (b.getTipoBeneficio() != null && b.getTipoBeneficio().toLowerCase().contains(nivel.toLowerCase()))).filter(b -> "Todos".equals(estado) || (b.getEstado() != null && b.getEstado().equalsIgnoreCase(estado))).toList();
        listaBeneficios.setItems(FXCollections.observableArrayList(filtrados));
        if (lblCantidadBeneficios != null) lblCantidadBeneficios.setText(filtrados.size() + " beneficios");
        if (!filtrados.isEmpty()) listaBeneficios.getSelectionModel().selectFirst(); else mostrarBeneficio(null);
    }
    private void mostrarBeneficio(Beneficio b) {
        if (lblDetalleNombre == null) return;
        lblDetalleNombre.setText(b == null ? "Seleccione un beneficio" : b.getNombre());
        lblDetalleDescripcion.setText(b == null ? "Seleccione una fila para ver su detalle." : String.valueOf(b.getDescripcion()));
        lblDetalleNivel.setText(b == null ? "—" : (b.getTipoBeneficio() == null ? "Todos los niveles" : b.getTipoBeneficio()));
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
