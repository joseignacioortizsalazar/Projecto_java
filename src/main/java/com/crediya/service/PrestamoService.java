package com.crediya.service;

import com.crediya.exception.EntidadNoEncontradaException;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Prestamo;
import com.crediya.repository.Repositorio;
import com.crediya.service.calculo.CalculadoraInteres;
import com.crediya.util.Validador;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class PrestamoService {

    private final Repositorio<Prestamo> repositorio;
    private final ClienteService clienteService;
    private final EmpleadoService empleadoService;
    private final CalculadoraInteres calculadora;

    public PrestamoService(Repositorio<Prestamo> repositorio, ClienteService clienteService,
                           EmpleadoService empleadoService, CalculadoraInteres calculadora) {
        this.repositorio = repositorio;
        this.clienteService = clienteService;
        this.empleadoService = empleadoService;
        this.calculadora = calculadora;
    }

    /** Resultado de una simulación (Java record, inmutable). */
    public record Simulacion(BigDecimal montoTotal, BigDecimal valorCuota, BigDecimal intereses) {
    }

    public Simulacion simular(BigDecimal monto, BigDecimal interesMensual, int cuotas) {
        Validador.positivo(monto, "monto");
        Validador.rango(interesMensual, "interés mensual (%)", 0, 20);
        Validador.rango(cuotas, "cuotas", 1, 360);
        BigDecimal m = monto.setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = calculadora.montoTotal(m, interesMensual, cuotas);
        BigDecimal cuota = calculadora.valorCuota(m, interesMensual, cuotas);
        return new Simulacion(total, cuota, total.subtract(m));
    }

    public Prestamo crear(int clienteId, int empleadoId, BigDecimal monto, BigDecimal interesMensual,
                          int cuotas, LocalDate fechaInicio) {
        clienteService.buscar(clienteId);   // lanza excepción si no existe
        empleadoService.buscar(empleadoId);
        Simulacion s = simular(monto, interesMensual, cuotas);
        Prestamo p = new Prestamo(0, clienteId, empleadoId, monto.setScale(2, RoundingMode.HALF_UP),
                interesMensual.setScale(2, RoundingMode.HALF_UP), cuotas, fechaInicio,
                s.montoTotal(), s.valorCuota(), s.montoTotal(), EstadoPrestamo.PENDIENTE);
        return repositorio.guardar(p);
    }

    public Prestamo buscar(int id) {
        return repositorio.buscarPorId(id).orElseThrow(() -> new EntidadNoEncontradaException("Préstamo", id));
    }

    public List<Prestamo> listar() {
        return repositorio.listar().stream().sorted(Comparator.comparingInt(Prestamo::getId)).toList();
    }

    public List<Prestamo> listarPorCliente(int clienteId) {
        return listar().stream().filter(p -> p.getClienteId() == clienteId).toList();
    }

    public List<Prestamo> listarPorEstado(EstadoPrestamo estado) {
        return listar().stream().filter(p -> p.getEstado() == estado).toList();
    }

    public Prestamo cambiarEstado(int id, EstadoPrestamo nuevo) {
        Prestamo p = buscar(id);
        p.cambiarEstado(nuevo);
        repositorio.actualizar(p);
        return p;
    }

    void actualizar(Prestamo p) {
        repositorio.actualizar(p);
    }

    public CalculadoraInteres getCalculadora() {
        return calculadora;
    }
}
