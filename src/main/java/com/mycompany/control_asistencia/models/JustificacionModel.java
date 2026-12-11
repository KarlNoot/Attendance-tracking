package com.mycompany.control_asistencia.models;

import com.mycompany.control_asistencia.entities.RolUsuario;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos del modulo de justificaciones.
 *
 * <p>Las consultas y escrituras comprueban tambien la sesion activa. Las
 * restricciones de la interfaz/controlador no son la unica barrera: llamar
 * directamente a este modelo no permite consultar identidades ajenas ni
 * operar sobre clases de otro maestro.</p>
 */
public class JustificacionModel {

    public List<AlumnoOption> listarAlumnos() throws SQLException {
        SesionUsuario sesion = SesionUsuario.requerirRol(
                RolUsuario.ALUMNO, RolUsuario.MAESTRO);
        if (sesion.esAlumno()) {
            AlumnoOption propio = buscarAlumnoInterno(sesion.getId());
            return propio == null ? List.of() : List.of(propio);
        }

        String sql = """
            SELECT DISTINCT a.id, a.itson_id, a.nombre
            FROM alumnos a
            INNER JOIN alumnos_clases ac ON ac.alumno_id = a.id
            INNER JOIN clases c ON c.id = ac.clase_id
            WHERE c.maestro_id = ?
              AND ac.estado = 'activo'
            ORDER BY a.nombre
            """;
        List<AlumnoOption> alumnos = new ArrayList<>();
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, sesion.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    alumnos.add(new AlumnoOption(
                            rs.getInt("id"), rs.getString("itson_id"),
                            rs.getString("nombre")));
                }
            }
        }
        return alumnos;
    }

    /** Busca exclusivamente al alumno autenticado. */
    public AlumnoOption buscarAlumno(int alumnoId) throws SQLException {
        SesionUsuario sesion = SesionUsuario.requerirRol(RolUsuario.ALUMNO);
        if (alumnoId != sesion.getId()) {
            throw new IllegalArgumentException(
                    "Solo puedes consultar tu propia identidad.");
        }
        return buscarAlumnoInterno(sesion.getId());
    }

    private AlumnoOption buscarAlumnoInterno(int alumnoId) throws SQLException {
        String sql = "SELECT id, itson_id, nombre FROM alumnos WHERE id = ?";
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, alumnoId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new AlumnoOption(rs.getInt("id"),
                            rs.getString("itson_id"), rs.getString("nombre"));
                }
            }
        }
        return null;
    }

    /**
     * Alumno: solo sus propias clases activas. Maestro: solo las clases
     * propias en las que el alumno indicado tiene una inscripcion activa.
     */
    public List<ClaseOption> listarClasesDeAlumno(int alumnoId) throws SQLException {
        SesionUsuario sesion = SesionUsuario.requerirRol(
                RolUsuario.ALUMNO, RolUsuario.MAESTRO);
        if (sesion.esAlumno() && alumnoId != sesion.getId()) {
            throw new IllegalArgumentException(
                    "Solo puedes consultar tus propias clases.");
        }
        String sql = """
            SELECT c.id, m.nombre AS materia, c.horario, c.dias_semana
            FROM alumnos_clases ac
            INNER JOIN clases c ON c.id = ac.clase_id
            INNER JOIN materias m ON m.id = c.materia_id
            WHERE ac.alumno_id = ?
              AND ac.estado = 'activo'
              AND (? = 0 OR c.maestro_id = ?)
            ORDER BY m.nombre, c.id
            """;
        List<ClaseOption> clases = new ArrayList<>();
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, alumnoId);
            ps.setInt(2, sesion.esMaestro() ? sesion.getId() : 0);
            ps.setInt(3, sesion.esMaestro() ? sesion.getId() : 0);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clases.add(new ClaseOption(rs.getInt("id"),
                            rs.getString("materia"), rs.getString("horario"),
                            rs.getString("dias_semana")));
                }
            }
        }
        return clases;
    }

    /** Clases propias del maestro; se usa para el flujo de registro en nombre de alumno. */
    public List<ClaseOption> listarClasesDeMaestro() throws SQLException {
        SesionUsuario sesion = SesionUsuario.requerirRol(RolUsuario.MAESTRO);
        String sql = """
            SELECT c.id, m.nombre AS materia, c.horario, c.dias_semana
            FROM clases c
            INNER JOIN materias m ON m.id = c.materia_id
            WHERE c.maestro_id = ?
            ORDER BY m.nombre, c.id
            """;
        List<ClaseOption> clases = new ArrayList<>();
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, sesion.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clases.add(new ClaseOption(rs.getInt("id"),
                            rs.getString("materia"), rs.getString("horario"),
                            rs.getString("dias_semana")));
                }
            }
        }
        return clases;
    }

    /** Alumnos activos de una clase que pertenece al maestro autenticado. */
    public List<AlumnoOption> listarAlumnosDeClase(int claseId) throws SQLException {
        SesionUsuario sesion = SesionUsuario.requerirRol(RolUsuario.MAESTRO);
        String sql = """
            SELECT a.id, a.itson_id, a.nombre
            FROM alumnos_clases ac
            INNER JOIN alumnos a ON a.id = ac.alumno_id
            INNER JOIN clases c ON c.id = ac.clase_id
            WHERE ac.clase_id = ?
              AND c.maestro_id = ?
              AND ac.estado = 'activo'
            ORDER BY a.nombre
            """;
        List<AlumnoOption> alumnos = new ArrayList<>();
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, claseId);
            ps.setInt(2, sesion.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    alumnos.add(new AlumnoOption(rs.getInt("id"),
                            rs.getString("itson_id"), rs.getString("nombre")));
                }
            }
        }
        return alumnos;
    }

    /**
     * Registra una solicitud del alumno autenticado o del maestro autenticado
     * para un alumno con inscripcion activa en una clase suya.
     */
    public boolean registrar(int alumnoId, int claseId,
                             java.time.LocalDate fechaFalta, String motivo)
            throws SQLException {
        SesionUsuario sesion = SesionUsuario.requerirRol(
                RolUsuario.ALUMNO, RolUsuario.MAESTRO);
        if (alumnoId <= 0 || claseId <= 0 || fechaFalta == null) {
            throw new IllegalArgumentException("Alumno, clase y fecha son obligatorios.");
        }
        if (sesion.esAlumno() && alumnoId != sesion.getId()) {
            throw new IllegalArgumentException(
                    "Solo puedes enviar justificaciones propias.");
        }
        if (motivo == null || motivo.trim().length() < 5) {
            throw new IllegalArgumentException(
                    "Escribe un motivo de al menos 5 caracteres.");
        }

        String validarInscripcion = """
            SELECT 1
            FROM alumnos_clases ac
            INNER JOIN clases c ON c.id = ac.clase_id
            WHERE ac.alumno_id = ?
              AND ac.clase_id = ?
              AND ac.estado = 'activo'
              AND (? = 0 OR c.maestro_id = ?)
            FOR UPDATE
            """;
        String buscarDuplicado = """
            SELECT id
            FROM justificaciones
            WHERE alumno_id = ? AND clase_id = ? AND fecha_falta = ?
            FOR UPDATE
            """;
        String insertar = """
            INSERT INTO justificaciones
                (alumno_id, clase_id, fecha_falta, motivo, estado)
            VALUES (?, ?, ?, ?, 'Pendiente')
            """;

        try (Connection con = ConexionDB.getConnection()) {
            boolean autoCommit = con.getAutoCommit();
            con.setAutoCommit(false);
            try {
                try (PreparedStatement validar = con.prepareStatement(validarInscripcion)) {
                    validar.setInt(1, alumnoId);
                    validar.setInt(2, claseId);
                    validar.setInt(3, sesion.esMaestro() ? sesion.getId() : 0);
                    validar.setInt(4, sesion.esMaestro() ? sesion.getId() : 0);
                    try (ResultSet rs = validar.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                    "El alumno no tiene una inscripcion activa en una "
                                    + "clase permitida para la sesion actual.");
                        }
                    }
                }
                try (PreparedStatement validarDuplicado =
                             con.prepareStatement(buscarDuplicado)) {
                    validarDuplicado.setInt(1, alumnoId);
                    validarDuplicado.setInt(2, claseId);
                    validarDuplicado.setDate(3, Date.valueOf(fechaFalta));
                    try (ResultSet rs = validarDuplicado.executeQuery()) {
                        if (rs.next()) {
                            throw new SQLException(
                                    "Ya existe una justificacion para ese alumno, "
                                    + "clase y fecha.");
                        }
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(insertar)) {
                    ps.setInt(1, alumnoId);
                    ps.setInt(2, claseId);
                    ps.setDate(3, Date.valueOf(fechaFalta));
                    ps.setString(4, motivo.trim());
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("No se pudo registrar la justificacion.");
                    }
                }
                con.commit();
                return true;
            } catch (SQLException ex) {
                con.rollback();
                if (ex.getErrorCode() == 1062) {
                    throw new SQLException(
                            "Ya existe una justificacion para ese alumno, clase y fecha.", ex);
                }
                throw ex;
            } catch (RuntimeException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(autoCommit);
            }
        }
    }

    private static final String SELECT_JUSTIFICACIONES = """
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
        """;

    private static final String ORDEN_JUSTIFICACIONES = """
        ORDER BY
            CASE j.estado
                WHEN 'Pendiente' THEN 0
                WHEN 'Aprobada' THEN 1
                ELSE 2
            END,
            j.fecha_falta DESC,
            j.id DESC
        """;

    /** Lista filtrada exclusivamente por la identidad de la sesion. */
    public List<Object[]> listarJustificaciones() throws SQLException {
        SesionUsuario sesion = SesionUsuario.requerirRol(
                RolUsuario.ALUMNO, RolUsuario.MAESTRO);
        String sql = SELECT_JUSTIFICACIONES
                + (sesion.esMaestro()
                        ? "WHERE c.maestro_id = ?\n"
                        : "WHERE j.alumno_id = ?\n")
                + ORDEN_JUSTIFICACIONES;
        List<Object[]> filas = new ArrayList<>();
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, sesion.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    filas.add(new Object[]{
                        rs.getInt("id"), rs.getString("itson_id"),
                        rs.getString("alumno"), rs.getString("materia"),
                        rs.getDate("fecha_falta"), rs.getString("motivo"),
                        rs.getString("estado")
                    });
                }
            }
        }
        return filas;
    }

    /**
     * Cambia el estado solo para solicitudes de clases del maestro. La
     * aprobacion sincroniza una fila exacta de asistencia dentro de la misma
     * transaccion, solo cuando el esquema permite almacenar "Justificada".
     */
    public boolean cambiarEstado(int justificacionId, String nuevoEstado,
                                 int maestroId) throws SQLException {
        SesionUsuario sesion = SesionUsuario.requerirRol(RolUsuario.MAESTRO);
        if (sesion.getId() != maestroId) {
            throw new IllegalArgumentException(
                    "El identificador no corresponde al maestro de la sesion.");
        }
        if (!"Aprobada".equals(nuevoEstado) && !"Rechazada".equals(nuevoEstado)) {
            throw new IllegalArgumentException("Estado no permitido.");
        }

        String buscarPendiente = """
            SELECT j.alumno_id, j.clase_id, j.fecha_falta, j.motivo
            FROM justificaciones j
            INNER JOIN clases c ON c.id = j.clase_id
            WHERE j.id = ?
              AND j.estado = 'Pendiente'
              AND c.maestro_id = ?
            FOR UPDATE
            """;
        String actualizarEstado = """
            UPDATE justificaciones
            SET estado = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ? AND estado = 'Pendiente'
              AND EXISTS (
                  SELECT 1 FROM clases c
                  WHERE c.id = justificaciones.clase_id
                    AND c.maestro_id = ?
              )
            """;

        try (Connection con = ConexionDB.getConnection()) {
            boolean autoCommit = con.getAutoCommit();
            con.setAutoCommit(false);
            try {
                int alumnoId;
                int claseId;
                Date fecha;
                String motivo;
                try (PreparedStatement ps = con.prepareStatement(buscarPendiente)) {
                    ps.setInt(1, justificacionId);
                    ps.setInt(2, sesion.getId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                        alumnoId = rs.getInt("alumno_id");
                        claseId = rs.getInt("clase_id");
                        fecha = rs.getDate("fecha_falta");
                        motivo = rs.getString("motivo");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(actualizarEstado)) {
                    ps.setString(1, nuevoEstado);
                    ps.setInt(2, justificacionId);
                    ps.setInt(3, sesion.getId());
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "La solicitud ya no esta pendiente o no pertenece a tus clases.");
                    }
                }

                if ("Aprobada".equals(nuevoEstado)) {
                    sincronizarAsistenciaJustificada(con, alumnoId, claseId,
                            fecha.toLocalDate(), motivo);
                }
                con.commit();
                return true;
            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(autoCommit);
            }
        }
    }

    private static void sincronizarAsistenciaJustificada(
            Connection con, int alumnoId, int claseId,
            java.time.LocalDate fecha, String motivo) throws SQLException {
        AsistenciaEstatusSchema.ColumnInfo info =
                AsistenciaEstatusSchema.inspeccionar(con);
        if (info == null || info.valoresEnum.isEmpty()
                && !esTipoTexto(info.dataType)) {
            return;
        }
        String estatusJustificada = AsistenciaEstatusSchema
                .resolverJustificada(con, info);
        if (estatusJustificada == null) {
            return;
        }

        String buscar = """
            SELECT id
            FROM asistencias
            WHERE alumno_id = ? AND clase_id = ? AND fecha = ?
            FOR UPDATE
            """;
        List<Integer> ids = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(buscar)) {
            ps.setInt(1, alumnoId);
            ps.setInt(2, claseId);
            ps.setDate(3, Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("id"));
                    if (ids.size() > 1) {
                        throw new SQLException(
                                "Hay varias asistencias para la misma combinacion "
                                + "alumno-clase-fecha. Se cancelo la aprobacion para "
                                + "no modificar registros historicos ambiguos.");
                    }
                }
            }
        }
        if (ids.isEmpty()) {
            return; // No se crea una asistencia que no exista.
        }

        String sql = info.motivoJustificacionExiste
                ? "UPDATE asistencias SET estatus = ?, motivo_justificacion = ? "
                  + "WHERE id = ? AND alumno_id = ? AND clase_id = ? AND fecha = ?"
                : "UPDATE asistencias SET estatus = ? "
                  + "WHERE id = ? AND alumno_id = ? AND clase_id = ? AND fecha = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estatusJustificada);
            int i = 2;
            if (info.motivoJustificacionExiste) {
                ps.setString(i++, motivo);
            }
            ps.setInt(i++, ids.get(0));
            ps.setInt(i++, alumnoId);
            ps.setInt(i++, claseId);
            ps.setDate(i, Date.valueOf(fecha));
            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "No se pudo sincronizar la asistencia justificada exacta.");
            }
        }
    }

    private static boolean esTipoTexto(String dataType) {
        if (dataType == null) {
            return false;
        }
        return List.of("char", "varchar", "tinytext", "text", "mediumtext", "longtext")
                .contains(dataType.toLowerCase(java.util.Locale.ROOT));
    }

    public static class AlumnoOption {
        private final int id;
        private final String matricula;
        private final String nombre;

        public AlumnoOption(int id, String matricula, String nombre) {
            this.id = id;
            this.matricula = matricula == null ? "" : matricula;
            this.nombre = nombre == null ? "" : nombre;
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

    public static class ClaseOption {
        private final int id;
        private final String materia;
        private final String horario;
        private final String dias;

        public ClaseOption(int id, String materia, String horario, String dias) {
            this.id = id;
            this.materia = materia == null ? "" : materia;
            this.horario = horario == null ? "" : horario;
            this.dias = dias == null ? "" : dias;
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
