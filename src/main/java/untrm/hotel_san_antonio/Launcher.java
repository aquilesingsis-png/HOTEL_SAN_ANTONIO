package untrm.hotel_san_antonio;

import java.util.Arrays;
import untrm.hotel_san_antonio.modelo.configuracion.ConfiguradorConexionCli;

/** Punto de entrada de la distribucion JavaFX no modular. */
public final class Launcher {
    private Launcher() {
    }

    public static void main(String[] args) {
        if (args != null && Arrays.asList(args).contains("--configurar-cli")) {
            ConfiguradorConexionCli.main(Arrays.stream(args)
                    .filter(argumento -> !"--configurar-cli".equals(argumento))
                    .toArray(String[]::new));
            return;
        }
        App.main(args);
    }
}
