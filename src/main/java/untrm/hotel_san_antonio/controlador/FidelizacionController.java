package untrm.hotel_san_antonio.controlador;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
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
    private final FidelizacionService servicio = new FidelizacionService();
    private final BeneficioService beneficios = new BeneficioService();

    @FXML public void initialize() { configurar(); cargar(); }
    private void configurar() {
        col(tablaReglas, "Regla", ReglaFidelizacion::getNombre, 180);
        col(tablaReglas, "Puntos por importe", r -> String.valueOf(r.getImportePorPunto()), 120);
        col(tablaReglas, "Estado", ReglaFidelizacion::getEstado, 110);
        col(tablaBeneficios, "Beneficio", Beneficio::getNombre, 220);
        col(tablaBeneficios, "Tipo", Beneficio::getTipoBeneficio, 120);
        col(tablaBeneficios, "Puntos", b -> String.valueOf(b.getPuntosRequeridos()), 100);
    }
    private <T,V> void col(TableView<T> tabla, String titulo, java.util.function.Function<T,V> valor, double ancho) {
        TableColumn<T,String> c = new TableColumn<>(titulo); c.setPrefWidth(ancho);
        c.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(String.valueOf(valor.apply(d.getValue()))));
        tabla.getColumns().add(c);
    }
    private void cargar() {
        try { var niveles = servicio.niveles(); construirTarjetas(niveles); tablaReglas.setItems(FXCollections.observableArrayList(servicio.reglas())); tablaBeneficios.setItems(FXCollections.observableArrayList(beneficios.disponibles())); int[] m=servicio.estadisticas(); lblMiembros.setText(String.valueOf(m[0])); lblPuntos.setText(String.valueOf(m[1])); lblAsignados.setText(String.valueOf(m[2])); lblUtilizados.setText(String.valueOf(m[3])); lblEstado.setText("Configuración cargada"); }
        catch (Exception e) { lblEstado.setText(e.getMessage()); }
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
}
