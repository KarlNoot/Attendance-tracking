package com.mycompany.control_asistencia.models;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos del modulo Justificar falta.
 * Utiliza la conexion MySQL existente del proyecto.
 */
public class JustificacionModel {

    public List<AlumnoOption> listarAlumnos() throws SQLException {
        String sql = "SELECT id, itson_id, nombre FROM alumnos ORDER BY nombre";
        List<AlumnoOption> alumnos = new ArrayList<>();

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                alumnos.add(new AlumnoOption(
                        rs.getInt("id"),
                        rs.getString("itson_id"),
                        rs.getString("nombre")
                ));
            }
        }
        return alumnos;
    }

    public List<ClaseOption> listarClasesDeAlumno(int alumnoId) throws SQLException {
        String sql = """
            SELECT c.id, m.nombre AS materia, c.horario, c.dias_semana
            FROM alumnos_clases ac
            INNER JOIN clases c ON c.id = ac.clase_id
            INNER JOIN materias m ON m.id = c.materia_id
            WHERE ac.alumno_id = ?
              AND ac.estado = 'activo'
            ORDER BY m.nombre
            """;

        List<ClaseOption> clases = new ArrayList<>();

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, alumnoId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clases.add(new ClaseOption(
                            rs.getInt("id"),
                            rs.getString("materia"),
                            rs.getString("horario"),
                            rs.getString("dias_semana")
                    ));
                }
            }
        }
        return clases;
    }

    public boolean registrar(int alumnoId, int claseId,
                             LocalDate fechaFalta, String motivo) throws SQLException {

        String validarInscripcion = """
            SELECT COUNT(*)
            FROM alumnos_clases
            WHERE alumno_id = ?
              AND clase_id = ?
              AND estado = 'activo'
            """;

        String insertar = """
            INSERT INTO justificaciones
                (alumno_id, clase_id, fecha_falta, motivo, estado)
            VALUES (?, ?, ?, ?, 'Pendiente')
            """;

        try (Connection con = ConexionDB.getConnection()) {
            try (PreparedStatement validar = con.prepareStatement(validarInscripcion)) {
                validar.setInt(1, alumnoId);
                validar.setInt(2, claseId);

                try (ResultSet rs = validar.executeQuery()) {
                    if (!rs.next() || rs.getInt(1) == 0) {
                        throw new SQLException(
                                "El alumno no se encuentra inscrito en la clase seleccionada."
                        );
                    }
                }
            }

            try (PreparedStatement ps = con.prepareStatement(insertar)) {
                ps.setInt(1, alumnoId);
                ps.setInt(2, claseId);
                ps.setDate(3, Date.valueOf(fechaFalta));
                ps.setString(4, motivo.trim());
                return ps.executeUpdate() == 1;
            }
        }
    }

    public List<Object[]> listarJustificaciones() throws SQLException {
        String sql = """
            SELECT j.id,
                   a.itson_id,
                   a.nombre AS alumno,
                   m.nombre AS materia,
                   j.fecha_falta,
                   j.motivo,
                   j.estado
            FROM justificaciones j
            INNER JOIN alumnos a ON a.id = j.alumno_id
            INNER JOIN clases c ON c.id = j.clase_id
            INNER JOIN materias m ON m.id = c.materia_id
            ORDER BY
                CASE j.estado
                    WHEN 'Pendiente' THEN 0
                    WHEN 'Aprobada' THEN 1
                    ELSE 2
                END,
                j.fecha_falta DESC,
                j.id DESC
            """;

        List<Object[]> filas = new ArrayList<>();

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                filas.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("itson_id"),
                    rs.getString("alumno"),
                    rs.getString("materia"),
                    rs.getDate("fecha_falta"),
                    rs.getString("motivo"),
                    rs.getString("estado")
                });
            }
        }
        return filas;
    }

    public boolean cambiarEstado(int justificacionId, String nuevoEstado)
            throws SQLException {

        if (!nuevoEstado.equals("Aprobada") && !nuevoEstado.equals("Rechazada")) {
            throw new IllegalArgumentException("Estado no permitido.");
        }

        String sql = """
            UPDATE justificaciones
            SET estado = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ? AND estado = 'Pendiente'
            """;

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setInt(2, justificacionId);
            return ps.executeUpdate() == 1;
        }
    }

    public static class AlumnoOption {
        private final int id;
        private final String matricula;
        private final String nombre;

        public AlumnoOption(int id, String matricula, String nombre) {
            this.id = id;
            this.matricula = matricula;
            this.nombre = nombre;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return matricula + " - " + nombre;
        }
    }

    public static class ClaseOption {
        private final int id;
        private final String materia;
        private final String horario;
        private final String dias;

        public ClaseOption(int id, String materia, String horario, String dias) {
            this.id = id;
            this.materia = materia;
            this.horario = horario;
            this.dias = dias;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return materia + " | " + dias + " | " + horario;
        }
    }
}
