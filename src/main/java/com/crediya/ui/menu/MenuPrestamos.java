package com.crediya.ui.menu;

import com.crediya.model.Cliente;
import com.crediya.model.Empleado;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Prestamo;
import com.crediya.service.ClienteService;
import com.crediya.service.EmpleadoService;
import com.crediya.service.PrestamoService;
import com.crediya.service.PrestamoService.Simulacion;
import com.crediya.ui.Consola;
import com.crediya.util.Formato;

import java.math.BigDecimal;
import java.time.LocalDate;

public class MenuPrestamos extends Menu {

    private final PrestamoService prestamos;
    private final ClienteService clientes;
    private final EmpleadoService empleados;

    public MenuPrestamos(Consola consola, PrestamoService prestamos, ClienteService clientes, EmpleadoService empleados) {
        super(consola);
        this.prestamos = prestamos;
        this.clientes = clientes;
        this.empleados = empleados;
        opcion("Simular préstamo", this::simular);
        opcion("Crear préstamo", this::crear);
        opcion("Listar todos los préstamos", () -> Tablas.prestamos(consola, prestamos.listar(), this::nombreCliente));
        opcion("Listar préstamos por estado", () -> {
            EstadoPrestamo e = consola.leerOpcionEnum("Estado: ", EstadoPrestamo.values());
            Tablas.prestamos(consola, prestamos.listarPorEstado(e), this::nombreCliente);
        });
        opcion("Consultar detalle de un préstamo", this::detalle);
        opcion("Cambiar estado de un préstamo", this::cambiarEstado);
    }

    @Override
    public String titulo() {
        return "MÓDULO DE PRÉSTAMOS  (" + prestamos.getCalculadora().nombre() + ")";
    }

    private String nombreCliente(int id) {
        try {
            return clientes.buscar(id).getNombre();
        } catch (RuntimeException e) {
            return "#" + id;
        }
    }

    private void simular() {
        BigDecimal monto = consola.leerDecimal("Monto a prestar: ");
        BigDecimal interes = consola.leerDecimal("Interés mensual (%): ");
        int cuotas = consola.leerEntero("Número de cuotas (meses): ", 1, 360);
        mostrarSimulacion(prestamos.simular(monto, interes, cuotas));
    }

    private void mostrarSimulacion(Simulacion s) {
        consola.printf("  Intereses:       %s%n", Formato.dinero(s.intereses()));
        consola.printf("  Monto total:     %s%n", Formato.dinero(s.montoTotal()));
        consola.printf("  Cuota mensual:   %s%n", Formato.dinero(s.valorCuota()));
    }

    private void crear() {
        Tablas.clientes(consola, clientes.listar());
        Cliente cliente = clientes.buscar(consola.leerEntero("ID del cliente: ", 1, Integer.MAX_VALUE));
        Tablas.empleados(consola, empleados.listar());
        Empleado empleado = empleados.buscar(consola.leerEntero("ID del empleado que otorga: ", 1, Integer.MAX_VALUE));
        BigDecimal monto = consola.leerDecimal("Monto a prestar: ");
        BigDecimal interes = consola.leerDecimal("Interés mensual (%): ");
        int cuotas = consola.leerEntero("Número de cuotas (meses): ", 1, 360);
        LocalDate inicio = consola.leerFecha("Fecha de inicio");

        mostrarSimulacion(prestamos.simular(monto, interes, cuotas));
        if (!consola.confirmar("¿Confirmar el préstamo para " + cliente.getNombre()
                + " otorgado por " + empleado.getNombre() + "?")) {
            consola.info("Operación cancelada.");
            return;
        }
        Prestamo p = prestamos.crear(cliente.getId(), empleado.getId(), monto, interes, cuotas, inicio);
        consola.exito("Préstamo #" + p.getId() + " creado. Vence el " + p.getFechaVencimiento() + ".");
    }

    private void detalle() {
        Prestamo p = prestamos.buscar(consola.leerEntero("ID del préstamo: ", 1, Integer.MAX_VALUE));
        LocalDate hoy = LocalDate.now();
        Cliente c = clientes.buscar(p.getClienteId());
        Empleado e = empleados.buscar(p.getEmpleadoId());
        consola.titulo("Préstamo #" + p.getId());
        consola.printf("  Cliente:          %s (doc. %s)%n", c.getNombre(), c.getDocumento());
        consola.printf("  Otorgado por:     %s (%s)%n", e.getNombre(), e.getRol());
        consola.printf("  Monto:            %s%n", Formato.dinero(p.getMonto()));
        consola.printf("  Interés mensual:  %s%n", Formato.porcentaje(p.getInteres()));
        consola.printf("  Cuotas:           %d de %s%n", p.getCuotas(), Formato.dinero(p.getValorCuota()));
        consola.printf("  Monto total:      %s%n", Formato.dinero(p.getMontoTotal()));
        consola.printf("  Total pagado:     %s%n", Formato.dinero(p.getTotalPagado()));
        consola.printf("  Saldo pendiente:  %s%n", Formato.dinero(p.getSaldoPendiente()));
        consola.printf("  Inicio / vence:   %s / %s%n", p.getFechaInicio(), p.getFechaVencimiento());
        consola.printf("  Cuotas exigibles: %d (deberían estar pagados %s)%n",
                p.cuotasExigibles(hoy), Formato.dinero(p.montoExigible(hoy)));
        consola.printf("  Estado:           %s%s%n", p.getEstado(),
                p.estaVencido(hoy) ? " · VENCIDO" : p.estaEnMora(hoy)
                        ? " · EN MORA por " + Formato.dinero(p.valorEnMora(hoy)) : "");
    }

    private void cambiarEstado() {
        Prestamo p = prestamos.buscar(consola.leerEntero("ID del préstamo: ", 1, Integer.MAX_VALUE));
        consola.printf("  Estado actual: %s · saldo %s%n", p.getEstado(), Formato.dinero(p.getSaldoPendiente()));
        EstadoPrestamo nuevo = consola.leerOpcionEnum("Nuevo estado: ", EstadoPrestamo.values());
        if (nuevo == EstadoPrestamo.PAGADO && p.getSaldoPendiente().signum() > 0
                && !consola.confirmar("El saldo de " + Formato.dinero(p.getSaldoPendiente())
                + " quedará en cero (ajuste/condonación). ¿Continuar?")) {
            consola.info("Operación cancelada.");
            return;
        }
        prestamos.cambiarEstado(p.getId(), nuevo);
        consola.exito("Préstamo #" + p.getId() + " ahora está " + nuevo + ".");
    }
}
