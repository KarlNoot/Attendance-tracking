package com.mycompany.control_asistencia.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mycompany.control_asistencia.entities.RolUsuario;
import com.mycompany.control_asistencia.models.AuthModel;
import com.mycompany.control_asistencia.models.SesionUsuario;
import com.mycompany.control_asistencia.utils.CredencialesPrueba;
import java.sql.SQLException;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class AuthControllerTest {

    @AfterEach
    void limpiarSesion() {
        SesionUsuario.cerrar();
    }

    @Test
    void iniciaSesionComoAlumnoSinConsultarMysqlReal() throws Exception {
        AuthModel modelo = new ModeloAuthFalso(new AuthModel.CuentaCandidata(
                RolUsuario.ALUMNO, 218945, "A001", "Alumno de prueba"));
        AuthController controller = new AuthController(modelo);
        char[] clave = CredencialesPrueba.passwordDemo(
                RolUsuario.ALUMNO, 218945).toCharArray();

        SesionUsuario sesion = controller.autenticar("A001", clave);

        assertEquals(RolUsuario.ALUMNO, sesion.getRol());
        assertEquals(218945, sesion.getId());
        assertEquals("A001", sesion.getMatricula());
        assertTrue(SesionUsuario.haySesion());
    }

    @Test
    void iniciaSesionComoMaestroSinConsultarMysqlReal() throws Exception {
        AuthModel modelo = new ModeloAuthFalso(new AuthModel.CuentaCandidata(
                RolUsuario.MAESTRO, 1, "M001", "Maestro de prueba"));
        AuthController controller = new AuthController(modelo);
        char[] clave = CredencialesPrueba.passwordDemo(
                RolUsuario.MAESTRO, 1).toCharArray();

        SesionUsuario sesion = controller.autenticar("M001", clave);

        assertEquals(RolUsuario.MAESTRO, sesion.getRol());
        assertEquals(1, sesion.getId());
        assertEquals("M001", sesion.getMatricula());
        assertTrue(SesionUsuario.haySesion());
    }

    @Test
    void rechazaClaveIncorrectaYNoDejaSesionAbierta() {
        AuthModel modelo = new ModeloAuthFalso(new AuthModel.CuentaCandidata(
                RolUsuario.ALUMNO, 218945, "A001", "Alumno de prueba"));
        AuthController controller = new AuthController(modelo);

        assertThrows(AuthException.class,
                () -> controller.autenticar("A001", "incorrecta".toCharArray()));
        assertFalse(SesionUsuario.haySesion());
    }

    @Test
    void rechazaMatriculaSinCandidatos() {
        AuthController controller = new AuthController(new ModeloAuthFalso());

        assertThrows(AuthException.class,
                () -> controller.autenticar("NO-EXISTE", "cualquier-clave".toCharArray()));
        assertFalse(SesionUsuario.haySesion());
    }

    private static final class ModeloAuthFalso extends AuthModel {
        private final List<CuentaCandidata> candidatos;

        ModeloAuthFalso(CuentaCandidata... candidatos) {
            this.candidatos = List.of(candidatos);
        }

        @Override
        public List<CuentaCandidata> buscarPorMatricula(String matricula)
                throws SQLException {
            return candidatos;
        }
    }
}
