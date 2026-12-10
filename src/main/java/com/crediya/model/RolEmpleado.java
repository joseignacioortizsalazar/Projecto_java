package com.crediya.model;

import com.crediya.exception.ValidacionException;

import java.util.Arrays;

public enum RolEmpleado {
    ASESOR, ANALISTA, COBRADOR, ADMINISTRADOR;

    public static RolEmpleado desdeTexto(String texto) {
        return Arrays.stream(values())
                .filter(r -> r.name().equalsIgnoreCase(texto.trim()))
                .findFirst()
                .orElseThrow(() -> new ValidacionException("Rol inválido: " + texto));
    }
}
