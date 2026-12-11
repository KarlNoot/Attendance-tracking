package com.mycompany.control_asistencia.utils;

import com.mycompany.control_asistencia.entities.RolUsuario;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Credenciales ficticias de demostracion.
 *
 * <p>Las contrasenas no viven en MySQL ni se guardan en texto plano: se
 * almacenan como hashes BCrypt. La identidad se resuelve por rol e
 * identificador interno, nunca solo por matricula, porque varias cuentas de
 * prueba comparten la misma matricula.</p>
 *
 * <p>Esta clase existe unicamente para la entrega academica. En un entorno
 * real las cuentas deben validarse contra el proveedor de identidad
 * correspondiente y este archivo debe eliminarse.</p>
 */
public final class CredencialesPrueba {

    /** Hash de una clave que no corresponde a ninguna cuenta. */
    private static final String HASH_FICTICIO =
            "$2a$12$3ax/s7NcuTQVQ1OzjI1aOezV4Ib71h1MufEhHiYuCFZI/jMQxXAzS";

    private static final Map<String, CuentaDemo> CUENTAS;

    static {
        Map<String, CuentaDemo> cuentas = new LinkedHashMap<>();
        registrar(cuentas, RolUsuario.MAESTRO, 1,
                "$2a$12$EGbraBaAFUpJbH9o4QGsz.cocf98bKt8A1GLLzKxCnh/Oy7zyZMle");
        registrar(cuentas, RolUsuario.MAESTRO, 2002,
                "$2a$12$jqdsB5bJGoJl7s6TzOkaOuD.mdrVF5VjC4MWROEWHpWQds8uGNZNq");
        registrar(cuentas, RolUsuario.MAESTRO, 2003,
                "$2a$12$xrk5hbnFMhOI3aCutmKLE.4yK9sGKCkXJP2jOvQYwNGGNhYhOzVYy");
        registrar(cuentas, RolUsuario.MAESTRO, 2004,
                "$2a$12$VkUhamnO2zo1oAFbTxJqO.V5r6cy5xrbiWNGVH5ShL0tUL5pUoeFy");
        registrar(cuentas, RolUsuario.ALUMNO, 218945,
                "$2a$12$wo9il619w2SARLDo94kAPO1ycJRHqes7f2hTXJY0X31qNOkOHmBuG");
        registrar(cuentas, RolUsuario.ALUMNO, 5002,
                "$2a$12$ZVX6WBoymK9eag3ha4ZSne27TEnSEGszv4E3pfkOhReW9Ab/Zzvcq");
        registrar(cuentas, RolUsuario.ALUMNO, 5003,
                "$2a$12$CtpmHiUg.CrSTx1WsH0fG.xzZ965Ql/2wEB.096rhlanAfQVsEsOq");
        registrar(cuentas, RolUsuario.ALUMNO, 5004,
                "$2a$12$snu8dtCKRucMq4NyGMIbR.oQEJTezfSNVtrUaYRnMhXwSXeI7SLc.");
        CUENTAS = Collections.unmodifiableMap(cuentas);
    }

    private CredencialesPrueba() {
    }

    private static void registrar(Map<String, CuentaDemo> cuentas,
                                  RolUsuario rol, int id, String hash) {
        cuentas.put(clave(rol, id), new CuentaDemo(rol, id, hash));
    }

    private static String clave(RolUsuario rol, int id) {
        return rol.name() + ":" + id;
    }

    /**
     * Valida la contrasena de una cuenta concreta.
     *
     * @param rol rol de la cuenta candidata
     * @param id identificador interno de la cuenta candidata
     * @param password contrasena en claro; el llamador debe limpiarla
     * @return {@code true} solo si la cuenta existe y la contrasena coincide
     */
    public static boolean validar(RolUsuario rol, int id, char[] password) {
        if (rol == null || password == null || password.length == 0) {
            return false;
        }
        CuentaDemo cuenta = CUENTAS.get(clave(rol, id));
        String hash = cuenta == null ? HASH_FICTICIO : cuenta.hash;
        try {
            // BCrypt solo ofrece su API basada en String; no se conserva la
            // referencia y la cadena queda sujeta al recolector de basura.
            boolean coincide = BCrypt.checkpw(new String(password), hash);
            return cuenta != null && coincide;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    public static boolean existeCuenta(RolUsuario rol, int id) {
        return rol != null && CUENTAS.containsKey(clave(rol, id));
    }

    /**
     * Listado de las cuentas ficticias y su clave de demostracion.
     *
     * <p>Las claves son deliberadamente publicas y solo sirven para probar la
     * aplicacion. No se obtienen de MySQL ni de ningun servicio real.</p>
     */
    public static List<String> listarCredencialesDemo() {
        List<String> lineas = new ArrayList<>();
        for (CuentaDemo cuenta : CUENTAS.values()) {
            lineas.add(cuenta.rol + " | id=" + cuenta.id
                    + " | " + passwordDemo(cuenta.rol, cuenta.id));
        }
        return Collections.unmodifiableList(lineas);
    }

    /** Patron documentado de las claves ficticias. */
    public static String passwordDemo(RolUsuario rol, int id) {
        String prefijo = rol == RolUsuario.MAESTRO ? "DemoMaestro" : "DemoAlumno";
        return prefijo + id + "!";
    }

    private static final class CuentaDemo {
        private final RolUsuario rol;
        private final int id;
        private final String hash;

        private CuentaDemo(RolUsuario rol, int id, String hash) {
            this.rol = rol;
            this.id = id;
            this.hash = hash;
        }

        @Override
        public String toString() {
            return rol + "{id=" + id + '}';
        }
    }
}
