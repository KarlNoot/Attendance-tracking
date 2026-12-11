package com.mycompany.control_asistencia.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class AsistenciaEstatusSchemaTest {

    @AfterEach
    void limpiarConfiguracion() {
        System.clearProperty("attendance.asistencias.estatusEntrada");
        System.clearProperty("attendance.asistencias.estatusJustificada");
    }

    @Test
    void reconoceValorEnumPersonalizadoConAcento() throws Exception {
        Connection con = conexion("enum('Asistió','Falta')", "enum",
                "Falta", "NO", 12L);
        assertEquals("Asistió", AsistenciaEstatusSchema.resolverPresencia(con));
    }

    @Test
    void aceptaValorEnumPersonalizadoConfiguradoSoloSiEstaPermitido() throws Exception {
        System.setProperty("attendance.asistencias.estatusEntrada", "EnClase");
        Connection con = conexion("enum('EnClase','Falta')", "enum",
                "Falta", "NO", 12L);
        assertEquals("EnClase", AsistenciaEstatusSchema.resolverPresencia(con));

        System.setProperty("attendance.asistencias.estatusEntrada", "Presente");
        assertThrows(java.sql.SQLException.class,
                () -> AsistenciaEstatusSchema.resolverPresencia(con));
    }

    @Test
    void varcharConDefaultFaltaExigeValorDePresenciaConfigurado() throws Exception {
        Connection con = conexion("varchar(20)", "varchar", "Falta", "NO", 20L);
        assertThrows(java.sql.SQLException.class,
                () -> AsistenciaEstatusSchema.resolverPresencia(con));

        System.setProperty("attendance.asistencias.estatusEntrada", "Asistio-OK");
        assertEquals("Asistio-OK", AsistenciaEstatusSchema.resolverPresencia(con));
    }

    @Test
    void usaDefaultSoloCuandoEseDefaultYaSignificaPresencia() throws Exception {
        Connection con = conexion("varchar(20)", "varchar", "Presente", "NO", 20L);
        assertNull(AsistenciaEstatusSchema.resolverPresencia(con));
    }

    @Test
    void rechazaValorConfiguradoSiLaColumnaNoEsEnumNiTexto() throws Exception {
        System.setProperty("attendance.asistencias.estatusEntrada", "Presente");
        Connection con = conexion("int", "int", "0", "NO", null);
        assertThrows(java.sql.SQLException.class,
                () -> AsistenciaEstatusSchema.resolverPresencia(con));
    }

    @Test
    void sincronizacionSoloAceptaJustificadaPermitida() throws Exception {
        Connection enumPermitido = conexion(
                "enum('Falta','Justificada')", "enum", "Falta", "NO", 15L);
        AsistenciaEstatusSchema.ColumnInfo info =
                AsistenciaEstatusSchema.inspeccionar(enumPermitido);
        assertEquals("Justificada",
                AsistenciaEstatusSchema.resolverJustificada(enumPermitido, info));

        Connection enumNoPermitido = conexion(
                "enum('Falta','Presente')", "enum", "Falta", "NO", 15L);
        AsistenciaEstatusSchema.ColumnInfo infoNoPermitido =
                AsistenciaEstatusSchema.inspeccionar(enumNoPermitido);
        assertNull(AsistenciaEstatusSchema.resolverJustificada(
                enumNoPermitido, infoNoPermitido));
    }

    private static Connection conexion(String columnType, String dataType,
                                       String defaultValue, String nullable,
                                       Long maxLength) {
        List<Map<String, Object>> columns = new ArrayList<>();
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("COLUMN_NAME", "estatus");
        status.put("DATA_TYPE", dataType);
        status.put("COLUMN_TYPE", columnType);
        status.put("IS_NULLABLE", nullable);
        status.put("COLUMN_DEFAULT", defaultValue);
        status.put("CHARACTER_MAXIMUM_LENGTH", maxLength);
        columns.add(status);
        Map<String, Object> reason = new LinkedHashMap<>();
        reason.put("COLUMN_NAME", "motivo_justificacion");
        reason.put("DATA_TYPE", "text");
        reason.put("COLUMN_TYPE", "text");
        reason.put("IS_NULLABLE", "YES");
        reason.put("COLUMN_DEFAULT", null);
        reason.put("CHARACTER_MAXIMUM_LENGTH", null);
        columns.add(reason);

        InvocationHandler connectionHandler = (proxy, method, args) -> {
            if ("prepareStatement".equals(method.getName())) {
                String sql = String.valueOf(args[0]);
                List<Map<String, Object>> rows = sql.contains("TABLE_CONSTRAINTS")
                        ? List.of() : columns;
                return preparedStatement(rows);
            }
            if ("close".equals(method.getName())) return null;
            if ("isClosed".equals(method.getName())) return false;
            return defaultValue(method.getReturnType());
        };
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class}, connectionHandler);
    }

    private static PreparedStatement preparedStatement(List<Map<String, Object>> rows) {
        InvocationHandler handler = (proxy, method, args) -> {
            if ("executeQuery".equals(method.getName())) {
                return resultSet(rows);
            }
            if ("close".equals(method.getName())) return null;
            return defaultValue(method.getReturnType());
        };
        return (PreparedStatement) Proxy.newProxyInstance(
                PreparedStatement.class.getClassLoader(),
                new Class<?>[]{PreparedStatement.class}, handler);
    }

    private static ResultSet resultSet(List<Map<String, Object>> rows) {
        int[] index = {-1};
        InvocationHandler handler = (proxy, method, args) -> {
            if ("next".equals(method.getName())) return ++index[0] < rows.size();
            if ("getString".equals(method.getName())
                    || "getObject".equals(method.getName())
                    || "getLong".equals(method.getName())) {
                Object key = args[0];
                Object value;
                if (key instanceof Integer) {
                    int i = (Integer) key;
                    value = rows.get(index[0]).values().toArray()[i - 1];
                } else {
                    value = rows.get(index[0]).get(String.valueOf(key));
                }
                if ("getLong".equals(method.getName())) {
                    return value == null ? 0L : ((Number) value).longValue();
                }
                return value;
            }
            if ("close".equals(method.getName())) return null;
            return defaultValue(method.getReturnType());
        };
        return (ResultSet) Proxy.newProxyInstance(
                ResultSet.class.getClassLoader(), new Class<?>[]{ResultSet.class}, handler);
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive() || type == void.class) return null;
        if (type == boolean.class) return false;
        if (type == byte.class) return (byte) 0;
        if (type == short.class) return (short) 0;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0F;
        if (type == double.class) return 0D;
        if (type == char.class) return '\0';
        return null;
    }
}
