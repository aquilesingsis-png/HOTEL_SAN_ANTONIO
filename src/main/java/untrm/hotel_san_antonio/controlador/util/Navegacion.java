package untrm.hotel_san_antonio.controlador.util;

import untrm.hotel_san_antonio.modelo.seguridad.Permisos;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;
import javafx.fxml.FXMLLoader;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Utilidad central de navegacion: cambiar la pantalla principal, o abrir
 * una ventana modal (para los formularios/dialogos tipo "Cuenta de
 * Habitacion" o el carrito de la tiendita).
 */
public class Navegacion {

    private static final String EN_CONSTRUCCION = "/untrm/hotel_san_antonio/vista/principal/en_construccion.fxml";
    private static Stage stagePrincipal;
    private static javafx.scene.layout.Pane centro;
    private static final Set<Stage> ventanasAbiertas = new LinkedHashSet<>();

    public static void setStagePrincipal(Stage stage) {
        stagePrincipal = stage;
        stage.setOnCloseRequest(evento -> {
            cerrarVentanasSecundarias();
            Platform.exit();
        });
    }

    /** Registra ventanas hijas para que nunca queden abiertas al cerrar la principal. */
    private static void registrarVentana(Stage ventana) {
        ventanasAbiertas.add(ventana);
        ventana.setOnHidden(evento -> ventanasAbiertas.remove(ventana));
    }

    /** Cierra una copia estable porque algunas ventanas se eliminan del registro al ocultarse. */
    private static void cerrarVentanasSecundarias() {
        for (Stage ventana : new ArrayList<>(ventanasAbiertas)) {
            if (ventana != stagePrincipal && ventana.isShowing()) {
                ventana.close();
            }
        }
        ventanasAbiertas.clear();
    }

    /**
     * Reemplaza el contenido de la ventana principal (ej: Login -> Dashboard).
     * Si ya existe una Scene, solo se cambia la raiz (no se crea una Scene
     * nueva) para que el tamaño/posicion que el usuario le dio a la ventana
     * NO se resetee cada vez que navega — asi la app se adapta a cualquier
     * resolucion de escritorio sin "saltar" de tamaño entre pantallas.
     */
    public static void irA(String rutaFxml) throws IOException {
        Permisos.requerirRuta(rutaFxml);
        Parent raiz = FXMLLoader.load(Navegacion.class.getResource(rutaFxml));
        if (stagePrincipal.getScene() == null) {
            Scene nueva = new Scene(raiz);
            aplicarCss(nueva);
            stagePrincipal.setScene(nueva);
        } else {
            stagePrincipal.getScene().setRoot(raiz);
        }
    }

    /**
     * Cambia solo el contenido del marco principal (menu lateral y encabezado se quedan).
     * Si falta el FXML se muestra la pantalla "en construcción".
     */
    public static void mostrar(String rutaFxml) throws IOException {
        Permisos.requerirRuta(rutaFxml);
        java.net.URL url = existe(rutaFxml) ? Navegacion.class.getResource(rutaFxml)
                : Navegacion.class.getResource(EN_CONSTRUCCION);
        FXMLLoader cargador = new FXMLLoader(url);
        Parent vista = cargador.load();
        centro.getChildren().setAll(vista);
    }

    /** true si el archivo FXML existe en los recursos (los modulos pendientes todavia no lo tienen). */
    public static boolean existe(String rutaFxml) {
        return Navegacion.class.getResource(rutaFxml) != null;
    }

    /** El marco principal registra aqui el panel donde se muestran las pantallas. */
    public static void setContenedorCentro(javafx.scene.layout.Pane contenedor) {
        centro = contenedor;
    }

    /**
     * Abre una ventana modal y le entrega su controlador a "configurador" para pasarle
     * datos (por ejemplo, la habitacion clicada). La ventana toma un tamaño proporcional
     * a la ventana principal, asi se adapta a cualquier resolucion de escritorio.
     */
    public static <T> void abrirModal(String rutaFxml, String titulo, java.util.function.Consumer<T> configurador)
            throws IOException {
        Permisos.requerirRuta(rutaFxml);
        FXMLLoader loader = new FXMLLoader(Navegacion.class.getResource(rutaFxml));
        Parent raiz = loader.load();
        if (configurador != null) {
            configurador.accept(loader.<T>getController());
        }

        double ancho = Math.max(900, stagePrincipal.getWidth() * 0.72);
        double alto = Math.max(640, stagePrincipal.getHeight() * 0.88);

        Stage modal = new Stage();
        modal.setTitle(titulo);
        modal.initModality(Modality.APPLICATION_MODAL);
        modal.initOwner(stagePrincipal);
        modal.setMinWidth(860);
        modal.setMinHeight(600);
        Scene escena = new Scene(raiz, ancho, alto);
        aplicarCss(escena);
        modal.setScene(escena);
        registrarVentana(modal);
        modal.showAndWait();
    }

    /** Abre una ventana modal encima de la actual y espera a que se cierre. */
    public static void abrirModal(String rutaFxml, String titulo) throws IOException {
        Permisos.requerirRuta(rutaFxml);
        Parent raiz = FXMLLoader.load(Navegacion.class.getResource(rutaFxml));
        Stage modal = new Stage();
        modal.setTitle(titulo);
        modal.initModality(Modality.APPLICATION_MODAL);
        modal.initOwner(stagePrincipal);
        Scene escena = new Scene(raiz);
        aplicarCss(escena);
        modal.setScene(escena);
        registrarVentana(modal);
        modal.showAndWait();
    }

    /** Abre una ventana independiente sin bloquear la ventana principal. */
    public static void abrirVentana(String rutaFxml, String titulo) throws IOException {
        Permisos.requerirRuta(rutaFxml);
        Parent raiz = FXMLLoader.load(Navegacion.class.getResource(rutaFxml));
        Stage ventana = new Stage();
        ventana.setTitle(titulo);
        ventana.setResizable(true);
        boolean formularioHuesped = rutaFxml.endsWith("Nueva_reserva.fxml");
        boolean moduloHabitaciones = rutaFxml.endsWith("habitaciones.fxml");
        javafx.geometry.Rectangle2D pantalla = javafx.stage.Screen.getPrimary().getVisualBounds();
        boolean ventanaGrande = formularioHuesped || moduloHabitaciones;
        double anchoInicial = ventanaGrande ? pantalla.getWidth() * 0.88 : 1100;
        double altoInicial = ventanaGrande ? pantalla.getHeight() * 0.88 : 760;
        ventana.setMinWidth(ventanaGrande ? Math.min(760, anchoInicial) : 860);
        ventana.setMinHeight(ventanaGrande ? Math.min(520, altoInicial) : 600);
        Scene escena = new Scene(raiz, anchoInicial, altoInicial);
        aplicarCss(escena);
        ventana.setScene(escena);
        if (ventanaGrande) {
            ventana.setX(pantalla.getMinX() + (pantalla.getWidth() - anchoInicial) / 2);
            ventana.setY(pantalla.getMinY() + (pantalla.getHeight() - altoInicial) / 2);
        }
        registrarVentana(ventana);
        ventana.show();
        ventana.toFront();
    }

    /** Abre una ventana independiente y permite inicializar su controlador antes de mostrarla. */
    public static <T> void abrirVentana(String rutaFxml, String titulo, java.util.function.Consumer<T> configurador) throws IOException {
        Permisos.requerirRuta(rutaFxml);
        FXMLLoader loader = new FXMLLoader(Navegacion.class.getResource(rutaFxml));
        Parent raiz = loader.load();
        if (configurador != null) configurador.accept(loader.<T>getController());
        Stage ventana = new Stage();
        ventana.setTitle(titulo);
        ventana.setResizable(true);
        boolean perfilCliente = rutaFxml.endsWith("perfil_cliente.fxml");
        javafx.geometry.Rectangle2D pantalla = javafx.stage.Screen.getPrimary().getVisualBounds();
        double anchoInicial = perfilCliente ? pantalla.getWidth() * 0.90 : 1100;
        double altoInicial = perfilCliente ? pantalla.getHeight() * 0.90 : 760;
        ventana.setMinWidth(perfilCliente ? Math.min(760, anchoInicial) : 860);
        ventana.setMinHeight(perfilCliente ? Math.min(500, altoInicial) : 600);
        Scene escena = new Scene(raiz, anchoInicial, altoInicial);
        aplicarCss(escena);
        ventana.setScene(escena);
        if (perfilCliente) {
            ventana.setX(pantalla.getMinX() + (pantalla.getWidth() - anchoInicial) / 2);
            ventana.setY(pantalla.getMinY() + (pantalla.getHeight() - altoInicial) / 2);
        }
        registrarVentana(ventana);
        ventana.show();
        ventana.toFront();
    }

    private static void aplicarCss(Scene escena) {
        EstiloGlobal.instalar(escena);
    }
}
