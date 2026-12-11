package com.mycompany.control_asistencia.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mycompany.control_asistencia.entities.RolUsuario;
import com.mycompany.control_asistencia.models.AsistenciaModel;
import com.mycompany.control_asistencia.models.SesionUsuario;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class AsistenciaControllerSecurityTest {

    @AfterEach
    void cerrarSesion() {
        SesionUsuario.cerrar();
    }

    @Test
    void alumnoNoPuedeRegistrarEntradaNiSalidaComoMaestro() {
        SesionUsuario.iniciar(new SesionUsuario(
                RolUsuario.ALUMNO, 10, "A10", "Alumno 10"));
        ModeloEspia modelo = new ModeloEspia();
        AsistenciaController controller = new AsistenciaController(modelo);

        assertThrows(IllegalStateException.class,
                () -> controller.registrarEntrada(20, 10, LocalDate.now()));
        assertThrows(IllegalStateException.class,
                () -> controller.registrarSalida(20, 10, LocalDate.now()));
        assertEquals(0, modelo.operaciones);
    }

    @Test
    void alumnoTampocoPuedeInvocarDirectamenteElModeloDeAsistencia() {
        SesionUsuario.iniciar(new SesionUsuario(
                RolUsuario.ALUMNO, 10, "A10", "Alumno 10"));
        AsistenciaModel modelo = new AsistenciaModel();
        assertThrows(IllegalStateException.class,
                () -> modelo.registrarEntrada(20, 10, 20, LocalDate.now()));
        assertThrows(IllegalStateException.class,
                () -> modelo.registrarSalida(20, 10, 20, LocalDate.now()));
        assertThrows(IllegalStateException.class,
                () -> modelo.listarClasesDeMaestro(20));
    }

    @Test
    void cerrarSesionInvalidaLaIdentidadAnterior() {
        SesionUsuario.iniciar(new SesionUsuario(
                RolUsuario.MAESTRO, 20, "M20", "Maestro 20"));
        SesionUsuario.cerrar();
        assertThrows(IllegalStateException.class, SesionUsuario::requerirActual);
    }

    private static final class ModeloEspia extends AsistenciaModel {
        int operaciones;

        @Override
        public void registrarEntrada(int claseId, int alumnoId, int maestroId,
                                     LocalDate fecha) {
            operaciones++;
        }

        @Override
        public void registrarSalida(int claseId, int alumnoId, int maestroId,
                                    LocalDate fecha) {
            operaciones++;
        }
    }
}
