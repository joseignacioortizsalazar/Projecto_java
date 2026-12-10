package com.crediya.repository.archivo;

import com.crediya.model.Pago;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;

public class PagoArchivoRepositorio extends ArchivoRepositorio<Pago> {

    public PagoArchivoRepositorio(Path directorio) {
        super(directorio, "pagos.txt");
    }

    @Override
    protected String encabezado() {
        return "id;prestamo_id;fecha_pago;monto";
    }

    @Override
    protected String aLinea(Pago p) {
        return String.join(SEP, String.valueOf(p.getId()), String.valueOf(p.getPrestamoId()),
                p.getFechaPago().toString(), p.getMonto().toPlainString());
    }

    @Override
    protected Pago desdeCampos(String[] c) {
        return new Pago(Integer.parseInt(c[0]), Integer.parseInt(c[1]), LocalDate.parse(c[2]), new BigDecimal(c[3]));
    }
}
