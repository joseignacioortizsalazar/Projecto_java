package com.crediya.util;

import com.crediya.exception.ValidacionException;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/** Reglas de validación reutilizadas por los servicios. */
public final class Validador {

    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern DOCUMENTO = Pattern.compile("^\\d{5,15}$");
    private static final Pattern TELEFONO = Pattern.compile("^\\+?\\d{7,15}$");

    private Validador() {
    }

    public static String texto(String valor, String campo, int maximo) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("El campo '" + campo + "' es obligatorio.");
        }
        String limpio = valor.trim();
        if (limpio.length() > maximo) {
            throw new ValidacionException("El campo '" + campo + "' admite máximo " + maximo + " caracteres.");
        }
        if (limpio.contains(";")) {
            throw new ValidacionException("El campo '" + campo + "' no puede contener ';'.");
        }
        return limpio;
    }

    public static String correo(String valor) {
        String c = texto(valor, "correo", 80).toLowerCase();
        if (!CORREO.matcher(c).matches()) {
            throw new ValidacionException("Correo inválido: " + valor);
        }
        return c;
    }

    public static String documento(String valor) {
        String d = texto(valor, "documento", 30);
        if (!DOCUMENTO.matcher(d).matches()) {
            throw new ValidacionException("El documento debe tener entre 5 y 15 dígitos.");
        }
        return d;
    }

    public static String telefono(String valor) {
        String t = texto(valor, "teléfono", 20).replace(" ", "");
        if (!TELEFONO.matcher(t).matches()) {
            throw new ValidacionException("Teléfono inválido (7 a 15 dígitos).");
        }
        return t;
    }

    public static BigDecimal positivo(BigDecimal valor, String campo) {
        if (valor == null || valor.signum() <= 0) {
            throw new ValidacionException("El campo '" + campo + "' debe ser mayor que cero.");
        }
        return valor;
    }

    public static BigDecimal rango(BigDecimal valor, String campo, double min, double max) {
        if (valor == null || valor.doubleValue() < min || valor.doubleValue() > max) {
            throw new ValidacionException("El campo '" + campo + "' debe estar entre " + min + " y " + max + ".");
        }
        return valor;
    }

    public static int rango(int valor, String campo, int min, int max) {
        if (valor < min || valor > max) {
            throw new ValidacionException("El campo '" + campo + "' debe estar entre " + min + " y " + max + ".");
        }
        return valor;
    }
}
