package com.crediya.ui.menu;

import com.crediya.exception.CrediYaException;
import com.crediya.ui.Consola;

import java.util.ArrayList;
import java.util.List;

/**
 * Menú genérico: cada opción es un texto y una acción (Runnable / lambda).
 * Captura las excepciones de negocio para que un error no cierre la aplicación.
 */
public abstract class Menu {

    private record Opcion(String texto, Runnable accion) {
    }

    protected final Consola consola;
    private final List<Opcion> opciones = new ArrayList<>();

    protected Menu(Consola consola) {
        this.consola = consola;
    }

    public abstract String titulo();

    protected final void opcion(String texto, Runnable accion) {
        opciones.add(new Opcion(texto, accion));
    }

    protected String textoSalida() {
        return "Volver al menú principal";
    }

    public void ejecutar() {
        while (true) {
            consola.titulo(titulo());
            for (int i = 0; i < opciones.size(); i++) {
                consola.printf("  %d. %s%n", i + 1, opciones.get(i).texto());
            }
            consola.printf("  0. %s%n", textoSalida());
            int eleccion = consola.leerEntero("Seleccione una opción: ", 0, opciones.size());
            if (eleccion == 0) {
                return;
            }
            try {
                opciones.get(eleccion - 1).accion().run();
            } catch (CrediYaException e) {
                consola.error(e.getMessage());
            }
        }
    }
}
