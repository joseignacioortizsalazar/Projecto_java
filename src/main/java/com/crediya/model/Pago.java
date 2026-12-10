package com.crediya.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Pago implements Identificable {

    private int id;
    private final int prestamoId;
    private final LocalDate fechaPago;
    private final BigDecimal monto;

    public Pago(int id, int prestamoId, LocalDate fechaPago, BigDecimal monto) {
        this.id = id;
        this.prestamoId = prestamoId;
        this.fechaPago = fechaPago;
        this.monto = monto;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public int getPrestamoId() {
        return prestamoId;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public BigDecimal getMonto() {
        return monto;
    }
}
