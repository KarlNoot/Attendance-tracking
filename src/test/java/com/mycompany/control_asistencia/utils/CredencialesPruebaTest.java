package com.mycompany.control_asistencia.utils;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mycompany.control_asistencia.entities.RolUsuario;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class CredencialesPruebaTest {

    @Test
    void aceptaLasOchoContrasenasDeDemostracion() {
        comprobar(RolUsuario.MAESTRO, 1);
        comprobar(RolUsuario.MAESTRO, 2002);
        comprobar(RolUsuario.MAESTRO, 2003);
        comprobar(RolUsuario.MAESTRO, 2004);
        comprobar(RolUsuario.ALUMNO, 218945);
        comprobar(RolUsuario.ALUMNO, 5002);
        comprobar(RolUsuario.ALUMNO, 5003);
        comprobar(RolUsuario.ALUMNO, 5004);
    }

    @Test
    void rechazaContrasenaIncorrecta() {
        char[] incorrecta = "NoEsLaClaveCorrecta".toCharArray();
        assertFalse(CredencialesPrueba.validar(
                RolUsuario.ALUMNO, 218945, incorrecta));
        Arrays.fill(incorrecta, '\0');
    }

    @Test
    void rechazaCuentaInexistenteAunqueLaClaveTengaFormatoValido() {
        char[] clave = "DemoAlumno999999!".toCharArray();
        assertFalse(CredencialesPrueba.validar(RolUsuario.ALUMNO, 999999, clave));
        Arrays.fill(clave, '\0');
    }

    private void comprobar(RolUsuario rol, int id) {
        char[] password = CredencialesPrueba.passwordDemo(rol, id).toCharArray();
        assertTrue(CredencialesPrueba.existeCuenta(rol, id));
        assertTrue(CredencialesPrueba.validar(rol, id, password),
                "La clave de demostracion debe ser valida para " + rol + " id=" + id);
        Arrays.fill(password, '\0');
    }
}
