package com.crediya.exception;

/** Envuelve errores de archivos (IOException) o de base de datos (SQLException). */
public class PersistenciaException extends CrediYaException {

    private static final long serialVersionUID = 1L;
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje + (causa != null && causa.getMessage() != null ? " → " + causa.getMessage() : ""), causa);
    }
}
