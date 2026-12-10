package com.crediya.ui.menu;

import com.crediya.model.Cliente;
import com.crediya.model.Empleado;
import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import com.crediya.ui.Consola;
import com.crediya.ui.Consola.Columna;
import com.crediya.util.Formato;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

/** Formatos de tabla reutilizados por varios menús. */
final class Tablas {

    private Tablas() {
    }

    static void empleados(Consola c, List<Empleado> lista) {
        c.tabla(lista,
                Columna.der("ID", Empleado::getId),
                Columna.izq("Nombre", Empleado::getNombre),
                Columna.izq("Documento", Empleado::getDocumento),
                Columna.izq("Rol", Empleado::getRol),
                Columna.izq("Correo", Empleado::getCorreo),
                Columna.der("Salario", e -> Formato.dinero(e.getSalario())));
    }

    static void clientes(Consola c, List<Cliente> lista) {
        c.tabla(lista,
                Columna.der("ID", Cliente::getId),
                Columna.izq("Nombre", Cliente::getNombre),
                Columna.izq("Documento", Cliente::getDocumento),
                Columna.izq("Correo", Cliente::getCorreo),
                Columna.izq("Teléfono", Cliente::getTelefono));
    }

    /** @param nombreCliente función que traduce clienteId → nombre */
    static void prestamos(Consola c, List<Prestamo> lista, IntFunction<String> nombreCliente) {
        LocalDate hoy = LocalDate.now();
        c.tabla(lista,
                Columna.der("ID", Prestamo::getId),
                Columna.izq("Cliente", p -> nombreCliente.apply(p.getClienteId())),
                Columna.der("Monto", p -> Formato.dinero(p.getMonto())),
                Columna.der("Int.%/mes", p -> Formato.porcentaje(p.getInteres())),
                Columna.der("Cuotas", Prestamo::getCuotas),
                Columna.der("Valor cuota", p -> Formato.dinero(p.getValorCuota())),
                Columna.der("Total", p -> Formato.dinero(p.getMontoTotal())),
                Columna.der("Saldo", p -> Formato.dinero(p.getSaldoPendiente())),
                Columna.izq("Inicio", Prestamo::getFechaInicio),
                Columna.izq("Vence", Prestamo::getFechaVencimiento),
                Columna.izq("Estado", p -> p.getEstado()
                        + (p.estaVencido(hoy) ? " (VENCIDO)" : p.estaEnMora(hoy) ? " (EN MORA)" : "")));
    }

    static void pagos(Consola c, List<Pago> lista) {
        c.tabla(lista,
                Columna.der("ID", Pago::getId),
                Columna.der("Préstamo", Pago::getPrestamoId),
                Columna.izq("Fecha", Pago::getFechaPago),
                Columna.der("Monto", p -> Formato.dinero(p.getMonto())));
    }

    static <K, V> List<Map.Entry<K, V>> filas(Map<K, V> mapa) {
        return List.copyOf(mapa.entrySet());
    }
}
