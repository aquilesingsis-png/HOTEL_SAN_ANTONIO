package untrm.hotel_san_antonio.controlador.util;

import java.sql.SQLException;
import javafx.scene.control.Label;

/** Operaciones comunes al finalizar formularios modales. */
public final class FormularioUtil {

    private FormularioUtil() {
    }

    /** Ejecuta la actualización del formulario padre y después cierra la ventana actual. */
    public static void finalizarGuardado(Runnable alGuardar, Runnable cerrar) {
        if (alGuardar != null) {
            alGuardar.run();
        }
        cerrar.run();
    }

    /** Ejecuta una operación de formulario y centraliza sus errores sin ocultar la excepción. */
    public static void ejecutarGuardado(Operacion operacion, Label mensaje,
                                        Runnable alGuardar, Runnable cerrar, String descripcion) {
        try {
            operacion.ejecutar();
            finalizarGuardado(alGuardar, cerrar);
        } catch (RuntimeException error) {
            Alertas.mostrarErrorFormulario(mensaje, error);
        } catch (SQLException error) {
            Alertas.mostrarErrorBaseDatos(descripcion, error);
        }
    }

    @FunctionalInterface
    public interface Operacion {
        void ejecutar() throws SQLException;
    }
}
