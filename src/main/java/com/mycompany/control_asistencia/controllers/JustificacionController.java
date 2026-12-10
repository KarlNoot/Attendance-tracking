package com.mycompany.control_asistencia.controllers;

import com.mycompany.control_asistencia.models.JustificacionModel;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Controlador del modulo Justificar falta.
 */
public class JustificacionController {

    private final JustificacionModel modelo;

    public JustificacionController() {
        this.modelo = new JustificacionModel();
    }

    public List<JustificacionModel.AlumnoOption> listarAlumnos()
            throws SQLException {
        return modelo.listarAlumnos();
    }

    public List<JustificacionModel.ClaseOption> listarClasesDeAlumno(int alumnoId)
            throws SQLException {
        return modelo.listarClasesDeAlumno(alumnoId);
    }

    public boolean registrar(int alumnoId, int claseId,
                             LocalDate fecha, String motivo)
            throws SQLException {

        if (alumnoId <= 0 || claseId <= 0) {
            throw new IllegalArgumentException("Selecciona un alumno y una clase.");
        }

        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de la falta es obligatoria.");
        }

        if (fecha.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de la falta no puede ser futura.");
        }

        if (motivo == null || motivo.trim().length() < 5) {
            throw new IllegalArgumentException(
                    "Escribe un motivo de al menos 5 caracteres."
            );
        }

        return modelo.registrar(alumnoId, claseId, fecha, motivo);
    }

    public List<Object[]> listarJustificaciones() throws SQLException {
        return modelo.listarJustificaciones();
    }

    public boolean aprobar(int id) throws SQLException {
        return modelo.cambiarEstado(id, "Aprobada");
    }

    public boolean rechazar(int id) throws SQLException {
        return modelo.cambiarEstado(id, "Rechazada");
    }
}
