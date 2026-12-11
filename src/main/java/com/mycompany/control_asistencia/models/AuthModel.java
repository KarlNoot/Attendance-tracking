package com.mycompany.control_asistencia.models;

import com.mycompany.control_asistencia.entities.RolUsuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Busca las cuentas asociadas a una matricula.
 *
 * <p>No consulta ni compara las columnas {@code password} de MySQL: la
 * validacion de la clave se delega en {@code CredencialesPrueba}.</p>
 */
public class AuthModel {

    private static final String SQL_ALUMNOS =
            "SELECT id, itson_id, nombre FROM alumnos WHERE TRIM(itson_id) = ?";
    private static final String SQL_MAESTROS =
            "SELECT id, itson_id, nombre FROM maestros WHERE TRIM(itson_id) = ?";

    /**
     * Devuelve todas las cuentas cuya matricula coincide, sin importar el rol.
     * Puede haber mas de una porque las matriculas no son unicas.
     */
    public List<CuentaCandidata> buscarPorMatricula(String matricula)
            throws SQLException {
        List<CuentaCandidata> candidatos = new ArrayList<>();
        if (matricula == null || matricula.isBlank()) {
            return candidatos;
        }
        String normalizada = matricula.trim();

        try (Connection con = ConexionDB.getConnection()) {
            consultar(con, SQL_ALUMNOS, normalizada, RolUsuario.ALUMNO, candidatos);
            consultar(con, SQL_MAESTROS, normalizada, RolUsuario.MAESTRO, candidatos);
        }
        return candidatos;
    }

    private void consultar(Connection con, String sql, String matricula,
                           RolUsuario rol, List<CuentaCandidata> destino)
            throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, matricula);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    destino.add(new CuentaCandidata(
                            rol,
                            rs.getInt("id"),
                            rs.getString("itson_id"),
                            rs.getString("nombre")
                    ));
                }
            }
        }
    }

    /** Cuenta encontrada por matricula; aun no esta autenticada. */
    public static final class CuentaCandidata {
        private final RolUsuario rol;
        private final int id;
        private final String matricula;
        private final String nombre;

        public CuentaCandidata(RolUsuario rol, int id,
                               String matricula, String nombre) {
            this.rol = rol;
            this.id = id;
            this.matricula = matricula == null ? "" : matricula.trim();
            this.nombre = nombre == null ? "" : nombre.trim();
        }

        public RolUsuario getRol() {
            return rol;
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
            return rol + "{id=" + id + ", matricula=" + matricula + '}';
        }
    }
}
