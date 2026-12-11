package com.mycompany.control_asistencia.entities;

/**
 * Roles soportados por el sistema de autenticacion.
 *
 * <p>El rol forma parte de la identidad de la cuenta: dos cuentas con la
 * misma matricula pueden pertenecer a tablas distintas (alumnos o maestros).</p>
 */
public enum RolUsuario {
    ALUMNO("Alumno"),
    MAESTRO("Maestro");

    private final String descripcion;

    RolUsuario(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
