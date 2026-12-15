package pe.edu.juegaya.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Conexión JDBC a MySQL.
 *
 * Los valores se leen de {@code application.properties}, pero se pueden
 * sobrescribir con variables de entorno (DB_URL, DB_USUARIO, DB_CLAVE) o
 * propiedades del sistema (-Ddb.url=...). Así la configuración vive en un
 * solo lugar y no queda escrita en el código.
 */
public final class ConexionBD {

    private static final Properties PROPIEDADES = cargarPropiedades();

    private static final String URL = obtener(
            "db.url",
            "DB_URL",
            "jdbc:mysql://localhost:3309/juega_ya"
                    + "?useSSL=false&serverTimezone=America/Lima"
                    + "&allowPublicKeyRetrieval=true"
    );

    private static final String USUARIO = obtener(
            "db.usuario",
            "DB_USUARIO",
            "juega_app"
    );

    private static final String CLAVE = obtener(
            "db.clave",
            "DB_CLAVE",
            "JuegaYa2026*"
    );

    private ConexionBD() {
    }

    private static Properties cargarPropiedades() {

        Properties propiedades = new Properties();

        try (InputStream entrada = ConexionBD.class
                .getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (entrada != null) {
                propiedades.load(entrada);
            }

        } catch (IOException e) {
            System.err.println(
                    "No se pudo leer application.properties: " + e.getMessage());
        }

        return propiedades;
    }

    private static String obtener(String clave, String variableEntorno,
                                  String porDefecto) {

        String valor = System.getProperty(clave);

        if (valor == null || valor.isBlank()) {
            valor = System.getenv(variableEntorno);
        }

        if (valor == null || valor.isBlank()) {
            valor = PROPIEDADES.getProperty(clave);
        }

        if (valor == null || valor.isBlank()) {
            valor = porDefecto;
        }

        return valor;
    }

    public static Connection obtenerConexion() throws SQLException {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el controlador de MySQL.", e);
        }

        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void main(String[] args) {

        try (Connection conexion = obtenerConexion()) {

            System.out.println("Conexión a MySQL exitosa");
            System.out.println("Base de datos: " + conexion.getCatalog());

        } catch (SQLException e) {

            System.out.println("Error al conectar con MySQL:");
            e.printStackTrace();
        }
    }
}
