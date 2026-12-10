package com.crediya.model;

import com.crediya.exception.ValidacionException;
import com.crediya.util.Formato;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Préstamo otorgado a un cliente por un empleado.
 * El saldo solo cambia mediante {@link #registrarAbono(BigDecimal)} o
 * {@link #cambiarEstado(EstadoPrestamo)} (encapsulamiento).
 */
public class Prestamo implements Identificable {

    private int id;
    private final int clienteId;
    private final int empleadoId;
    private final BigDecimal monto;
    /** Tasa de interés mensual en porcentaje (ej. 2.5 = 2,5 % mensual). */
    private final BigDecimal interes;
    private final int cuotas;
    private final LocalDate fechaInicio;
    private final BigDecimal montoTotal;
    private final BigDecimal valorCuota;
    private BigDecimal saldoPendiente;
    private EstadoPrestamo estado;

    public Prestamo(int id, int clienteId, int empleadoId, BigDecimal monto, BigDecimal interes, int cuotas,
                    LocalDate fechaInicio, BigDecimal montoTotal, BigDecimal valorCuota,
                    BigDecimal saldoPendiente, EstadoPrestamo estado) {
        this.id = id;
        this.clienteId = clienteId;
        this.empleadoId = empleadoId;
        this.monto = monto;
        this.interes = interes;
        this.cuotas = cuotas;
        this.fechaInicio = fechaInicio;
        this.montoTotal = montoTotal;
        this.valorCuota = valorCuota;
        this.saldoPendiente = saldoPendiente;
        this.estado = estado;
    }

    // ------------------------------------------------------------ reglas de negocio

    /** Verifica que un abono sea válido sin modificar el préstamo. */
    public void validarAbono(BigDecimal abono) {
        if (estado == EstadoPrestamo.PAGADO) {
            throw new ValidacionException("El préstamo #" + id + " ya está pagado.");
        }
        if (abono == null || abono.signum() <= 0) {
            throw new ValidacionException("El abono debe ser mayor que cero.");
        }
        if (abono.compareTo(saldoPendiente) > 0) {
            throw new ValidacionException("El abono (" + Formato.dinero(abono)
                    + ") supera el saldo pendiente (" + Formato.dinero(saldoPendiente) + ").");
        }
    }

    /** Descuenta el abono del saldo; si el saldo llega a cero el préstamo queda PAGADO. */
    public void registrarAbono(BigDecimal abono) {
        validarAbono(abono);
        saldoPendiente = saldoPendiente.subtract(abono);
        if (saldoPendiente.signum() == 0) {
            estado = EstadoPrestamo.PAGADO;
        }
    }

    /**
     * Cambio manual de estado. Marcar como PAGADO con saldo pendiente
     * equivale a un ajuste/condonación: el saldo queda en cero.
     */
    public void cambiarEstado(EstadoPrestamo nuevo) {
        if (nuevo == estado) {
            throw new ValidacionException("El préstamo ya está en estado " + estado + ".");
        }
        if (nuevo == EstadoPrestamo.PENDIENTE && saldoPendiente.signum() == 0) {
            throw new ValidacionException("No se puede pasar a PENDIENTE un préstamo sin saldo por pagar.");
        }
        if (nuevo == EstadoPrestamo.PAGADO) {
            saldoPendiente = BigDecimal.ZERO.setScale(2);
        }
        estado = nuevo;
    }

    /**
     * Valor sugerido para el próximo abono: la cuota normal o, si es la última,
     * el saldo exacto (absorbe los centavos del redondeo de la cuota).
     */
    public BigDecimal getCuotaSugerida() {
        if (saldoPendiente.subtract(valorCuota).compareTo(BigDecimal.ONE) < 0) {
            return saldoPendiente;
        }
        return valorCuota;
    }

    public LocalDate getFechaVencimiento() {
        return fechaInicio.plusMonths(cuotas);
    }

    public BigDecimal getTotalPagado() {
        return montoTotal.subtract(saldoPendiente);
    }

    public boolean estaActivo() {
        return estado == EstadoPrestamo.PENDIENTE;
    }

    /** Vencido: sigue pendiente y ya pasó la fecha de la última cuota. */
    public boolean estaVencido(LocalDate hoy) {
        return estaActivo() && hoy.isAfter(getFechaVencimiento());
    }

    /** Número de cuotas que ya deberían estar pagadas a la fecha (la primera vence un mes después del inicio). */
    public int cuotasExigibles(LocalDate hoy) {
        long meses = ChronoUnit.MONTHS.between(fechaInicio, hoy);
        return (int) Math.max(0, Math.min(cuotas, meses));
    }

    /** Valor que el cliente debería haber pagado a la fecha. */
    public BigDecimal montoExigible(LocalDate hoy) {
        BigDecimal esperado = valorCuota.multiply(BigDecimal.valueOf(cuotasExigibles(hoy)));
        return esperado.min(montoTotal);
    }

    /** En mora: lo pagado no alcanza a cubrir las cuotas ya exigibles. */
    public boolean estaEnMora(LocalDate hoy) {
        return estaActivo() && getTotalPagado().compareTo(montoExigible(hoy)) < 0;
    }

    public BigDecimal valorEnMora(LocalDate hoy) {
        return montoExigible(hoy).subtract(getTotalPagado()).max(BigDecimal.ZERO);
    }

    // ------------------------------------------------------------ getters

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public int getClienteId() {
        return clienteId;
    }

    public int getEmpleadoId() {
        return empleadoId;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public BigDecimal getInteres() {
        return interes;
    }

    public int getCuotas() {
        return cuotas;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public BigDecimal getMontoTotal() {
        return montoTotal;
    }

    public BigDecimal getValorCuota() {
        return valorCuota;
    }

    public BigDecimal getSaldoPendiente() {
        return saldoPendiente;
    }

    public EstadoPrestamo getEstado() {
        return estado;
    }
}
