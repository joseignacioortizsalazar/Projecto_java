package com.crediya.service.calculo;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Sistema francés (cuota fija con interés compuesto):
 * cuota = P · i / (1 − (1 + i)^−n)      total = cuota · n
 */
public class InteresCompuesto implements CalculadoraInteres {

    @Override
    public String nombre() {
        return "Cuota fija (sistema francés)";
    }

    @Override
    public BigDecimal valorCuota(BigDecimal monto, BigDecimal tasaMensualPct, int cuotas) {
        if (tasaMensualPct.signum() == 0) {
            return monto.divide(BigDecimal.valueOf(cuotas), 2, RoundingMode.HALF_UP);
        }
        MathContext mc = MathContext.DECIMAL64;
        BigDecimal i = tasaMensualPct.divide(BigDecimal.valueOf(100), mc);
        BigDecimal factor = BigDecimal.ONE.add(i).pow(-cuotas, mc);
        BigDecimal cuota = monto.multiply(i, mc).divide(BigDecimal.ONE.subtract(factor), mc);
        return cuota.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal montoTotal(BigDecimal monto, BigDecimal tasaMensualPct, int cuotas) {
        return valorCuota(monto, tasaMensualPct, cuotas).multiply(BigDecimal.valueOf(cuotas));
    }
}
