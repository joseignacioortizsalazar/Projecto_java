package com.crediya.ui.menu;

import com.crediya.model.Cliente;
import com.crediya.model.Prestamo;
import com.crediya.service.ClienteService;
import com.crediya.service.PrestamoService;
import com.crediya.ui.Consola;
import com.crediya.util.Formato;

import java.math.BigDecimal;
import java.util.List;

public class MenuClientes extends Menu {

    private final ClienteService clientes;
    private final PrestamoService prestamos;

    public MenuClientes(Consola consola, ClienteService clientes, PrestamoService prestamos) {
        super(consola);
        this.clientes = clientes;
        this.prestamos = prestamos;
        opcion("Registrar cliente", this::registrar);
        opcion("Listar clientes", () -> Tablas.clientes(consola, clientes.listar()));
        opcion("Buscar cliente por nombre", () ->
                Tablas.clientes(consola, clientes.buscarPorNombre(consola.leerTexto("Texto a buscar: "))));
        opcion("Consultar préstamos de un cliente", this::prestamosDeCliente);
    }

    @Override
    public String titulo() {
        return "MÓDULO DE CLIENTES";
    }

    private void registrar() {
        String nombre = consola.leerTexto("Nombre completo: ");
        String documento = consola.leerTexto("Documento: ");
        String correo = consola.leerTexto("Correo: ");
        String telefono = consola.leerTexto("Teléfono: ");
        Cliente c = clientes.registrar(nombre, documento, correo, telefono);
        consola.exito("Cliente registrado con id " + c.getId() + ".");
    }

    private void prestamosDeCliente() {
        Cliente c = clientes.buscar(consola.leerEntero("ID del cliente: ", 1, Integer.MAX_VALUE));
        consola.println(c.toString());
        List<Prestamo> lista = prestamos.listarPorCliente(c.getId());
        Tablas.prestamos(consola, lista, id -> c.getNombre());
        BigDecimal deuda = lista.stream().map(Prestamo::getSaldoPendiente).reduce(BigDecimal.ZERO, BigDecimal::add);
        consola.printf("  Saldo total pendiente del cliente: %s%n", Formato.dinero(deuda));
    }
}
