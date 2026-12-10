package com.crediya.service;

import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import com.crediya.repository.Repositorio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class PagoService {

    private final Repositorio<Pago> repositorio;
    private final PrestamoService prestamoService;

    public PagoService(Repositorio<Pago> repositorio, PrestamoService prestamoService) {
        this.repositorio = repositorio;
        this.prestamoService = prestamoService;
    }

    /**
     * Registra un abono: valida, guarda el pago y actualiza el saldo del préstamo
     * (si queda en cero, el préstamo pasa a PAGADO).
     */
    public Pago registrarAbono(int prestamoId, BigDecimal monto, LocalDate fecha) {
        Prestamo prestamo = prestamoService.buscar(prestamoId);
        BigDecimal abono = monto.setScale(2, RoundingMode.HALF_UP);
        prestamo.validarAbono(abono);
        if (fecha.isBefore(prestamo.getFechaInicio())) {
            throw new com.crediya.exception.ValidacionException(
                    "La fecha del pago no puede ser anterior al inicio del préstamo (" + prestamo.getFechaInicio() + ").");
        }
        Pago pago = repositorio.guardar(new Pago(0, prestamoId, fecha, abono));
        prestamo.registrarAbono(abono);
        prestamoService.actualizar(prestamo);
        return pago;
    }

    public List<Pago> historial(int prestamoId) {
        return listar().stream().filter(p -> p.getPrestamoId() == prestamoId).toList();
    }

    public List<Pago> listar() {
        return repositorio.listar().stream()
                .sorted(Comparator.comparing(Pago::getFechaPago).thenComparingInt(Pago::getId))
                .toList();
    }
}
