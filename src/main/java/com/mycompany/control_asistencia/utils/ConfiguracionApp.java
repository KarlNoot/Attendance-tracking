package com.mycompany.control_asistencia.utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Carga configuracion externa sin incluir secretos en el codigo.
 *
 * <p>Orden de busqueda del archivo: propiedad de sistema
 * {@code attendance.config}, {@code config/db.properties} en el directorio de
 * trabajo y {@code ~/.attendance-tracking/db.properties}. Cada valor se puede
 * sobrescribir con la propiedad de sistema {@code attendance.<clave>} o con
 * una variable de entorno.</p>
 */
public final class ConfiguracionApp {

    private static final Properties PROPIEDADES = cargar();

    private ConfiguracionApp() {
    }

    public static String obtener(String clave) {
        return obtener(clave, null);
    }

    public static String obtener(String clave, String valorPorDefecto) {
        if (clave == null || clave.isBlank()) {
            return valorPorDefecto;
        }

        String valor = System.getProperty("attendance." + clave);
        if (valor == null) {
            valor = System.getProperty(clave);
        }
        if (valor == null) {
            valor = variableEntorno(clave);
        }
        if (valor == null) {
            valor = PROPIEDADES.getProperty(clave);
        }
        if (valor == null) {
            return valorPorDefecto;
        }
        valor = valor.trim();
        return valor.isEmpty() ? valorPorDefecto : valor;
    }

    public static boolean existe(String clave) {
        return obtener(clave) != null;
    }

    private static String variableEntorno(String clave) {
        return switch (clave) {
            case "db.url" -> System.getenv("ATTENDANCE_DB_URL");
            case "db.user" -> System.getenv("ATTENDANCE_DB_USER");
            case "db.password" -> System.getenv("ATTENDANCE_DB_PASSWORD");
            case "asistencias.estatusEntrada" ->
                    System.getenv("ATTENDANCE_ESTATUS_ENTRADA");
            case "asistencias.estatusJustificada" ->
                    System.getenv("ATTENDANCE_ESTATUS_JUSTIFICADA");
            default -> null;
        };
    }

    private static Properties cargar() {
        Properties propiedades = new Properties();
        for (Path ruta : rutasCandidatas()) {
            if (ruta != null && Files.isReadable(ruta)) {
                try (InputStream in = Files.newInputStream(ruta);
                     Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                    propiedades.load(reader);
                } catch (IOException ex) {
                    System.getLogger(ConfiguracionApp.class.getName())
                            .log(System.Logger.Level.WARNING,
                                    "No se pudo leer la configuracion externa.", ex);
                }
            }
        }
        return propiedades;
    }

    private static Path[] rutasCandidatas() {
        String indicada = System.getProperty("attendance.config");
        Path porPropiedad = indicada == null || indicada.isBlank()
                ? null : Path.of(indicada);
        Path porDirectorio = Path.of("config", "db.properties");
        Path porUsuario = Path.of(System.getProperty("user.home", "."),
                ".attendance-tracking", "db.properties");
        return new Path[]{porUsuario, porDirectorio, porPropiedad};
    }
}
