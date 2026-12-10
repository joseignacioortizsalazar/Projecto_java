package com.crediya.ui.menu;

import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import com.crediya.service.ClienteService;
import com.crediya.service.PagoService;
import com.crediya.service.PrestamoService;
import com.crediya.ui.Consola;
import com.crediya.util.Formato;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class MenuPagos extends Menu {

    private final PagoService pagos;
    private final PrestamoService prestamos;
    private final ClienteService clientes;

    public MenuPagos(Consola consola, PagoService pagos, PrestamoService prestamos, ClienteService clientes) {
        super(consola);
        this.pagos = pagos;
        this.prestamos = prestamos;
        this.clientes = clientes;
        opcion("Registrar abono", this::registrar);
        opcion("Histórico de pagos de un préstamo", this::historialPrestamo);
        opcion("Histórico general de pagos", () -> Tablas.pagos(consola, pagos.listar()));
    }

    @Override
    public String titulo() {
        return "MÓDULO DE PAGOS";
    }

    private void registrar() {
        Tablas.prestamos(consola, prestamos.listarPorEstado(com.crediya.model.EstadoPrestamo.PENDIENTE),
                id -> clientes.buscar(id).getNombre());
        Prestamo p = prestamos.buscar(consola.leerEntero("ID del préstamo: ", 1, Integer.MAX_VALUE));
        consola.printf("  Saldo pendiente: %s · cuota sugerida: %s%n",
                Formato.dinero(p.getSaldoPendiente()), Formato.dinero(p.getCuotaSugerida()));
        String texto = consola.leerLinea("Valor del abono [Enter = cuota sugerida]: ");
        BigDecimal monto = texto.isEmpty() ? p.getCuotaSugerida() : Consola.aDecimal(texto);
        LocalDate fecha = consola.leerFecha("Fecha del pago");
        Pago pago = pagos.registrarAbono(p.getId(), monto, fecha);
        Prestamo actualizado = prestamos.buscar(p.getId());
        consola.exito("Pago #" + pago.getId() + " registrado. Nuevo saldo: "
                + Formato.dinero(actualizado.getSaldoPendiente()) + " · estado " + actualizado.getEstado() + ".");
    }

    private void historialPrestamo() {
        Prestamo p = prestamos.buscar(consola.leerEntero("ID del préstamo: ", 1, Integer.MAX_VALUE));
        List<Pago> lista = pagos.historial(p.getId());
        consola.printf("  Préstamo #%d de %s · total %s%n", p.getId(),
                clientes.buscar(p.getClienteId()).getNombre(), Formato.dinero(p.getMontoTotal()));
        Tablas.pagos(consola, lista);
        consola.printf("  Total abonado: %s · saldo pendiente: %s%n",
                Formato.dinero(p.getTotalPagado()), Formato.dinero(p.getSaldoPendiente()));
    }
}
