package com.mycompany.control_asistencia.controllers;

import com.mycompany.control_asistencia.entities.RolUsuario;
import com.mycompany.control_asistencia.models.JustificacionModel;
import com.mycompany.control_asistencia.models.SesionUsuario;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/**
 * Controlador del modulo Justificar falta. La identidad y el rol siempre se
 * obtienen de la sesion autenticada, no de los controles de la vista.
 */
public class JustificacionController {

    private static final ZoneId ZONA_NEGOCIO = ZoneId.of("America/Hermosillo");
    private final JustificacionModel modelo;

    public JustificacionController() {
        this(new JustificacionModel());
    }

    public JustificacionController(JustificacionModel modelo) {
        this.modelo = modelo;
    }

    /** Alumno: su propia cuenta. Maestro: alumnos activos de sus clases. */
    public List<JustificacionModel.AlumnoOption> listarAlumnos()
            throws SQLException {
        SesionUsuario.requerirActual();
        return modelo.listarAlumnos();
    }

    /** Consulta la identidad de la cuenta ALUMNO autenticada, nunca otra cuenta. */
    public JustificacionModel.AlumnoOption buscarMiIdentidad() throws SQLException {
        SesionUsuario sesion = SesionUsuario.requerirRol(RolUsuario.ALUMNO);
        return modelo.buscarAlumno(sesion.getId());
    }

    /** Clases activas del alumno propio, o clases propias del maestro para ese alumno. */
    public List<JustificacionModel.ClaseOption> listarClasesDeAlumno(int alumnoId)
            throws SQLException {
        SesionUsuario.requerirActual();
        return modelo.listarClasesDeAlumno(alumnoId);
    }

    public List<JustificacionModel.ClaseOption> listarClasesDeMaestro()
            throws SQLException {
        SesionUsuario.requerirRol(RolUsuario.MAESTRO);
        return modelo.listarClasesDeMaestro();
    }

    public List<JustificacionModel.AlumnoOption> listarAlumnosDeClase(int claseId)
            throws SQLException {
        SesionUsuario.requerirRol(RolUsuario.MAESTRO);
        if (claseId <= 0) {
            throw new IllegalArgumentException("Selecciona una clase.");
        }
        return modelo.listarAlumnosDeClase(claseId);
    }

    /**
     * El alumno solo puede enviar en su nombre. El maestro puede registrar
     * para un alumno con inscripcion activa en una clase que le pertenece.
     */
    public boolean registrar(int alumnoId, int claseId,
                             LocalDate fecha, String motivo)
            throws SQLException {
        SesionUsuario sesion = SesionUsuario.requerirActual();
        if (alumnoId <= 0 || claseId <= 0) {
            throw new IllegalArgumentException("Selecciona un alumno y una clase.");
        }
        if (sesion.esAlumno() && alumnoId != sesion.getId()) {
            throw new IllegalArgumentException(
                    "Solo puedes enviar justificaciones propias.");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de la falta es obligatoria.");
        }
        if (fecha.isAfter(LocalDate.now(ZONA_NEGOCIO))) {
            throw new IllegalArgumentException(
                    "La fecha de la falta no puede ser futura.");
        }
        if (motivo == null || motivo.trim().length() < 5) {
            throw new IllegalArgumentException(
                    "Escribe un motivo de al menos 5 caracteres.");
        }
        return modelo.registrar(alumnoId, claseId, fecha, motivo);
    }

    /** Cada rol obtiene únicamente sus solicitudes. */
    public List<Object[]> listarJustificaciones() throws SQLException {
        SesionUsuario.requerirActual();
        return modelo.listarJustificaciones();
    }

    public boolean aprobar(int id) throws SQLException {
        SesionUsuario sesion = SesionUsuario.requerirRol(RolUsuario.MAESTRO);
        return modelo.cambiarEstado(id, "Aprobada", sesion.getId());
    }

    public boolean rechazar(int id) throws SQLException {
        SesionUsuario sesion = SesionUsuario.requerirRol(RolUsuario.MAESTRO);
        return modelo.cambiarEstado(id, "Rechazada", sesion.getId());
    }
}
