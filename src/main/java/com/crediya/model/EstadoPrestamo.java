package com.crediya.model;

import com.crediya.exception.ValidacionException;

import java.util.Arrays;

public enum EstadoPrestamo {
    PENDIENTE, PAGADO;

    public static EstadoPrestamo desdeTexto(String texto) {
        return Arrays.stream(values())
                .filter(e -> e.name().equalsIgnoreCase(texto.trim()))
                .findFirst()
                .orElseThrow(() -> new ValidacionException("Estado inválido: " + texto));
    }
}
