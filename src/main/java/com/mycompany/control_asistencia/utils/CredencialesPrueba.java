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
        // Los hashes se generan a partir de las claves de demostracion
        // documentadas. Asi se evita que un hash copiado no corresponda
        // con la contrasena que el usuario intenta utilizar.
        registrar(cuentas, RolUsuario.MAESTRO, 1);
        registrar(cuentas, RolUsuario.MAESTRO, 2002);
        registrar(cuentas, RolUsuario.MAESTRO, 2003);
        registrar(cuentas, RolUsuario.MAESTRO, 2004);
        registrar(cuentas, RolUsuario.ALUMNO, 218945);
        registrar(cuentas, RolUsuario.ALUMNO, 5002);
        registrar(cuentas, RolUsuario.ALUMNO, 5003);
        registrar(cuentas, RolUsuario.ALUMNO, 5004);
        CUENTAS = Collections.unmodifiableMap(cuentas);
    }

    private CredencialesPrueba() {
    }

    private static void registrar(Map<String, CuentaDemo> cuentas,
                                  RolUsuario rol, int id) {
        String password = passwordDemo(rol, id);
        String hash = BCrypt.hashpw(password, BCrypt.gensalt(12));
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
        if (rol == null || id <= 0) {
            throw new IllegalArgumentException("Rol e identificador validos son obligatorios.");
        }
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
