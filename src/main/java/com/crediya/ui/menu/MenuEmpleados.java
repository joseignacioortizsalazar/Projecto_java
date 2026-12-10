package com.crediya.ui.menu;

import com.crediya.model.Empleado;
import com.crediya.model.RolEmpleado;
import com.crediya.service.EmpleadoService;
import com.crediya.ui.Consola;

import java.math.BigDecimal;

public class MenuEmpleados extends Menu {

    private final EmpleadoService servicio;

    public MenuEmpleados(Consola consola, EmpleadoService servicio) {
        super(consola);
        this.servicio = servicio;
        opcion("Registrar empleado", this::registrar);
        opcion("Listar empleados", () -> Tablas.empleados(consola, servicio.listar()));
        opcion("Consultar empleado por ID", this::consultarPorId);
        opcion("Consultar empleado por documento", this::consultarPorDocumento);
        opcion("Listar empleados por rol", () -> {
            RolEmpleado rol = consola.leerOpcionEnum("Rol: ", RolEmpleado.values());
            Tablas.empleados(consola, servicio.listarPorRol(rol));
        });
    }

    @Override
    public String titulo() {
        return "MÓDULO DE EMPLEADOS";
    }

    private void registrar() {
        String nombre = consola.leerTexto("Nombre completo: ");
        String documento = consola.leerTexto("Documento: ");
        consola.println("Rol:");
        RolEmpleado rol = consola.leerOpcionEnum("Seleccione el rol: ", RolEmpleado.values());
        String correo = consola.leerTexto("Correo: ");
        BigDecimal salario = consola.leerDecimal("Salario: ");
        Empleado e = servicio.registrar(nombre, documento, rol, correo, salario);
        consola.exito("Empleado registrado con id " + e.getId() + ".");
    }

    private void consultarPorId() {
        Empleado e = servicio.buscar(consola.leerEntero("ID del empleado: ", 1, Integer.MAX_VALUE));
        consola.println(e.toString());
    }

    private void consultarPorDocumento() {
        String doc = consola.leerTexto("Documento: ");
        servicio.buscarPorDocumento(doc).ifPresentOrElse(
                e -> consola.println(e.toString()),
                () -> consola.info("No hay empleados con documento " + doc + "."));
    }
}
