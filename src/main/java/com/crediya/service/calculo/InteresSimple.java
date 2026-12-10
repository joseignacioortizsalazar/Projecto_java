package com.crediya.service.calculo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Interés simple mensual:  total = monto × (1 + tasa/100 × cuotas)
 * Ej.: $1.000.000 al 2 % mensual en 12 cuotas → total $1.240.000, cuota $103.333,33
 */
public class InteresSimple implements CalculadoraInteres {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    @Override
    public String nombre() {
        return "Interés simple mensual";
    }

    @Override
    public BigDecimal montoTotal(BigDecimal monto, BigDecimal tasaMensualPct, int cuotas) {
        BigDecimal interes = monto.multiply(tasaMensualPct).multiply(BigDecimal.valueOf(cuotas))
                .divide(CIEN, 2, RoundingMode.HALF_UP);
        return monto.add(interes).setScale(2, RoundingMode.HALF_UP);
    }
}
