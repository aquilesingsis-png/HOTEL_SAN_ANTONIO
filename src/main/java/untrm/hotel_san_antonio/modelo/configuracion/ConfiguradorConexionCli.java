package untrm.hotel_san_antonio.modelo.configuracion;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import untrm.hotel_san_antonio.modelo.conexion.ConexionBD;

/** Punto de entrada técnico para aprovisionar una instalación sin interfaz gráfica. */
public final class ConfiguradorConexionCli {
    private ConfiguradorConexionCli() { }

    public static void main(String[] args) {
        boolean reconfigurar = contiene(args, "--reconfigurar");
        boolean configurarApi = contiene(args, "--configurar-api");
        try {
            if (configurarApi) {
                configurarApi();
                return;
            }
            if (GestorConfiguracion.existeConfiguracionPersistente() && !reconfigurar) {
                System.err.println("La aplicación ya tiene una configuración persistente.");
                System.exit(2);
            }
            if (reconfigurar && !GestorConfiguracion.reconfiguracionAutorizada()) {
                throw new SecurityException("La reconfiguración requiere autorización administrativa en ProgramData.");
            }
            try (BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
                String host = entrada.readLine();
                int port = Integer.parseInt(entrada.readLine());
                String database = entrada.readLine();
                String user = entrada.readLine();
                char[] password = entrada.readLine().toCharArray();
                try {
                    ConexionBD.probarConexion(host, port, database, user, password);
                    GestorConfiguracion.guardar(host.trim(), port, database.trim(), user.trim(), password);
                    if (!GestorConfiguracion.existeConfiguracionPersistente()) {
                        throw new IllegalStateException("No se pudo comprobar la configuración guardada.");
                    }
                    System.out.println("Configuración guardada correctamente.");
                } finally {
                    java.util.Arrays.fill(password, '\0');
                }
            }
        } catch (Exception error) {
            System.err.println("No se pudo configurar la conexión: " + error.getMessage());
            System.exit(1);
        }
    }

    private static void configurarApi() throws Exception {
        try (BufferedReader entrada = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            String reniec = entrada.readLine();
            String sunat = entrada.readLine();
            String decolecta = entrada.readLine();
            if (sunat == null || sunat.isBlank()) sunat = reniec;
            GestorConfiguracion.guardarTokensApi(reniec, sunat, decolecta);
            if (!GestorConfiguracion.existenCredencialesApi()) {
                throw new IllegalStateException("No se pudo comprobar el almacén de tokens.");
            }
            System.out.println("Tokens API guardados correctamente.");
        }
    }

    private static boolean contiene(String[] args, String esperado) {
        if (args == null) return false;
        for (String argumento : args) {
            if (esperado.equalsIgnoreCase(argumento)) return true;
        }
        return false;
    }
}
