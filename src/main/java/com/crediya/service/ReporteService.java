package com.crediya.service;

import com.crediya.model.Cliente;
import com.crediya.model.Empleado;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Pago;
import com.crediya.model.Prestamo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Reportes de cartera construidos con expresiones lambda y Stream API. */
public class ReporteService {

    private final PrestamoService prestamoService;
    private final ClienteService clienteService;
    private final EmpleadoService empleadoService;
    private final PagoService pagoService;

    public ReporteService(PrestamoService prestamoService, ClienteService clienteService,
                          EmpleadoService empleadoService, PagoService pagoService) {
        this.prestamoService = prestamoService;
        this.clienteService = clienteService;
        this.empleadoService = empleadoService;
        this.pagoService = pagoService;
    }

    /** Resumen de un cliente moroso. */
    public record Moroso(Cliente cliente, long prestamosEnMora, BigDecimal valorEnMora, BigDecimal saldoTotal) {
    }

    /** Indicadores generales de la cartera. */
    public record Resumen(long totalPrestamos, Map<EstadoPrestamo, Long> porEstado, BigDecimal capitalPrestado,
                          BigDecimal carteraPendiente, BigDecimal totalRecaudado, long vencidos, long enMora) {
    }

    public List<Prestamo> filtrar(Predicate<Prestamo> criterio) {
        return prestamoService.listar().stream().filter(criterio).toList();
    }

    public List<Prestamo> prestamosActivos() {
        return filtrar(Prestamo::estaActivo);
    }

    public List<Prestamo> prestamosVencidos(LocalDate hoy) {
        return filtrar(p -> p.estaVencido(hoy));
    }

    public List<Prestamo> prestamosEnMora(LocalDate hoy) {
        return filtrar(p -> p.estaEnMora(hoy));
    }

    public List<Moroso> clientesMorosos(LocalDate hoy) {
        Map<Integer, Cliente> clientes = clientesPorId();
        return prestamoService.listar().stream()
                .filter(p -> p.estaEnMora(hoy))
                .collect(Collectors.groupingBy(Prestamo::getClienteId))
                .entrySet().stream()
                .map(e -> new Moroso(
                        clientes.get(e.getKey()),
                        e.getValue().size(),
                        sumar(e.getValue(), p -> p.valorEnMora(hoy)),
                        sumar(e.getValue(), Prestamo::getSaldoPendiente)))
                .sorted(Comparator.comparing(Moroso::valorEnMora).reversed())
                .toList();
    }

    /** Clientes con mayor saldo pendiente. */
    public LinkedHashMap<Cliente, BigDecimal> topDeudores(int limite) {
        Map<Integer, Cliente> clientes = clientesPorId();
        return prestamosActivos().stream()
                .collect(Collectors.groupingBy(Prestamo::getClienteId,
                        Collectors.reducing(BigDecimal.ZERO, Prestamo::getSaldoPendiente, BigDecimal::add)))
                .entrySet().stream()
                .sorted(Map.Entry.<Integer, BigDecimal>comparingByValue().reversed())
                .limit(limite)
                .collect(Collectors.toMap(e -> clientes.get(e.getKey()), Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }

    public TreeMap<YearMonth, BigDecimal> recaudoPorMes() {
        return pagoService.listar().stream()
                .collect(Collectors.groupingBy(p -> YearMonth.from(p.getFechaPago()), TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, Pago::getMonto, BigDecimal::add)));
    }

    /** Cantidad de préstamos y capital colocado por cada empleado. */
    public Map<Empleado, BigDecimal> colocacionPorEmpleado() {
        Map<Integer, Empleado> empleados = empleadoService.listar().stream()
                .collect(Collectors.toMap(Empleado::getId, Function.identity()));
        return prestamoService.listar().stream()
                .collect(Collectors.groupingBy(p -> empleados.get(p.getEmpleadoId()),
                        Collectors.reducing(BigDecimal.ZERO, Prestamo::getMonto, BigDecimal::add)))
                .entrySet().stream()
                .sorted(Map.Entry.<Empleado, BigDecimal>comparingByValue().reversed())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
    }

    public Resumen resumen(LocalDate hoy) {
        List<Prestamo> todos = prestamoService.listar();
        Map<EstadoPrestamo, Long> porEstado = new EnumMap<>(EstadoPrestamo.class);
        for (EstadoPrestamo e : EstadoPrestamo.values()) {
            porEstado.put(e, 0L);
        }
        porEstado.putAll(todos.stream().collect(Collectors.groupingBy(Prestamo::getEstado, Collectors.counting())));
        return new Resumen(
                todos.size(),
                porEstado,
                sumar(todos, Prestamo::getMonto),
                sumar(todos.stream().filter(Prestamo::estaActivo).toList(), Prestamo::getSaldoPendiente),
                pagoService.listar().stream().map(Pago::getMonto).reduce(BigDecimal.ZERO, BigDecimal::add),
                todos.stream().filter(p -> p.estaVencido(hoy)).count(),
                todos.stream().filter(p -> p.estaEnMora(hoy)).count());
    }

    private Map<Integer, Cliente> clientesPorId() {
        return clienteService.listar().stream().collect(Collectors.toMap(Cliente::getId, Function.identity()));
    }

    private static BigDecimal sumar(List<Prestamo> lista, Function<Prestamo, BigDecimal> campo) {
        return lista.stream().map(campo).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
