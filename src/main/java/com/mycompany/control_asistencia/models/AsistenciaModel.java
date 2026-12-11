package com.mycompany.control_asistencia.models;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import com.mycompany.control_asistencia.entities.RolUsuario;

/**
 * Acceso a datos de asistencia.
 *
 * <p>Todas las escrituras verifican que la clase pertenezca al maestro y que
 * el alumno tenga una inscripcion activa. La fila de la clase se bloquea con
 * {@code SELECT ... FOR UPDATE} para serializar los registros de esa clase y,
 * ademas, se traduce cualquier violacion de unicidad de la base de datos.</p>
 */
public class AsistenciaModel {

    private static final ZoneId ZONA_ASISTENCIA = ZoneId.of("America/Hermosillo");
    /** Clase mostrada en los combos de la interfaz. */
    public static final class ClaseOption {
        private final int id;
        private final String materia;
        private final String horario;
        private final String dias;
        private final String aula;
        private final String ciclo;
        private final String maestro;

        public ClaseOption(int id, String materia, String horario, String dias,
                           String aula, String ciclo, String maestro) {
            this.id = id;
            this.materia = texto(materia);
            this.horario = texto(horario);
            this.dias = texto(dias);
            this.aula = texto(aula);
            this.ciclo = texto(ciclo);
            this.maestro = texto(maestro);
        }

        public int getId() {
            return id;
        }

        public String getMateria() {
            return materia;
        }

        public String getHorario() {
            return horario;
        }

        public String getDias() {
            return dias;
        }

        public String getAula() {
            return aula;
        }

        public String getCiclo() {
            return ciclo;
        }

        public String getMaestro() {
            return maestro;
        }

        @Override
        public String toString() {
            String extra = maestro.isEmpty() ? "" : " | " + maestro;
            return materia + " | " + dias + " | " + horario + extra;
        }
    }

    /** Alumno inscrito en una clase. */
    public static final class AlumnoOption {
        private final int id;
        private final String matricula;
        private final String nombre;

        public AlumnoOption(int id, String matricula, String nombre) {
            this.id = id;
            this.matricula = texto(matricula);
            this.nombre = texto(nombre);
        }

        public int getId() {
            return id;
        }

        public String getMatricula() {
            return matricula;
        }

        public String getNombre() {
            return nombre;
        }

        @Override
        public String toString() {
            return matricula + " - " + nombre;
        }
    }

    private static int validarMaestroSesion(int maestroId) {
        SesionUsuario sesion = SesionUsuario.requerirRol(RolUsuario.MAESTRO);
        if (sesion.getId() != maestroId) {
            throw new IllegalArgumentException(
                    "El identificador no corresponde al maestro autenticado.");
        }
        return sesion.getId();
    }

    private static int validarAlumnoSesion(int alumnoId) {
        SesionUsuario sesion = SesionUsuario.requerirRol(RolUsuario.ALUMNO);
        if (sesion.getId() != alumnoId) {
            throw new IllegalArgumentException(
                    "Solo puedes consultar tu propia informacion de asistencia.");
        }
        return sesion.getId();
    }

    public List<ClaseOption> listarClasesDeMaestro(int maestroId) throws SQLException {
        validarMaestroSesion(maestroId);
        String sql = """
            SELECT c.id, m.nombre AS materia, c.horario, c.dias_semana,
                   c.numero_aula, c.ciclo_escolar
            FROM clases c
            INNER JOIN materias m ON m.id = c.materia_id
            WHERE c.maestro_id = ?
            ORDER BY m.nombre, c.id
            """;
        List<ClaseOption> clases = new ArrayList<>();
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, maestroId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clases.add(new ClaseOption(
                            rs.getInt("id"),
                            rs.getString("materia"),
                            rs.getString("horario"),
                            rs.getString("dias_semana"),
                            rs.getString("numero_aula"),
                            rs.getString("ciclo_escolar"),
                            ""));
                }
            }
        }
        return clases;
    }

    public List<ClaseOption> listarClasesDeAlumno(int alumnoId) throws SQLException {
        validarAlumnoSesion(alumnoId);
        String sql = """
            SELECT c.id, m.nombre AS materia, c.horario, c.dias_semana,
                   c.numero_aula, c.ciclo_escolar, ma.nombre AS maestro
            FROM alumnos_clases ac
            INNER JOIN clases c ON c.id = ac.clase_id
            INNER JOIN materias m ON m.id = c.materia_id
            INNER JOIN maestros ma ON ma.id = c.maestro_id
            WHERE ac.alumno_id = ?
              AND ac.estado = 'activo'
            ORDER BY m.nombre, c.id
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
                            rs.getString("dias_semana"),
                            rs.getString("numero_aula"),
                            rs.getString("ciclo_escolar"),
                            rs.getString("maestro")));
                }
            }
        }
        return clases;
    }

    public List<AlumnoOption> listarAlumnosDeClase(int claseId, int maestroId)
            throws SQLException {
        validarMaestroSesion(maestroId);
        String sql = """
            SELECT a.id, a.itson_id, a.nombre
            FROM alumnos_clases ac
            INNER JOIN alumnos a ON a.id = ac.alumno_id
            WHERE ac.clase_id = ?
              AND ac.estado = 'activo'
            ORDER BY a.nombre
            """;
        List<AlumnoOption> alumnos = new ArrayList<>();
        try (Connection con = ConexionDB.getConnection()) {
            verificarClaseDelMaestro(con, claseId, maestroId, false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, claseId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        alumnos.add(new AlumnoOption(
                                rs.getInt("id"),
                                rs.getString("itson_id"),
                                rs.getString("nombre")));
                    }
                }
            }
        }
        return alumnos;
    }

    private static void verificarClaseDelMaestro(Connection con, int claseId,
                                                 int maestroId, boolean bloquear)
            throws SQLException {
        if (maestroId <= 0) {
            throw new SQLException("No se pudo identificar al maestro de la sesion.");
        }
        String sql = "SELECT id FROM clases WHERE id = ? AND maestro_id = ?"
                + (bloquear ? " FOR UPDATE" : "");
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, claseId);
            ps.setInt(2, maestroId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException(
                            "La clase seleccionada no existe o no pertenece al "
                            + "maestro de la sesion.");
                }
            }
        }
    }

    private static void verificarInscripcionActiva(Connection con, int claseId,
                                                   int alumnoId) throws SQLException {
        String sql = """
            SELECT 1 FROM alumnos_clases
            WHERE clase_id = ? AND alumno_id = ? AND estado = 'activo'
            LIMIT 1
            """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, claseId);
            ps.setInt(2, alumnoId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException(
                            "El alumno no esta inscrito activamente en la clase.");
                }
            }
        }
    }

    /** Fila de asistencia mostrada en la tabla de la interfaz. */
    public static final class AsistenciaOption {
        private final int id;
        private final String matricula;
        private final String alumno;
        private final LocalDate fecha;
        private final LocalTime entrada;
        private final LocalTime salida;
        private final String estatus;
        private final String motivo;

        public AsistenciaOption(int id, String matricula, String alumno,
                                LocalDate fecha, LocalTime entrada,
                                LocalTime salida, String estatus, String motivo) {
            this.id = id;
            this.matricula = texto(matricula);
            this.alumno = texto(alumno);
            this.fecha = fecha;
            this.entrada = entrada;
            this.salida = salida;
            this.estatus = texto(estatus);
            this.motivo = texto(motivo);
        }

        public int getId() {
            return id;
        }

        public String getMatricula() {
            return matricula;
        }

        public String getAlumno() {
            return alumno;
        }

        public LocalDate getFecha() {
            return fecha;
        }

        public LocalTime getEntrada() {
            return entrada;
        }

        public LocalTime getSalida() {
            return salida;
        }

        public String getEstatus() {
            return estatus;
        }

        public String getMotivo() {
            return motivo;
        }
    }

    public List<AsistenciaOption> listarAsistenciasDeClase(
            int claseId, int maestroId, LocalDate fecha) throws SQLException {
        validarMaestroSesion(maestroId);
        Objects.requireNonNull(fecha, "La fecha es obligatoria.");
        String sql = """
            SELECT s.id, a.itson_id, a.nombre AS alumno, s.fecha,
                   s.hora_entrada, s.hora_salida, s.estatus,
                   s.motivo_justificacion
            FROM asistencias s
            INNER JOIN alumnos a ON a.id = s.alumno_id
            WHERE s.clase_id = ? AND s.fecha = ?
            ORDER BY a.nombre
            """;
        List<AsistenciaOption> filas = new ArrayList<>();
        try (Connection con = ConexionDB.getConnection()) {
            verificarClaseDelMaestro(con, claseId, maestroId, false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, claseId);
                ps.setDate(2, java.sql.Date.valueOf(fecha));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        filas.add(mapear(rs));
                    }
                }
            }
        }
        return filas;
    }

    public List<AsistenciaOption> listarAsistenciasDeAlumno(
            int claseId, int alumnoId) throws SQLException {
        validarAlumnoSesion(alumnoId);
        String sql = """
            SELECT s.id, a.itson_id, a.nombre AS alumno, s.fecha,
                   s.hora_entrada, s.hora_salida, s.estatus,
                   s.motivo_justificacion
            FROM asistencias s
            INNER JOIN alumnos a ON a.id = s.alumno_id
            WHERE s.clase_id = ? AND s.alumno_id = ?
            ORDER BY s.fecha DESC, s.hora_entrada DESC
            LIMIT 200
            """;
        List<AsistenciaOption> filas = new ArrayList<>();
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, claseId);
            ps.setInt(2, alumnoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    filas.add(mapear(rs));
                }
            }
        }
        return filas;
    }

    private static AsistenciaOption mapear(ResultSet rs) throws SQLException {
        java.sql.Date fecha = rs.getDate("fecha");
        return new AsistenciaOption(
                rs.getInt("id"),
                rs.getString("itson_id"),
                rs.getString("alumno"),
                fecha == null ? null : fecha.toLocalDate(),
                hora(rs, "hora_entrada"),
                hora(rs, "hora_salida"),
                rs.getString("estatus"),
                rs.getString("motivo_justificacion"));
    }

    public void registrarEntrada(int claseId, int alumnoId, int maestroId,
                                 LocalDate fecha) throws SQLException {
        validarMaestroSesion(maestroId);
        validarFecha(fecha);
        try (Connection con = ConexionDB.getConnection()) {
            boolean autoCommit = con.getAutoCommit();
            con.setAutoCommit(false);
            try {
                verificarClaseDelMaestro(con, claseId, maestroId, true);
                verificarInscripcionActiva(con, claseId, alumnoId);
                List<RegistroAsistencia> registros =
                        buscarRegistrosDelDia(con, claseId, alumnoId, fecha, true);
                if (!registros.isEmpty()) {
                    throw new SQLException(
                            "Ya existe un registro de asistencia para ese alumno "
                            + "en esa clase y fecha. No se puede duplicar la entrada.");
                }
                insertarEntrada(con, claseId, alumnoId, fecha);
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw traducirDuplicado(ex);
            } catch (RuntimeException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(autoCommit);
            }
        }
    }

    public void registrarSalida(int claseId, int alumnoId, int maestroId,
                                LocalDate fecha) throws SQLException {
        validarMaestroSesion(maestroId);
        validarFecha(fecha);
        try (Connection con = ConexionDB.getConnection()) {
            boolean autoCommit = con.getAutoCommit();
            con.setAutoCommit(false);
            try {
                verificarClaseDelMaestro(con, claseId, maestroId, true);
                verificarInscripcionActiva(con, claseId, alumnoId);
                List<RegistroAsistencia> registros =
                        buscarRegistrosDelDia(con, claseId, alumnoId, fecha, true);

                if (registros.isEmpty()) {
                    throw new SQLException(
                            "No existe una entrada registrada para ese alumno "
                            + "en esa clase y fecha.");
                }
                if (registros.size() > 1) {
                    throw new SQLException(
                            "Existen varios registros de asistencia para ese "
                            + "alumno y fecha. Corrija los datos antes de continuar.");
                }

                RegistroAsistencia registro = registros.get(0);
                if (registro.entrada == null) {
                    throw new SQLException(
                            "No se puede registrar la salida sin una entrada previa.");
                }
                if (registro.salida != null) {
                    throw new SQLException(
                            "La salida de ese alumno ya fue registrada.");
                }

                String sql = """
                    UPDATE asistencias
                    SET hora_salida = ?
                    WHERE id = ? AND hora_salida IS NULL
                    """;
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setObject(1, horaActualHermosillo());
                    ps.setInt(2, registro.id);
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo registrar la salida; actualice la "
                                + "tabla e intente de nuevo.");
                    }
                }
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } catch (RuntimeException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(autoCommit);
            }
        }
    }

    private static List<RegistroAsistencia> buscarRegistrosDelDia(
            Connection con, int claseId, int alumnoId, LocalDate fecha,
            boolean bloquear) throws SQLException {
        String sql = """
            SELECT id, hora_entrada, hora_salida
            FROM asistencias
            WHERE clase_id = ? AND alumno_id = ? AND fecha = ?
            """
                + (bloquear ? " FOR UPDATE" : "");
        List<RegistroAsistencia> registros = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, claseId);
            ps.setInt(2, alumnoId);
            ps.setDate(3, java.sql.Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    registros.add(new RegistroAsistencia(
                            rs.getInt("id"),
                            hora(rs, "hora_entrada"),
                            hora(rs, "hora_salida")));
                }
            }
        }
        return registros;
    }

    private static void validarFecha(LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha es obligatoria.");
        }
    }

    private static final class RegistroAsistencia {
        private final int id;
        private final LocalTime entrada;
        private final LocalTime salida;

        private RegistroAsistencia(int id, LocalTime entrada, LocalTime salida) {
            this.id = id;
            this.entrada = entrada;
            this.salida = salida;
        }
    }

    private void insertarEntrada(Connection con, int claseId, int alumnoId,
                                 LocalDate fecha) throws SQLException {
        String estatus = determinarEstatusParaInsertar(con);
        String sql = estatus == null
                ? "INSERT INTO asistencias "
                + "(clase_id, alumno_id, fecha, hora_entrada) "
                + "VALUES (?, ?, ?, ?)"
                : "INSERT INTO asistencias "
                + "(clase_id, alumno_id, fecha, hora_entrada, estatus) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, claseId);
            ps.setInt(2, alumnoId);
            ps.setDate(3, java.sql.Date.valueOf(fecha));
            ps.setObject(4, horaActualHermosillo());
            if (estatus != null) {
                ps.setString(5, estatus);
            }
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se pudo registrar la entrada.");
            }
        }
    }

    /**
     * Resuelve el estado de presencia usando el dominio real de la columna.
     * Los estados personalizados deben indicarse mediante la configuracion
     * externa asistencias.estatusEntrada; nunca se inventan valores ENUM.
     */
    private String determinarEstatusParaInsertar(Connection con) throws SQLException {
        return AsistenciaEstatusSchema.resolverPresencia(con);
    }

    private static SQLException traducirDuplicado(SQLException ex) {
        boolean duplicado = ex.getErrorCode() == 1062
                || "23505".equals(ex.getSQLState());
        if (duplicado) {
            return new SQLException(
                    "Ya existe un registro de asistencia para ese alumno, clase "
                    + "y fecha. La base de datos impidio el duplicado.", ex);
        }
        return ex;
    }

    private static LocalTime hora(ResultSet rs, String columna) throws SQLException {
        return rs.getObject(columna, LocalTime.class);
    }

    private static LocalTime horaActualHermosillo() {
        return LocalTime.now(ZONA_ASISTENCIA).withNano(0);
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
