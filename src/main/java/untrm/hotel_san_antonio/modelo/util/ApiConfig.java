package untrm.hotel_san_antonio.modelo.util;

import java.io.IOException;
import untrm.hotel_san_antonio.modelo.configuracion.GestorConfiguracion;

/**
 * Recupera los tokens desde el almacén DPAPI externo de la instalación.
 */
public class ApiConfig {

    public static String getReniecToken() {
        return leer("reniec.token");
    }

    public static String getSunatRucToken() {
        return leer("sunat.ruc.token");
    }

    public static String getDecolectaToken() {
        return leer("decolecta.token");
    }

    public static String exigir(String propiedad, String nombreServicio) {
        String token = leer(propiedad);
        if (token == null || token.isBlank() || token.startsWith("PEGAR_")) {
            throw new IllegalStateException("Configure el token de " + nombreServicio + " mediante ConfigurarConexion.ps1 -ConfigurarApi.");
        }
        return token;
    }

    private static String leer(String propiedad) {
        try {
            return GestorConfiguracion.leerTokenApi(propiedad);
        } catch (IOException | RuntimeException error) {
            throw new IllegalStateException("No se pudo recuperar la credencial externa de la API.", error);
        }
    }
}
