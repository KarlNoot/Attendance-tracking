package com.mycompany.control_asistencia.models;

import com.mycompany.control_asistencia.utils.ConfiguracionApp;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Pool de conexiones configurado externamente.
 *
 * <p>No contiene credenciales. La URL, el usuario y la contrasena se leen de
 * {@code config/db.properties}, de variables de entorno o de propiedades de
 * sistema. La URL por defecto apunta exclusivamente a una base local.</p>
 */
public final class ConexionDB {

    private static final String URL_POR_DEFECTO =
            "jdbc:mysql://localhost:3306/pitalla-itson"
            + "?useSSL=false&allowPublicKeyRetrieval=true"
            + "&serverTimezone=America/Hermosillo&characterEncoding=UTF-8";

    private static volatile HikariDataSource dataSource;

    private ConexionDB() {
    }

    public static Connection getConnection() throws SQLException {
        return obtenerDataSource().getConnection();
    }

    private static HikariDataSource obtenerDataSource() throws SQLException {
        HikariDataSource actual = dataSource;
        if (actual != null) {
            return actual;
        }
        synchronized (ConexionDB.class) {
            if (dataSource == null) {
                dataSource = crearDataSource();
            }
            return dataSource;
        }
    }

    private static HikariDataSource crearDataSource() throws SQLException {
        String url = ConfiguracionApp.obtener("db.url", URL_POR_DEFECTO);
        String usuario = ConfiguracionApp.obtener("db.user");
        String password = ConfiguracionApp.obtener("db.password", "");

        if (usuario == null || usuario.isBlank()) {
            throw new SQLException(
                    "Falta configurar el usuario de MySQL. Cree config/db.properties "
                    + "a partir de config/db.properties.example o defina "
                    + "ATTENDANCE_DB_USER.");
        }

        HikariConfig config = new HikariConfig();
        config.setPoolName("AttendanceTrackingPool");
        config.setJdbcUrl(url);
        config.setUsername(usuario);
        config.setPassword(password);
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(1);
        config.setConnectionTimeout(10_000);
        config.setValidationTimeout(5_000);
        config.setInitializationFailTimeout(-1);

        try {
            return new HikariDataSource(config);
        } catch (RuntimeException ex) {
            throw new SQLException(
                    "No se pudo crear el pool de conexiones. Verifique la "
                    + "configuracion externa de la base de datos.", ex);
        }
    }

    /** Libera el pool; util para pruebas o para cerrar la aplicacion. */
    public static void cerrar() {
        HikariDataSource actual = dataSource;
        dataSource = null;
        if (actual != null) {
            actual.close();
        }
    }
}
