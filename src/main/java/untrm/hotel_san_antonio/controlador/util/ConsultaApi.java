package untrm.hotel_san_antonio.controlador.util;

import java.util.function.Consumer;
import java.sql.SQLException;
import javafx.concurrent.Task;
import javafx.scene.Node;
import untrm.hotel_san_antonio.modelo.Empresa;
import untrm.hotel_san_antonio.modelo.Huesped;
import untrm.hotel_san_antonio.modelo.servicio.ReniecService;
import untrm.hotel_san_antonio.modelo.servicio.ReservaService;
import untrm.hotel_san_antonio.modelo.servicio.SunatRucService;
import untrm.hotel_san_antonio.modelo.servicio.EmpresaService;
import untrm.hotel_san_antonio.modelo.servicio.HuespedService;

/**
 * Consulta de DNI (RENIEC) y RUC (SUNAT) en segundo plano, igual para todas las pantallas:
 * bloquea el boton mientras espera y avisa si hubo datos, si no los hubo o si fallo la consulta.
 * Las tres respuestas se ejecutan en el hilo de la interfaz.
 */
public final class ConsultaApi {

    private ConsultaApi() {
    }

    /**
     * @param boton        boton de busqueda a deshabilitar mientras dura la consulta (puede ser null)
     * @param alEncontrar  recibe los datos de la persona
     * @param alNoEncontrar la API respondio, pero sin datos para ese DNI
     * @param alFallar     no se pudo consultar (sin Internet, token invalido...); recibe el motivo
     */
    public static void dni(String dni, Node boton, Consumer<Huesped> alEncontrar,
                           Runnable alNoEncontrar, Consumer<String> alFallar) {
        ejecutar(ReniecService.consultarDni(dni), boton, alEncontrar, alNoEncontrar, alFallar);
    }

    public static void ruc(String ruc, Node boton, Consumer<Empresa> alEncontrar,
                           Runnable alNoEncontrar, Consumer<String> alFallar) {
        ejecutar(SunatRucService.consultarRuc(ruc), boton, alEncontrar, alNoEncontrar, alFallar);
    }

    /** Busca primero en la base; devuelve false cuando debe continuar con la consulta externa. */
    public static boolean buscarDniLocal(HuespedService servicio, String dni,
                                         Consumer<Huesped> alEncontrar) throws SQLException {
        Huesped local = servicio.buscarPorDocumento("DNI", dni);
        if (local == null) {
            return false;
        }
        alEncontrar.accept(local);
        return true;
    }

    /** Busca una empresa localmente; devuelve false cuando debe continuar con SUNAT. */
    public static boolean buscarRucLocal(EmpresaService servicio, String ruc,
                                         Consumer<Empresa> alEncontrar) throws SQLException {
        Empresa local = servicio.buscarPorRuc(ruc);
        if (local == null) {
            return false;
        }
        alEncontrar.accept(local);
        return true;
    }

    /** Fallback de DNI con los avisos visuales comunes de las pantallas. */
    public static void dniConAvisos(String dni, Node boton, Consumer<Huesped> alEncontrar,
                                    String mensajeNoEncontrado) {
        dni(dni, boton, alEncontrar,
                () -> Alertas.mostrarInfo("Cliente no encontrado", mensajeNoEncontrado),
                motivo -> Alertas.mostrarInfo("RENIEC", "No se pudo consultar RENIEC (" + motivo + ")."));
    }

    /** Fallback de RUC con los avisos visuales comunes de las pantallas. */
    public static void rucConAvisos(String ruc, Node boton, Consumer<Empresa> alEncontrar,
                                    String mensajeNoEncontrado) {
        ruc(ruc, boton, alEncontrar,
                () -> Alertas.mostrarInfo("Empresa no encontrada", mensajeNoEncontrado),
                motivo -> Alertas.mostrarInfo("SUNAT", "No se pudo consultar la SUNAT (" + motivo + ")."));
    }

    private static <T> void ejecutar(Task<T> tarea, Node boton, Consumer<T> alEncontrar,
                                     Runnable alNoEncontrar, Consumer<String> alFallar) {
        if (boton != null) {
            boton.setDisable(true);
        }
        tarea.setOnSucceeded(e -> {
            if (boton != null) {
                boton.setDisable(false);
            }
            T datos = tarea.getValue();
            if (datos == null) {
                alNoEncontrar.run();
            } else {
                alEncontrar.accept(datos);
            }
        });
        tarea.setOnFailed(e -> {
            if (boton != null) {
                boton.setDisable(false);
            }
            alFallar.accept(causa(tarea.getException()));
        });
        iniciar(tarea);
    }

    /**
     * Para un DNI que ya esta en la base: lo compara con RENIEC y, si el nombre cambio, lo actualiza en la base
     * y avisa con el huesped actualizado (en el hilo de la interfaz). Si no hay Internet o no hay cambios,
     * no hace nada.
     */
    public static void actualizarIdentidadLocal(String dni, Consumer<Huesped> alActualizar) {
        dni(dni, null, reniec -> {
            Task<Huesped> actualizar = new Task<>() {
                @Override
                protected Huesped call() throws Exception {
                    return new ReservaService().reconciliarIdentidadDni(dni, reniec);
                }
            };
            actualizar.setOnSucceeded(e -> {
                if (actualizar.getValue() != null) {
                    alActualizar.accept(actualizar.getValue());
                }
            });
            iniciar(actualizar);
        }, () -> { }, motivo -> { });
    }

    /** Arranca la tarea en un hilo que no impide cerrar el programa. */
    public static void iniciar(Task<?> tarea) {
        Thread hilo = new Thread(tarea, "consulta-api");
        hilo.setDaemon(true);
        hilo.start();
    }

    /** Motivo legible de un fallo de conexion. */
    public static String causa(Throwable error) {
        return error == null || error.getMessage() == null ? "sin conexión" : error.getMessage();
    }
}
