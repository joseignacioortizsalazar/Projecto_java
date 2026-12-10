package com.crediya.util;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Formato {

    public static final Locale LOCALE_CO = Locale.forLanguageTag("es-CO");
    public static final DateTimeFormatter FECHA = DateTimeFormatter.ISO_LOCAL_DATE; // yyyy-MM-dd

    private Formato() {
    }

    public static String dinero(BigDecimal valor) {
        return valor == null ? "-" : String.format(LOCALE_CO, "$%,.2f", valor);
    }

    public static String porcentaje(BigDecimal valor) {
        return String.format(LOCALE_CO, "%.2f%%", valor);
    }
}
