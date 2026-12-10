package com.crediya.exception;

/** Se lanza cuando un dato ingresado no cumple las reglas de negocio. */
public class ValidacionException extends CrediYaException {

    private static final long serialVersionUID = 1L;
    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
