package untrm.hotel_san_antonio.controlador;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import javafx.concurrent.Task;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import untrm.hotel_san_antonio.modelo.configuracion.GestorConfiguracion;

/** Asistente de primera configuración; no cambia el diseño del login original. */
public final class ConfiguracionConexionDialog {
    private static final ButtonType PROBAR = new ButtonType("Probar conexión", ButtonBar.ButtonData.OTHER);
    private static final ButtonType GUARDAR = new ButtonType("Guardar y continuar", ButtonBar.ButtonData.OK_DONE);
    private static final ButtonType CANCELAR = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);

    private ConfiguracionConexionDialog() { }

    public static boolean mostrar(Stage owner) {
        Dialog<ButtonType> dialog = new Dialog<>();
        if (owner != null && owner.getScene() != null) {
            dialog.initOwner(owner);
            dialog.initModality(Modality.WINDOW_MODAL);
        } else {
            dialog.initModality(Modality.APPLICATION_MODAL);
        }
        dialog.setTitle("Configuración de MariaDB");
        dialog.setHeaderText("Configura la conexión de la base de datos");
        dialog.getDialogPane().getButtonTypes().addAll(PROBAR, GUARDAR, CANCELAR);

        TextField servidor = new TextField("127.0.0.1");
        TextField puerto = new TextField("15327");
        TextField base = new TextField("hotel_san_antonio");
        TextField usuario = new TextField("Rolando");
        PasswordField password = new PasswordField();
        GridPane campos = new GridPane();
        campos.setHgap(12);
        campos.setVgap(10);
        agregar(campos, 0, "Servidor", servidor);
        agregar(campos, 1, "Puerto", puerto);
        agregar(campos, 2, "Nombre de base de datos", base);
        agregar(campos, 3, "Usuario JDBC", usuario);
        agregar(campos, 4, "Contraseña JDBC", password);
        dialog.getDialogPane().setContent(campos);
        dialog.getDialogPane().setMinWidth(480);

        Node botonGuardar = dialog.getDialogPane().lookupButton(GUARDAR);
        botonGuardar.setDisable(true);
        final boolean[] conexionProbada = {false};
        final String[] ultimaClave = {""};
        final boolean[] guardado = {false};
        Runnable invalidar = () -> { conexionProbada[0] = false; botonGuardar.setDisable(true); };
        servidor.textProperty().addListener((o, a, b) -> invalidar.run());
        puerto.textProperty().addListener((o, a, b) -> invalidar.run());
        base.textProperty().addListener((o, a, b) -> invalidar.run());
        usuario.textProperty().addListener((o, a, b) -> invalidar.run());
        password.textProperty().addListener((o, a, b) -> invalidar.run());

        Button botonProbar = (Button) dialog.getDialogPane().lookupButton(PROBAR);
        botonProbar.addEventFilter(javafx.event.ActionEvent.ACTION, e -> {
            e.consume();
            String host = servidor.getText().trim();
            String user = usuario.getText().trim();
            String db = base.getText().trim();
            String passwordValue = password.getText();
            String clave = host + "|" + puerto.getText().trim() + "|" + db + "|" + user + "|" + password.getText();
            int port;
            try {
                port = Integer.parseInt(puerto.getText().trim());
                if (port < 1 || port > 65535 || host.isBlank() || db.isBlank() || user.isBlank()) throw new IllegalArgumentException();
            } catch (IllegalArgumentException ex) {
                alerta(dialog, Alert.AlertType.WARNING, "Datos inválidos", "Revisa servidor, puerto, base de datos y usuario.");
                return;
            }
            botonProbar.setDisable(true);
            Task<Boolean> tarea = new Task<>() {
                @Override protected Boolean call() throws Exception {
                    String url = GestorConfiguracion.construirUrl(host, port, db);
                    try (Connection con = DriverManager.getConnection(url, user, passwordValue);
                         PreparedStatement ps = con.prepareStatement("SELECT 1")) {
                        ps.executeQuery();
                        return true;
                    }
                }
            };
            tarea.setOnSucceeded(x -> {
                botonProbar.setDisable(false);
                conexionProbada[0] = true;
                ultimaClave[0] = clave;
                botonGuardar.setDisable(false);
                alerta(dialog, Alert.AlertType.INFORMATION, "Conexión correcta", "La conexión a MariaDB fue validada.");
            });
            tarea.setOnFailed(x -> {
                botonProbar.setDisable(false);
                conexionProbada[0] = false;
                botonGuardar.setDisable(true);
                alerta(dialog, Alert.AlertType.ERROR, "No se pudo conectar", "Comprueba que MariaDB esté activo y que los datos sean correctos.");
            });
            Thread hilo = new Thread(tarea, "probar-conexion-mariadb");
            hilo.setDaemon(true);
            hilo.start();
        });

        botonGuardar.addEventFilter(javafx.event.ActionEvent.ACTION, evento -> {
            String clave = servidor.getText().trim() + "|" + puerto.getText().trim() + "|" + base.getText().trim()
                    + "|" + usuario.getText().trim() + "|" + password.getText();
            if (!conexionProbada[0] || !clave.equals(ultimaClave[0])) {
                evento.consume();
                alerta(dialog, Alert.AlertType.WARNING, "Conexión pendiente", "Prueba la conexión con los datos actuales antes de guardar.");
                return;
            }
            try {
                GestorConfiguracion.guardar(servidor.getText().trim(), Integer.parseInt(puerto.getText().trim()),
                        base.getText().trim(), usuario.getText().trim(), password.getText().toCharArray());
            } catch (Exception ex) {
                evento.consume();
                alerta(dialog, Alert.AlertType.ERROR, "No se pudo guardar", "No fue posible guardar la configuración externa.");
                return;
            }
            guardado[0] = true;
        });
        dialog.setResultConverter(boton -> boton);
        return dialog.showAndWait().filter(boton -> boton == GUARDAR && guardado[0]).isPresent();
    }

    private static void agregar(GridPane grid, int fila, String etiqueta, Node campo) {
        grid.add(new Label(etiqueta + ":"), 0, fila);
        grid.add(campo, 1, fila);
        GridPane.setHgrow(campo, javafx.scene.layout.Priority.ALWAYS);
    }

    private static void alerta(Dialog<?> dialog, Alert.AlertType tipo, String titulo, String texto) {
        Alert alerta = new Alert(tipo);
        alerta.initOwner(dialog.getDialogPane().getScene().getWindow());
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(texto);
        alerta.showAndWait();
    }
}
