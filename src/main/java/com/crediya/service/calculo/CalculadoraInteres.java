package com.crediya.service.calculo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Patrón Strategy: permite cambiar la fórmula de interés sin modificar
 * PrestamoService (principio Abierto/Cerrado de SOLID).
 */
public interface CalculadoraInteres {

    String nombre();

    /** Monto total a pagar (capital + intereses). */
    BigDecimal montoTotal(BigDecimal monto, BigDecimal tasaMensualPct, int cuotas);

    /** Valor de cada cuota mensual. Por defecto: total / cuotas. */
    default BigDecimal valorCuota(BigDecimal monto, BigDecimal tasaMensualPct, int cuotas) {
        return montoTotal(monto, tasaMensualPct, cuotas).divide(BigDecimal.valueOf(cuotas), 2, RoundingMode.HALF_UP);
    }
}
