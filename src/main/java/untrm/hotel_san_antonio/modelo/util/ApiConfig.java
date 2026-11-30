package untrm.hotel_san_antonio.modelo.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import untrm.hotel_san_antonio.modelo.conexion.ConexionBD;

/**
 * Carga los tokens de las APIs desde config.properties (en la raiz del
 * proyecto, junto a pom.xml). Ese archivo NO se sube a Git (esta en
 * .gitignore) — cada integrante debe copiar config.properties.example
 * como config.properties y pedir los tokens reales al equipo.
 */
public class ApiConfig {

    private static final Properties props = new Properties();
    private static boolean cargado = false;

    private static void cargarSiHaceFalta() {
        if (cargado) return;
        Path externa = ConexionBD.rutaConfiguracionExterna();
        Path origen = Files.isRegularFile(externa) ? externa : Path.of("config.properties");
        try (InputStream in = Files.newInputStream(origen)) {
            props.load(in);
        } catch (IOException e) {
            throw new RuntimeException(
                "No se pudo cargar la configuración externa de la aplicación.", e);
        }
        cargado = true;
    }

    public static String getReniecToken() {
        cargarSiHaceFalta();
        return props.getProperty("reniec.token");
    }

    public static String getSunatRucToken() {
        cargarSiHaceFalta();
        return props.getProperty("sunat.ruc.token");
    }

    public static String getDecolectaToken() {
        cargarSiHaceFalta();
        return props.getProperty("decolecta.token");
    }
}
