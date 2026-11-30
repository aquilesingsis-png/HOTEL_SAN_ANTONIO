package untrm.hotel_san_antonio.modelo.configuracion;

import com.sun.jna.platform.win32.Crypt32Util;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.Properties;

/** Gestiona la configuración externa de una instalación Windows. */
public final class GestorConfiguracion {
    private static final String CARPETA = "HotelSanAntonio";
    private static final String ARCHIVO_CREDENCIALES = "credenciales.dat";
    private static final String ARCHIVO_CREDENCIALES_API = "credenciales-api.dat";

    private GestorConfiguracion() { }

    public static Path rutaCarpeta() {
        String local = System.getProperty("hotel.localAppData");
        if (local == null || local.isBlank()) local = System.getenv("LOCALAPPDATA");
        Path base = local == null || local.isBlank()
                ? Path.of(System.getProperty("user.home"), "AppData", "Local")
                : Path.of(local);
        return base.resolve(CARPETA);
    }

    public static Path rutaPropiedades() {
        return rutaCarpeta().resolve("config.properties");
    }

    public static Path rutaCredenciales() {
        return rutaCarpeta().resolve(ARCHIVO_CREDENCIALES);
    }

    public static Path rutaCredencialesApi() {
        return rutaCarpeta().resolve(ARCHIVO_CREDENCIALES_API);
    }

    /** Marcador creado por un responsable autorizado para permitir una reconfiguración. */
    public static Path rutaAutorizacionReconfiguracion() {
        String programData = System.getenv("ProgramData");
        Path base = programData == null || programData.isBlank()
                ? Path.of("C:", "ProgramData") : Path.of(programData);
        return base.resolve(CARPETA).resolve("reconfigurar.allow");
    }

    public static boolean reconfiguracionAutorizada() {
        return Files.isRegularFile(rutaAutorizacionReconfiguracion());
    }

    public static boolean existeConfiguracionPersistente() {
        return Files.isRegularFile(rutaPropiedades()) && Files.isRegularFile(rutaCredenciales());
    }

    public static void guardar(String host, int port, String database, String user, char[] password)
            throws IOException {
        if (password == null) {
            throw new IllegalArgumentException("La contraseña JDBC no puede ser nula.");
        }
        Files.createDirectories(rutaCarpeta());
        Properties props = new Properties();
        props.setProperty("db.url", construirUrl(host, port, database));
        props.setProperty("db.host", host);
        props.setProperty("db.port", Integer.toString(port));
        props.setProperty("db.name", database);
        props.setProperty("db.user", user);
        Path temporal = Files.createTempFile(rutaCarpeta(), "config-", ".tmp");
        try (var out = Files.newOutputStream(temporal)) {
            props.store(out, "Configuración externa de Hotel San Antonio");
        }
        reemplazar(temporal, rutaPropiedades());

        byte[] plain = new String(password).getBytes(StandardCharsets.UTF_8);
        byte[] protegido;
        try {
            protegido = Crypt32Util.cryptProtectData(plain);
        } finally {
            java.util.Arrays.fill(plain, (byte) 0);
        }
        Path temporalCredencial = Files.createTempFile(rutaCarpeta(), "credenciales-", ".tmp");
        try {
            Files.writeString(temporalCredencial, Base64.getEncoder().encodeToString(protegido),
                    StandardCharsets.US_ASCII);
            reemplazar(temporalCredencial, rutaCredenciales());
        } finally {
            java.util.Arrays.fill(protegido, (byte) 0);
            Files.deleteIfExists(temporalCredencial);
        }
    }

    public static String leerPassword() throws IOException {
        if (!Files.isRegularFile(rutaCredenciales())) {
            return null;
        }
        byte[] protegido = Base64.getDecoder().decode(Files.readString(rutaCredenciales(), StandardCharsets.US_ASCII).trim());
        byte[] plain = Crypt32Util.cryptUnprotectData(protegido);
        try {
            return new String(plain, StandardCharsets.UTF_8);
        } finally {
            java.util.Arrays.fill(protegido, (byte) 0);
            java.util.Arrays.fill(plain, (byte) 0);
        }
    }

    /** Guarda los tokens API como un bloque protegido con Windows DPAPI. */
    public static void guardarTokensApi(String reniec, String sunat, String decolecta) throws IOException {
        validarSecreto(reniec, "RENIEC");
        validarSecreto(sunat, "SUNAT");
        validarSecreto(decolecta, "Decolecta");
        Properties tokens = new Properties();
        tokens.setProperty("reniec.token", reniec);
        tokens.setProperty("sunat.ruc.token", sunat);
        tokens.setProperty("decolecta.token", decolecta);
        java.io.ByteArrayOutputStream salida = new java.io.ByteArrayOutputStream();
        tokens.store(salida, "Credenciales API protegidas");
        byte[] plain = salida.toByteArray();
        byte[] protegido;
        try {
            protegido = Crypt32Util.cryptProtectData(plain);
        } finally {
            java.util.Arrays.fill(plain, (byte) 0);
        }
        Files.createDirectories(rutaCarpeta());
        Path temporal = Files.createTempFile(rutaCarpeta(), "credenciales-api-", ".tmp");
        try {
            Files.writeString(temporal, Base64.getEncoder().encodeToString(protegido), StandardCharsets.US_ASCII);
            reemplazar(temporal, rutaCredencialesApi());
        } finally {
            java.util.Arrays.fill(protegido, (byte) 0);
            Files.deleteIfExists(temporal);
        }
    }

    public static String leerTokenApi(String propiedad) throws IOException {
        if (!Files.isRegularFile(rutaCredencialesApi())) return null;
        byte[] protegido = Base64.getDecoder().decode(
                Files.readString(rutaCredencialesApi(), StandardCharsets.US_ASCII).trim());
        byte[] plain = Crypt32Util.cryptUnprotectData(protegido);
        try (var entrada = new java.io.ByteArrayInputStream(plain)) {
            Properties tokens = new Properties();
            tokens.load(entrada);
            return tokens.getProperty(propiedad);
        } finally {
            java.util.Arrays.fill(protegido, (byte) 0);
            java.util.Arrays.fill(plain, (byte) 0);
        }
    }

    public static boolean existenCredencialesApi() {
        return Files.isRegularFile(rutaCredencialesApi());
    }

    private static void validarSecreto(String valor, String nombre) {
        if (valor == null || valor.isBlank() || valor.startsWith("PEGAR_")) {
            throw new IllegalArgumentException("El token de " + nombre + " es obligatorio.");
        }
    }

    public static String construirUrl(String host, int port, String database) {
        return "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?serverTimezone=America/Lima&useSSL=false&allowPublicKeyRetrieval=true";
    }

    private static void reemplazar(Path temporal, Path destino) throws IOException {
        try {
            Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (java.nio.file.AtomicMoveNotSupportedException e) {
            Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
