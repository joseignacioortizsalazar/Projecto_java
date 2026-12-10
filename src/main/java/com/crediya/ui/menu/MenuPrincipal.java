package com.crediya.ui.menu;

import com.crediya.ui.Consola;

import java.util.List;

public class MenuPrincipal extends Menu {

    private final String estadoPersistencia;

    public MenuPrincipal(Consola consola, String estadoPersistencia, List<Menu> submenus) {
        super(consola);
        this.estadoPersistencia = estadoPersistencia;
        submenus.forEach(m -> opcion(m.titulo().replace("MÓDULO DE ", "Módulo de ").split("  \\(")[0], m::ejecutar));
    }

    @Override
    public String titulo() {
        return "CREDIYA S.A.S. · Gestión de préstamos y cobros   [" + estadoPersistencia + "]";
    }

    @Override
    protected String textoSalida() {
        return "Salir";
    }
}
