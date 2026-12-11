package com.mycompany.control_asistencia.controllers;

/**
 * Error controlado del proceso de autenticacion.
 */
public class AuthException extends Exception {

    public AuthException(String mensaje) {
        super(mensaje);
    }

    public AuthException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
