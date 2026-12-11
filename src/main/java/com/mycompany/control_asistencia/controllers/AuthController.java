package com.mycompany.control_asistencia.controllers;

import com.mycompany.control_asistencia.entities.RolUsuario;
import com.mycompany.control_asistencia.models.AuthModel;
import com.mycompany.control_asistencia.models.AuthModel.CuentaCandidata;
import com.mycompany.control_asistencia.models.SesionUsuario;
import com.mycompany.control_asistencia.utils.CredencialesPrueba;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Orquesta el inicio de sesion.
 *
 * <p>Una matricula puede pertenecer a varias cuentas. Por eso se obtienen
 * todas las candidatas y solo se autentica cuando exactamente una de ellas
 * valida la contrasena con su propio hash BCrypt.</p>
 */
public class AuthController {

    private static final Logger LOGGER =
            Logger.getLogger(AuthController.class.getName());

    private final AuthModel modelo;

    public AuthController() {
        this(new AuthModel());
    }

    public AuthController(AuthModel modelo) {
        this.modelo = modelo;
    }

    /**
     * Autentica una cuenta y deja la sesion iniciada.
     *
     * @return la sesion creada
     * @throws AuthException si las credenciales no son validas o son ambiguas
     * @throws SQLException si falla el acceso a la base de datos
     */
    public SesionUsuario autenticar(String matricula, char[] password)
            throws AuthException, SQLException {
        if (matricula == null || matricula.isBlank()) {
            throw new AuthException("Ingrese su matricula.");
        }
        if (password == null || password.length == 0) {
            throw new AuthException("Ingrese su contrasena.");
        }

        SesionUsuario.cerrar();
        List<CuentaCandidata> candidatos =
                modelo.buscarPorMatricula(matricula.trim());
        if (candidatos.isEmpty()) {
            // Mantiene un costo similar al de una matricula existente.
            CredencialesPrueba.validar(RolUsuario.ALUMNO, -1, password);
        }

        List<CuentaCandidata> coincidencias = new ArrayList<>();
        for (CuentaCandidata candidato : candidatos) {
            if (CredencialesPrueba.validar(
                    candidato.getRol(), candidato.getId(), password)) {
                coincidencias.add(candidato);
            }
        }

        if (coincidencias.isEmpty()) {
            LOGGER.log(Level.INFO,
                    "Intento de acceso rechazado para la matricula {0} ({1} candidatos).",
                    new Object[]{matricula.trim(), candidatos.size()});
            throw new AuthException("Matricula o contrasena incorrectas.");
        }
        if (coincidencias.size() > 1) {
            LOGGER.log(Level.WARNING,
                    "Acceso ambiguo para la matricula {0}: {1} cuentas coinciden.",
                    new Object[]{matricula.trim(), coincidencias.size()});
            throw new AuthException(
                    "No fue posible determinar una cuenta unica para esas "
                    + "credenciales. Contacte al administrador.");
        }

        CuentaCandidata cuenta = coincidencias.get(0);
        SesionUsuario sesion = new SesionUsuario(
                cuenta.getRol(),
                cuenta.getId(),
                cuenta.getMatricula(),
                cuenta.getNombre()
        );
        SesionUsuario.iniciar(sesion);
        LOGGER.log(Level.INFO, "Sesion iniciada: {0}", sesion);
        return sesion;
    }

    /** Cierra la sesion actual, si existe. */
    public void cerrarSesion() {
        SesionUsuario sesion = SesionUsuario.getActual();
        if (sesion != null) {
            LOGGER.log(Level.INFO, "Sesion cerrada: {0}", sesion);
        }
        SesionUsuario.cerrar();
    }

    /** Expone el listado de cuentas ficticias para la documentacion. */
    public List<String> listarCredencialesDemo() {
        return CredencialesPrueba.listarCredencialesDemo();
    }

    public boolean esCuentaDemo(RolUsuario rol, int id) {
        return CredencialesPrueba.existeCuenta(rol, id);
    }
}
