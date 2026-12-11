package com.mycompany.control_asistencia.controllers;

import com.mycompany.control_asistencia.entities.RolUsuario;
import com.mycompany.control_asistencia.models.AsistenciaModel;
import com.mycompany.control_asistencia.models.SesionUsuario;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Controlador de asistencia.
 *
 * <p>La sesion es la unica fuente de identidad: la interfaz nunca decide por
 * si misma a que maestro o alumno pertenece una operacion.</p>
 */
public class AsistenciaController {

    private final AsistenciaModel modelo;

    public AsistenciaController() {
        this(new AsistenciaModel());
    }

    public AsistenciaController(AsistenciaModel modelo) {
        this.modelo = modelo;
    }

    public List<AsistenciaModel.ClaseOption> listarClases() throws SQLException {
        SesionUsuario sesion = SesionUsuario.requerirActual();
        if (sesion.esMaestro()) {
            return modelo.listarClasesDeMaestro(sesion.getId());
        }
        return modelo.listarClasesDeAlumno(sesion.getId());
    }

    public List<AsistenciaModel.AlumnoOption> listarAlumnos(int claseId)
            throws SQLException {
        SesionUsuario sesion = SesionUsuario.requerirRol(RolUsuario.MAESTRO);
        return modelo.listarAlumnosDeClase(claseId, sesion.getId());
    }

    /**
     * Para maestros devuelve los registros de la clase en la fecha indicada.
     * Para alumnos devuelve su propio historial de la clase.
     */
    public List<AsistenciaModel.AsistenciaOption> listarAsistencias(
            int claseId, LocalDate fecha) throws SQLException {
        SesionUsuario sesion = SesionUsuario.requerirActual();
        if (sesion.esMaestro()) {
            return modelo.listarAsistenciasDeClase(
                    claseId, sesion.getId(), fecha);
        }
        return modelo.listarAsistenciasDeAlumno(claseId, sesion.getId());
    }

    public void registrarEntrada(int claseId, int alumnoId, LocalDate fecha)
            throws SQLException {
        SesionUsuario sesion = SesionUsuario.requerirRol(RolUsuario.MAESTRO);
        modelo.registrarEntrada(claseId, alumnoId, sesion.getId(), fecha);
    }

    public void registrarSalida(int claseId, int alumnoId, LocalDate fecha)
            throws SQLException {
        SesionUsuario sesion = SesionUsuario.requerirRol(RolUsuario.MAESTRO);
        modelo.registrarSalida(claseId, alumnoId, sesion.getId(), fecha);
    }

    public boolean esMaestro() {
        return SesionUsuario.requerirActual().esMaestro();
    }
}
