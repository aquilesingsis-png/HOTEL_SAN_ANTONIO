package untrm.hotel_san_antonio.modelo.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.Properties;
import com.sun.jna.platform.win32.Crypt32Util;
import untrm.hotel_san_antonio.modelo.conexion.ConexionBD;

/**
 * Carga los tokens desde el archivo externo protegido por Windows DPAPI.
 * Como compatibilidad, también acepta tokens en config.properties cuando
 * todavía no existe credenciales-api.dat.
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
        cargarCredencialesApi(externa.getParent());
        cargado = true;
    }

    private static void cargarCredencialesApi(Path carpeta) {
        if (carpeta == null) return;
        Path archivo = carpeta.resolve("credenciales-api.dat");
        if (!Files.isRegularFile(archivo)) return;
        byte[] protegido = null;
        byte[] claro = null;
        try {
            protegido = Base64.getDecoder().decode(Files.readString(archivo, StandardCharsets.US_ASCII).trim());
            claro = Crypt32Util.cryptUnprotectData(protegido);
            Properties api = new Properties();
            api.load(new StringReader(new String(claro, StandardCharsets.UTF_8)));
            copiarSiFalta(api, "reniec.token");
            copiarSiFalta(api, "sunat.ruc.token");
            copiarSiFalta(api, "decolecta.token");
        } catch (IOException | RuntimeException error) {
            throw new RuntimeException("No se pudieron descifrar las credenciales de las APIs.", error);
        } finally {
            if (protegido != null) Arrays.fill(protegido, (byte) 0);
            if (claro != null) Arrays.fill(claro, (byte) 0);
        }
    }

    private static void copiarSiFalta(Properties api, String clave) {
        String actual = props.getProperty(clave);
        String protegido = api.getProperty(clave);
        if ((actual == null || actual.isBlank()) && protegido != null && !protegido.isBlank()) {
            props.setProperty(clave, protegido.trim());
        }
    }

    public static String getReniecToken() {
        cargarSiHaceFalta();
        return props.getProperty("reniec.token", "").trim();
    }

    public static String getSunatRucToken() {
        cargarSiHaceFalta();
        return props.getProperty("sunat.ruc.token", "").trim();
    }

    public static String getDecolectaToken() {
        cargarSiHaceFalta();
        return props.getProperty("decolecta.token", "").trim();
    }
}
