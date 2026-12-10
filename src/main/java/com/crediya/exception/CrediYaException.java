package com.crediya.exception;

/**
 * Excepción base del sistema. Es no comprobada para poder usarse
 * cómodamente dentro de expresiones lambda y streams.
 */
public class CrediYaException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    public CrediYaException(String mensaje) {
        super(mensaje);
    }

    public CrediYaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
