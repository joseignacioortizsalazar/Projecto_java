package com.crediya.ui;

import com.crediya.exception.ValidacionException;
import com.crediya.util.Formato;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import java.util.function.Function;

/** Lectura validada desde teclado y utilidades de impresión en tablas. */
public class Consola {

    /** Se lanza cuando la entrada estándar se termina (Ctrl+D o fin de archivo redirigido). */
    public static class FinDeEntradaException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    private final Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    private final PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);

    public String leerLinea(String mensaje) {
        out.print(mensaje);
        if (!scanner.hasNextLine()) {
            throw new FinDeEntradaException();
        }
        return scanner.nextLine().trim();
    }

    public String leerTexto(String mensaje) {
        while (true) {
            String v = leerLinea(mensaje);
            if (!v.isEmpty()) {
                return v;
            }
            error("Este campo es obligatorio.");
        }
    }

    public int leerEntero(String mensaje, int min, int max) {
        while (true) {
            String v = leerLinea(mensaje);
            try {
                int n = Integer.parseInt(v);
                if (n >= min && n <= max) {
                    return n;
                }
                error("Ingrese un número entre " + min + " y " + max + ".");
            } catch (NumberFormatException e) {
                error("'" + v + "' no es un número entero válido.");
            }
        }
    }

    /** Convierte "1500000", "1500000.50" o "1.500.000,50" a BigDecimal. */
    public static BigDecimal aDecimal(String texto) {
        String v = texto.replace("$", "").replace(" ", "");
        if (v.contains(",")) {
            v = v.replace(".", "").replace(",", ".");
        }
        try {
            return new BigDecimal(v);
        } catch (NumberFormatException e) {
            throw new ValidacionException("'" + texto + "' no es un valor numérico válido.");
        }
    }

    public BigDecimal leerDecimal(String mensaje) {
        while (true) {
            try {
                BigDecimal n = aDecimal(leerLinea(mensaje));
                if (n.signum() >= 0) {
                    return n;
                }
                error("El valor no puede ser negativo.");
            } catch (ValidacionException e) {
                error(e.getMessage());
            }
        }
    }

    public LocalDate leerFecha(String mensaje) {
        while (true) {
            String v = leerLinea(mensaje + " [yyyy-MM-dd, Enter = hoy]: ");
            if (v.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(v, Formato.FECHA);
            } catch (DateTimeParseException e) {
                error("Fecha inválida. Use el formato yyyy-MM-dd (ej. 2026-03-15).");
            }
        }
    }

    public <E extends Enum<E>> E leerOpcionEnum(String mensaje, E[] valores) {
        for (int i = 0; i < valores.length; i++) {
            out.printf("   %d) %s%n", i + 1, valores[i].name());
        }
        return valores[leerEntero(mensaje, 1, valores.length) - 1];
    }

    public boolean confirmar(String mensaje) {
        String v = leerLinea(mensaje + " (s/n): ");
        return v.equalsIgnoreCase("s") || v.equalsIgnoreCase("si") || v.equalsIgnoreCase("sí");
    }

    // ------------------------------------------------------------ salida

    public void titulo(String texto) {
        String linea = "═".repeat(Math.max(40, texto.length() + 4));
        out.println();
        out.println(linea);
        out.println("  " + texto);
        out.println(linea);
    }

    public void println(String texto) {
        out.println(texto);
    }

    public void printf(String formato, Object... args) {
        out.printf(Formato.LOCALE_CO, formato, args);
    }

    public void exito(String texto) {
        out.println("✔ " + texto);
    }

    public void error(String texto) {
        out.println("✖ " + texto);
    }

    public void info(String texto) {
        out.println("ℹ " + texto);
    }

    /**
     * Imprime una tabla genérica: cada columna se define por su encabezado y
     * una función (lambda) que extrae el valor de la fila.
     */
    @SafeVarargs
    public final <T> void tabla(List<T> filas, Columna<T>... columnas) {
        if (filas.isEmpty()) {
            info("No hay registros para mostrar.");
            return;
        }
        int[] anchos = new int[columnas.length];
        for (int i = 0; i < columnas.length; i++) {
            final int c = i;
            anchos[i] = Math.max(columnas[i].encabezado().length(),
                    filas.stream().mapToInt(f -> columnas[c].valor(f).length()).max().orElse(0));
        }
        StringBuilder sep = new StringBuilder("+");
        for (int a : anchos) {
            sep.append("-".repeat(a + 2)).append('+');
        }
        out.println(sep);
        out.println(fila(columnas, anchos, i -> columnas[i].encabezado()));
        out.println(sep);
        for (T f : filas) {
            out.println(fila(columnas, anchos, i -> columnas[i].valor(f)));
        }
        out.println(sep);
        out.printf("  %d registro(s)%n", filas.size());
    }

    private <T> String fila(Columna<T>[] columnas, int[] anchos, Function<Integer, String> texto) {
        StringBuilder sb = new StringBuilder("|");
        for (int i = 0; i < columnas.length; i++) {
            String v = texto.apply(i);
            String celda = columnas[i].derecha() ? " ".repeat(anchos[i] - v.length()) + v
                    : v + " ".repeat(anchos[i] - v.length());
            sb.append(' ').append(celda).append(" |");
        }
        return sb.toString();
    }

    /** Definición de una columna de tabla. */
    public record Columna<T>(String encabezado, Function<T, Object> extractor, boolean derecha) {
        public static <T> Columna<T> izq(String encabezado, Function<T, Object> extractor) {
            return new Columna<>(encabezado, extractor, false);
        }

        public static <T> Columna<T> der(String encabezado, Function<T, Object> extractor) {
            return new Columna<>(encabezado, extractor, true);
        }

        String valor(T fila) {
            Object v = extractor.apply(fila);
            return v == null ? "" : v.toString();
        }
    }
}
