package com.crediya.repository.archivo;

import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Prestamo;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;

public class PrestamoArchivoRepositorio extends ArchivoRepositorio<Prestamo> {

    public PrestamoArchivoRepositorio(Path directorio) {
        super(directorio, "prestamos.txt");
    }

    @Override
    protected String encabezado() {
        return "id;cliente_id;empleado_id;monto;interes_mensual;cuotas;fecha_inicio;monto_total;valor_cuota;saldo_pendiente;estado";
    }

    @Override
    protected String aLinea(Prestamo p) {
        return String.join(SEP,
                String.valueOf(p.getId()), String.valueOf(p.getClienteId()), String.valueOf(p.getEmpleadoId()),
                p.getMonto().toPlainString(), p.getInteres().toPlainString(), String.valueOf(p.getCuotas()),
                p.getFechaInicio().toString(), p.getMontoTotal().toPlainString(), p.getValorCuota().toPlainString(),
                p.getSaldoPendiente().toPlainString(), p.getEstado().name());
    }

    @Override
    protected Prestamo desdeCampos(String[] c) {
        return new Prestamo(Integer.parseInt(c[0]), Integer.parseInt(c[1]), Integer.parseInt(c[2]),
                new BigDecimal(c[3]), new BigDecimal(c[4]), Integer.parseInt(c[5]), LocalDate.parse(c[6]),
                new BigDecimal(c[7]), new BigDecimal(c[8]), new BigDecimal(c[9]), EstadoPrestamo.desdeTexto(c[10]));
    }
}
