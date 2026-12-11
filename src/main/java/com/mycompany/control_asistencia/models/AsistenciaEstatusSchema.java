package com.mycompany.control_asistencia.models;

import com.mycompany.control_asistencia.utils.ConfiguracionApp;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Inspecciona el dominio real de asistencias.estatus y resuelve valores sin
 * asumir que todos los esquemas usan los mismos nombres.
 */
final class AsistenciaEstatusSchema {

    private static final Pattern VALOR_ENUM =
            Pattern.compile("'((?:''|\\\\.|[^'])*)'");
    private static final List<String> PRESENCIA_CONVENCIONAL = List.of(
            "presente", "asistencia", "asistio", "asistido");

    private AsistenciaEstatusSchema() {
    }

    static ColumnInfo inspeccionar(Connection con) throws SQLException {
        String sql = """
            SELECT COLUMN_NAME, DATA_TYPE, COLUMN_TYPE, IS_NULLABLE,
                   COLUMN_DEFAULT, CHARACTER_MAXIMUM_LENGTH
            FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = DATABASE()
              AND TABLE_NAME = 'asistencias'
              AND COLUMN_NAME IN ('estatus', 'motivo_justificacion')
            """;
        ColumnInfo estatus = null;
        boolean motivo = false;
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String columna = rs.getString("COLUMN_NAME");
                if ("motivo_justificacion".equalsIgnoreCase(columna)) {
                    motivo = true;
                } else if ("estatus".equalsIgnoreCase(columna)) {
                    String columnType = rs.getString("COLUMN_TYPE");
                    estatus = new ColumnInfo(
                            rs.getString("DATA_TYPE"),
                            columnType,
                            "YES".equalsIgnoreCase(rs.getString("IS_NULLABLE")),
                            rs.getString("COLUMN_DEFAULT"),
                            rs.getObject("CHARACTER_MAXIMUM_LENGTH") == null
                                    ? null : rs.getLong("CHARACTER_MAXIMUM_LENGTH"),
                            extraerValoresEnum(columnType),
                            motivo);
                }
            }
        }
        if (estatus != null) {
            estatus.motivoJustificacionExiste = motivo;
        }
        return estatus;
    }

    static String resolverPresencia(Connection con) throws SQLException {
        ColumnInfo info = inspeccionar(con);
        if (info == null) {
            throw new SQLException(
                    "No se encontro la columna asistencias.estatus en el esquema actual.");
        }
        String configurado = ConfiguracionApp.obtener("asistencias.estatusEntrada");
        if (configurado != null && !configurado.isBlank()) {
            String valor = configurado.trim();
            validarValorEnum(info, valor, "asistencias.estatusEntrada");
            if (info.valoresEnum.isEmpty() && !esDominioTexto(info)) {
                throw new SQLException(
                        "No se puede validar asistencias.estatusEntrada: "
                        + "asistencias.estatus no es ENUM ni una columna de texto.");
            }
            validarLongitudTexto(info, valor, "asistencias.estatusEntrada");
            if (info.valoresEnum.isEmpty()
                    && tieneCheckQueMencionaEstatus(con)
                    && !checkIncluyeEstatus(con, valor)) {
                throw new SQLException(
                        "El valor configurado en asistencias.estatusEntrada no aparece "
                        + "entre los valores permitidos por el CHECK de asistencias.estatus.");
            }
            return valor;
        }

        for (String buscado : PRESENCIA_CONVENCIONAL) {
            for (String permitido : info.valoresEnum) {
                if (normalizar(permitido).equals(buscado)) {
                    return permitido;
                }
            }
        }
        if (info.valoresEnum.isEmpty()
                && PRESENCIA_CONVENCIONAL.contains(normalizar(info.valorDefault))) {
            return null; // El valor por defecto ya identifica presencia.
        }
        if (info.valoresEnum.isEmpty()
                && info.nullable
                && info.valorDefault == null) {
            throw new SQLException(
                    "asistencias.estatus admite NULL, pero NULL no confirma presencia. "
                    + "Configure asistencias.estatusEntrada con el valor real de presencia.");
        }

        String permitidos = info.valoresEnum.isEmpty()
                ? "(columna " + info.dataType + ", DEFAULT=" + info.valorDefault + ")"
                : String.join(", ", info.valoresEnum);
        throw new SQLException(
                "No se pudo identificar un valor de presencia permitido para "
                + "asistencias.estatus. Valores/dominio detectados: " + permitidos
                + ". Configure asistencias.estatusEntrada con un valor exacto del esquema.");
    }

    /** Devuelve el valor válido de justificación o null si el esquema no lo admite. */
    static String resolverJustificada(Connection con, ColumnInfo info)
            throws SQLException {
        if (info == null) {
            return null;
        }
        String configurado = ConfiguracionApp.obtener("asistencias.estatusJustificada");
        if (configurado != null && !configurado.isBlank()) {
            String valor = configurado.trim();
            validarValorEnum(info, valor, "asistencias.estatusJustificada");
            if (!info.valoresEnum.isEmpty()) {
                return valor;
            }
            if (!esDominioTexto(info)) {
                return null;
            }
            validarLongitudTexto(info, valor, "asistencias.estatusJustificada");
            if (tieneCheckQueMencionaEstatus(con)
                    && !checkIncluyeEstatus(con, valor)) {
                throw new SQLException(
                        "asistencias.estatusJustificada no aparece entre los valores "
                        + "permitidos por la restriccion CHECK de asistencias.estatus.");
            }
            return valor;
        }

        for (String permitido : info.valoresEnum) {
            if (normalizar(permitido).equals("justificada")) {
                return permitido;
            }
        }
        if (!info.valoresEnum.isEmpty() || !esDominioTexto(info)) {
            return null;
        }
        if (tieneCheckQueMencionaEstatus(con)
                && !checkIncluyeEstatus(con, "Justificada")) {
            return null;
        }
        if (info.longitudCaracteres != null
                && info.longitudCaracteres < "Justificada".length()) {
            return null;
        }
        return "Justificada";
    }

    private static void validarValorEnum(ColumnInfo info, String valor, String clave)
            throws SQLException {
        if (!info.valoresEnum.isEmpty() && !info.valoresEnum.contains(valor)) {
            throw new SQLException("El valor configurado en " + clave
                    + " no pertenece al ENUM de asistencias.estatus. Valores permitidos: "
                    + String.join(", ", info.valoresEnum));
        }
    }

    private static void validarLongitudTexto(ColumnInfo info, String valor,
                                             String clave) throws SQLException {
        if (info.longitudCaracteres != null
                && valor.length() > info.longitudCaracteres) {
            throw new SQLException("El valor configurado en " + clave
                    + " supera la longitud maxima de asistencias.estatus ("
                    + info.longitudCaracteres + ").");
        }
    }

    private static boolean esDominioTexto(ColumnInfo info) {
        String tipo = info.dataType == null ? "" : info.dataType.toLowerCase(Locale.ROOT);
        return List.of("char", "varchar", "tinytext", "text", "mediumtext", "longtext")
                .contains(tipo);
    }

    private static boolean tieneCheckQueMencionaEstatus(Connection con)
            throws SQLException {
        String sql = """
            SELECT cc.CHECK_CLAUSE
            FROM information_schema.TABLE_CONSTRAINTS tc
            INNER JOIN information_schema.CHECK_CONSTRAINTS cc
              ON cc.CONSTRAINT_SCHEMA = tc.CONSTRAINT_SCHEMA
             AND cc.CONSTRAINT_NAME = tc.CONSTRAINT_NAME
            WHERE tc.TABLE_SCHEMA = DATABASE()
              AND tc.TABLE_NAME = 'asistencias'
              AND tc.CONSTRAINT_TYPE = 'CHECK'
            """;
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String clause = rs.getString(1);
                if (clause != null && normalizar(clause).contains("estatus")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean checkIncluyeEstatus(Connection con, String valor)
            throws SQLException {
        String sql = """
            SELECT cc.CHECK_CLAUSE
            FROM information_schema.TABLE_CONSTRAINTS tc
            INNER JOIN information_schema.CHECK_CONSTRAINTS cc
              ON cc.CONSTRAINT_SCHEMA = tc.CONSTRAINT_SCHEMA
             AND cc.CONSTRAINT_NAME = tc.CONSTRAINT_NAME
            WHERE tc.TABLE_SCHEMA = DATABASE()
              AND tc.TABLE_NAME = 'asistencias'
              AND tc.CONSTRAINT_TYPE = 'CHECK'
            """;
        boolean existeCheckDeEstatus = false;
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String clause = rs.getString(1);
                if (clause != null && normalizar(clause).contains("estatus")) {
                    existeCheckDeEstatus = true;
                    if (checkExplicitoIncluyeValor(clause, valor)) {
                        return true;
                    }
                }
            }
        }
        return !existeCheckDeEstatus;
    }

    private static boolean checkExplicitoIncluyeValor(String clause, String valor) {
        String expresion = normalizar(clause);
        String literal = "['\"]" + Pattern.quote(normalizar(valor)) + "['\"]";
        Pattern igualdad = Pattern.compile(
                "(?:\\bestatus\\b\\s*=\\s*" + literal
                + "|" + literal + "\\s*=\\s*\\bestatus\\b)");
        Pattern pertenencia = Pattern.compile(
                "\\bin\\s*\\([^)]*" + literal + "[^)]*\\)");
        return igualdad.matcher(expresion).find()
                || pertenencia.matcher(expresion).find();
    }

    private static List<String> extraerValoresEnum(String tipo) {
        if (tipo == null || !tipo.regionMatches(true, 0, "enum(", 0, 5)) {
            return List.of();
        }
        List<String> valores = new ArrayList<>();
        Matcher matcher = VALOR_ENUM.matcher(tipo);
        while (matcher.find()) {
            valores.add(matcher.group(1).replace("''", "'").replace("\\'", "'"));
        }
        return List.copyOf(valores);
    }

    private static String normalizar(String valor) {
        return Normalizer.normalize(valor == null ? "" : valor,
                        Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }

    static final class ColumnInfo {
        final String dataType;
        final String columnType;
        final boolean nullable;
        final String valorDefault;
        final Long longitudCaracteres;
        final List<String> valoresEnum;
        boolean motivoJustificacionExiste;

        ColumnInfo(String dataType, String columnType, boolean nullable,
                   String valorDefault, Long longitudCaracteres,
                   List<String> valoresEnum, boolean motivoJustificacionExiste) {
            this.dataType = dataType;
            this.columnType = columnType;
            this.nullable = nullable;
            this.valorDefault = valorDefault;
            this.longitudCaracteres = longitudCaracteres;
            this.valoresEnum = List.copyOf(valoresEnum);
            this.motivoJustificacionExiste = motivoJustificacionExiste;
        }
    }
}
