package untrm.hotel_san_antonio.modelo.conexion;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import untrm.hotel_san_antonio.modelo.seguridad.SesionActual;
import untrm.hotel_san_antonio.modelo.configuracion.GestorConfiguracion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ConexionBD {
    private static final Logger LOG = Logger.getLogger(ConexionBD.class.getName());
    private static final int TIEMPO_CONEXION_MS = 5000;
    private static final String TIEMPO_RESPUESTA_MS = "60000";
    private static final int CONEXIONES_MAXIMAS = 10;

    private static Properties configuracion;
    private static long marcaArchivo = Long.MIN_VALUE;
    private static boolean avisoSinArchivo;
    private static HikariDataSource grupo;
    private static String claveDelGrupo;

    /** Ruta persistente de configuracion para la aplicacion instalada. */
    public static Path rutaConfiguracionExterna() {
        return GestorConfiguracion.rutaPropiedades();
    }

    public static boolean configuracionExternaValida() {
        return GestorConfiguracion.existeConfiguracionPersistente();
    }

    /** Valida conectividad y un esquema mínimo sin modificar la base de datos. */
    public static void probarConexion(String host, int port, String database, String usuario, char[] password)
            throws SQLException {
        if (host == null || host.isBlank() || database == null || database.isBlank()
                || usuario == null || usuario.isBlank() || port < 1 || port > 65535 || password == null) {
            throw new SQLException("Los parámetros JDBC no son válidos.");
        }
        String url = GestorConfiguracion.construirUrl(host.trim(), port, database.trim());
        String secreto = new String(password);
        try (Connection conexion = java.sql.DriverManager.getConnection(url, usuario.trim(), secreto);
             PreparedStatement prueba = conexion.prepareStatement("SELECT 1")) {
            prueba.executeQuery();
            try (PreparedStatement esquema = conexion.prepareStatement(
                    "SELECT COUNT(*) FROM information_schema.tables "
                            + "WHERE table_schema = DATABASE() AND table_name IN (?, ?, ?)")) {
                esquema.setString(1, "usuario");
                esquema.setString(2, "huesped");
                esquema.setString(3, "habitacion");
                try (var resultado = esquema.executeQuery()) {
                    if (!resultado.next() || resultado.getInt(1) < 3) {
                        throw new SQLException("La base de datos no contiene el esquema hotelero requerido.");
                    }
                }
            }
        } finally {
            secreto = null;
        }
    }

    public static Connection conectar() throws SQLException {
        Properties archivo = configuracion();
        String url = valor("HOTEL_DB_URL", "db.url", archivo);
        String usuario = valor("HOTEL_DB_USER", "db.user", archivo);
        String password = valor("HOTEL_DB_PASSWORD", "db.password", archivo);
        boolean externa = Files.isRegularFile(GestorConfiguracion.rutaPropiedades());
        if ((password == null || password.isBlank()) && externa
                && Files.isRegularFile(GestorConfiguracion.rutaCredenciales())) {
            try {
                password = GestorConfiguracion.leerPassword();
            } catch (IOException | RuntimeException error) {
                throw new SQLException("No se pudo descifrar la credencial JDBC protegida.", error);
            }
        }
        if (url == null || url.isBlank() || usuario == null || usuario.isBlank()) {
            throw new SQLException("Configure db.url y db.user en config.properties o mediante HOTEL_DB_URL y HOTEL_DB_USER.");
        }
        if (password == null) password = "";
        Connection conexion = grupo(url, usuario, password).getConnection();
        marcarUsuario(conexion);
        return conexion;
    }

    /**
     * Marca la conexión con el usuario que inició sesión (0 si todavía no hay sesión). Los triggers de auditoría
     * solo anotan los cambios que llegan sin esa marca, o sea los hechos directo en la base de datos.
     */
    private static void marcarUsuario(Connection conexion) throws SQLException {
        var sesion = SesionActual.getUsuario();
        try (PreparedStatement ps = conexion.prepareStatement("SET @auditoria_usuario_id = ?")) {
            ps.setInt(1, sesion == null ? 0 : sesion.getIdUsuario());
            ps.execute();
        } catch (SQLException error) {
            conexion.close();
            throw error;
        }
    }

    /** Cierra el grupo de conexiones y sus hilos; se llama al salir del programa. */
    public static synchronized void cerrar() {
        if (grupo != null && !grupo.isClosed()) {
            grupo.close();
        }
    }

    /** El grupo de conexiones; si cambia la configuración (url, usuario o clave), se arma uno nuevo. */
    private static synchronized HikariDataSource grupo(String url, String usuario, String password) {
        String clave = url + "\n" + usuario + "\n" + password;
        if (grupo == null || grupo.isClosed() || !clave.equals(claveDelGrupo)) {
            if (grupo != null && !grupo.isClosed()) {
                grupo.close();
            }
            HikariConfig config = new HikariConfig();
            config.setPoolName("hotel-san-antonio");
            config.setJdbcUrl(url);
            config.setUsername(usuario);
            config.setPassword(password);
            config.setMaximumPoolSize(CONEXIONES_MAXIMAS);
            config.setMinimumIdle(1);
            config.setConnectionTimeout(TIEMPO_CONEXION_MS);
            config.setInitializationFailTimeout(-1); // el aviso de que MySQL no responde sale al pedir la conexión
            if (!url.contains("connectTimeout")) config.addDataSourceProperty("connectTimeout", String.valueOf(TIEMPO_CONEXION_MS));
            if (!url.contains("socketTimeout")) config.addDataSourceProperty("socketTimeout", TIEMPO_RESPUESTA_MS);
            grupo = new HikariDataSource(config);
            claveDelGrupo = clave;
        }
        return grupo;
    }

    /** Valores incluidos + configuracion persistente externa y fallback de desarrollo. */
    private static synchronized Properties configuracion() throws SQLException {
        Path externo = rutaConfiguracionExterna();
        long marca = Files.isRegularFile(externo) ? externo.toFile().lastModified() : -1;
        if (configuracion != null && marca == marcaArchivo) {
            return configuracion;
        }
        Properties nueva = new Properties();
        try (InputStream in = ConexionBD.class.getResourceAsStream(
                "/untrm/hotel_san_antonio/db-defaults.properties")) {
            if (in != null) nueva.load(in);
        } catch (IOException error) {
            throw new SQLException("No se pudo leer la configuración JDBC incluida.", error);
        }
        if (marca >= 0) {
            try (InputStream in = Files.newInputStream(externo)) {
                nueva.load(in);
            } catch (IOException error) {
                throw new SQLException("No se pudo leer la configuración externa.", error);
            }
        } else {
            Path desarrollo = Path.of("config.properties").toAbsolutePath().normalize();
            if (Files.isRegularFile(desarrollo)) {
                try (InputStream in = Files.newInputStream(desarrollo)) { nueva.load(in); }
                catch (IOException error) { throw new SQLException("No se pudo leer la configuración local.", error); }
            } else if (!avisoSinArchivo) {
                avisoSinArchivo = true;
                LOG.log(Level.WARNING, "No se encontró configuración externa en {0}.", externo);
            }
        }
        configuracion = nueva;
        marcaArchivo = marca;
        return nueva;
    }

    private static String valor(String variable, String propiedad, Properties archivo) {
        String sistema = System.getProperty(propiedad);
        if (sistema != null) return sistema;
        String entorno = System.getenv(variable);
        return entorno != null ? entorno : archivo.getProperty(propiedad);
    }
}
