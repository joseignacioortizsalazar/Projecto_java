package com.crediya.ui.menu;

import com.crediya.model.Cliente;
import com.crediya.model.Empleado;
import com.crediya.model.EstadoPrestamo;
import com.crediya.service.ClienteService;
import com.crediya.service.ReporteService;
import com.crediya.service.ReporteService.Moroso;
import com.crediya.service.ReporteService.Resumen;
import com.crediya.ui.Consola;
import com.crediya.ui.Consola.Columna;
import com.crediya.util.Formato;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Map;

public class MenuReportes extends Menu {

    private final ReporteService reportes;
    private final ClienteService clientes;

    public MenuReportes(Consola consola, ReporteService reportes, ClienteService clientes) {
        super(consola);
        this.reportes = reportes;
        this.clientes = clientes;
        opcion("Resumen general de cartera", this::resumen);
        opcion("Préstamos activos", () -> Tablas.prestamos(consola, reportes.prestamosActivos(), this::nombre));
        opcion("Préstamos vencidos", () ->
                Tablas.prestamos(consola, reportes.prestamosVencidos(LocalDate.now()), this::nombre));
        opcion("Préstamos en mora (cuotas atrasadas)", () ->
                Tablas.prestamos(consola, reportes.prestamosEnMora(LocalDate.now()), this::nombre));
        opcion("Clientes morosos", this::morosos);
        opcion("Top 5 clientes con mayor deuda", this::topDeudores);
        opcion("Recaudo por mes", this::recaudoPorMes);
        opcion("Capital colocado por empleado", this::colocacionPorEmpleado);
        opcion("Préstamos con monto mayor a...", () -> {
            BigDecimal minimo = consola.leerDecimal("Monto mínimo: ");
            Tablas.prestamos(consola, reportes.filtrar(p -> p.getMonto().compareTo(minimo) > 0), this::nombre);
        });
    }

    @Override
    public String titulo() {
        return "MÓDULO DE REPORTES";
    }

    private String nombre(int clienteId) {
        return clientes.buscar(clienteId).getNombre();
    }

    private void resumen() {
        Resumen r = reportes.resumen(LocalDate.now());
        consola.printf("  Préstamos registrados:  %d (pendientes %d · pagados %d)%n", r.totalPrestamos(),
                r.porEstado().get(EstadoPrestamo.PENDIENTE), r.porEstado().get(EstadoPrestamo.PAGADO));
        consola.printf("  Capital prestado:       %s%n", Formato.dinero(r.capitalPrestado()));
        consola.printf("  Cartera pendiente:      %s%n", Formato.dinero(r.carteraPendiente()));
        consola.printf("  Total recaudado:        %s%n", Formato.dinero(r.totalRecaudado()));
        consola.printf("  Préstamos vencidos:     %d%n", r.vencidos());
        consola.printf("  Préstamos en mora:      %d%n", r.enMora());
    }

    private void morosos() {
        consola.tabla(reportes.clientesMorosos(LocalDate.now()),
                Columna.der("ID", (Moroso m) -> m.cliente().getId()),
                Columna.izq("Cliente", m -> m.cliente().getNombre()),
                Columna.izq("Teléfono", m -> m.cliente().getTelefono()),
                Columna.der("Préstamos en mora", Moroso::prestamosEnMora),
                Columna.der("Valor en mora", m -> Formato.dinero(m.valorEnMora())),
                Columna.der("Saldo total", m -> Formato.dinero(m.saldoTotal())));
    }

    private void topDeudores() {
        consola.tabla(Tablas.filas(reportes.topDeudores(5)),
                Columna.der("ID", (Map.Entry<Cliente, BigDecimal> e) -> e.getKey().getId()),
                Columna.izq("Cliente", e -> e.getKey().getNombre()),
                Columna.der("Saldo pendiente", e -> Formato.dinero(e.getValue())));
    }

    private void recaudoPorMes() {
        consola.tabla(Tablas.filas(reportes.recaudoPorMes()),
                Columna.izq("Mes", (Map.Entry<YearMonth, BigDecimal> e) -> e.getKey()),
                Columna.der("Recaudado", e -> Formato.dinero(e.getValue())));
    }

    private void colocacionPorEmpleado() {
        consola.tabla(Tablas.filas(reportes.colocacionPorEmpleado()),
                Columna.izq("Empleado", (Map.Entry<Empleado, BigDecimal> e) -> e.getKey().getNombre()),
                Columna.izq("Rol", e -> e.getKey().getRol()),
                Columna.der("Capital colocado", e -> Formato.dinero(e.getValue())));
    }
}
