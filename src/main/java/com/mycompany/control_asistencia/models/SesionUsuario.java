package com.mycompany.control_asistencia.models;

import com.mycompany.control_asistencia.entities.RolUsuario;
import java.util.Objects;

/**
 * Sesion autenticada en memoria.
 *
 * <p>Nunca almacena la contrasena ni su hash. La identidad se compone de rol e
 * identificador interno de la tabla correspondiente, porque las matriculas
 * pueden estar duplicadas.</p>
 */
public final class SesionUsuario {

    private static volatile SesionUsuario actual;

    private final RolUsuario rol;
    private final int id;
    private final String matricula;
    private final String nombre;

    public SesionUsuario(RolUsuario rol, int id, String matricula, String nombre) {
        if (rol == null) {
            throw new IllegalArgumentException("El rol es obligatorio.");
        }
        if (id <= 0) {
            throw new IllegalArgumentException("El identificador interno debe ser positivo.");
        }
        this.rol = rol;
        this.id = id;
        this.matricula = matricula == null ? "" : matricula.trim();
        this.nombre = nombre == null ? "" : nombre.trim();
    }

    public static void iniciar(SesionUsuario sesion) {
        if (sesion == null) {
            throw new IllegalArgumentException("La sesion es obligatoria.");
        }
        actual = sesion;
    }

    public static void cerrar() {
        actual = null;
    }

    public static boolean haySesion() {
        return actual != null;
    }

    public static SesionUsuario getActual() {
        return actual;
    }

    public static SesionUsuario requerirActual() {
        SesionUsuario sesion = actual;
        if (sesion == null) {
            throw new IllegalStateException("No hay una sesion activa.");
        }
        return sesion;
    }

    public static SesionUsuario requerirRol(RolUsuario... roles) {
        SesionUsuario sesion = requerirActual();
        if (roles != null) {
            for (RolUsuario rol : roles) {
                if (sesion.rol == rol) {
                    return sesion;
                }
            }
        }
        throw new IllegalStateException(
                "La cuenta actual no tiene permiso para realizar esta accion.");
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

    public boolean esMaestro() {
        return rol == RolUsuario.MAESTRO;
    }

    public boolean esAlumno() {
        return rol == RolUsuario.ALUMNO;
    }

    @Override
    public String toString() {
        return rol + "{id=" + id + ", matricula=" + matricula
                + ", nombre=" + nombre + '}';
    }

    @Override
    public int hashCode() {
        return Objects.hash(rol, id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof SesionUsuario)) {
            return false;
        }
        SesionUsuario otro = (SesionUsuario) obj;
        return id == otro.id && rol == otro.rol;
    }
}
