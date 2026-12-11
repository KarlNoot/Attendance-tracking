package com.mycompany.control_asistencia.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mycompany.control_asistencia.entities.RolUsuario;
import com.mycompany.control_asistencia.models.JustificacionModel;
import com.mycompany.control_asistencia.models.SesionUsuario;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class JustificacionControllerSecurityTest {

    @AfterEach
    void cerrarSesion() {
        SesionUsuario.cerrar();
    }

    @Test
    void alumnoNoPuedeRegistrarEnNombreDeOtroAlumno() {
        SesionUsuario.iniciar(new SesionUsuario(
                RolUsuario.ALUMNO, 10, "A10", "Alumno 10"));
        ModeloEspia modelo = new ModeloEspia();
        JustificacionController controller = new JustificacionController(modelo);

        assertThrows(IllegalArgumentException.class,
                () -> controller.registrar(11, 20, LocalDate.now().minusDays(1),
                        "Motivo de prueba"));
        assertEquals(0, modelo.registros);
    }

    @Test
    void alumnoNoPuedeListarAlumnosDeUnaClaseComoMaestro() {
        SesionUsuario.iniciar(new SesionUsuario(
                RolUsuario.ALUMNO, 10, "A10", "Alumno 10"));
        JustificacionController controller = new JustificacionController(new ModeloEspia());

        assertThrows(IllegalStateException.class,
                () -> controller.listarAlumnosDeClase(20));
    }

    @Test
    void alumnoNoPuedeAprobarNiRechazarSolicitudes() {
        SesionUsuario.iniciar(new SesionUsuario(
                RolUsuario.ALUMNO, 10, "A10", "Alumno 10"));
        JustificacionController controller = new JustificacionController(new ModeloEspia());

        assertThrows(IllegalStateException.class, () -> controller.aprobar(5));
        assertThrows(IllegalStateException.class, () -> controller.rechazar(5));
    }

    @Test
    void elModeloTampocoPermiteCambiarEstadoSinRolMaestro() {
        SesionUsuario.iniciar(new SesionUsuario(
                RolUsuario.ALUMNO, 10, "A10", "Alumno 10"));
        JustificacionModel modelo = new JustificacionModel();
        assertThrows(IllegalStateException.class,
                () -> modelo.cambiarEstado(5, "Aprobada", 20));
        assertThrows(IllegalStateException.class,
                () -> modelo.listarAlumnosDeClase(20));
    }

    @Test
    void noSePuedenConsultarSolicitudesSinSesion() {
        SesionUsuario.cerrar();
        JustificacionController controller = new JustificacionController(new ModeloEspia());
        assertThrows(IllegalStateException.class, controller::listarJustificaciones);
    }

    private static final class ModeloEspia extends JustificacionModel {
        int registros;

        @Override
        public boolean registrar(int alumnoId, int claseId,
                                 LocalDate fecha, String motivo) {
            registros++;
            return true;
        }
    }
}
