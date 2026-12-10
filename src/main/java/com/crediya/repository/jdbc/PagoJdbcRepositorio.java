package com.crediya.repository.jdbc;

import com.crediya.config.ConexionDB;
import com.crediya.model.Pago;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PagoJdbcRepositorio extends JdbcRepositorio<Pago> {

    public PagoJdbcRepositorio(ConexionDB conexionDB) {
        super(conexionDB);
    }

    @Override
    protected String tabla() {
        return "pagos";
    }

    @Override
    protected String[] columnas() {
        return new String[]{"prestamo_id", "fecha_pago", "monto"};
    }

    @Override
    protected void asignarParametros(PreparedStatement ps, Pago p) throws SQLException {
        ps.setInt(1, p.getPrestamoId());
        ps.setDate(2, Date.valueOf(p.getFechaPago()));
        ps.setBigDecimal(3, p.getMonto());
    }

    @Override
    protected Pago mapear(ResultSet rs) throws SQLException {
        return new Pago(rs.getInt("id"), rs.getInt("prestamo_id"), rs.getDate("fecha_pago").toLocalDate(),
                rs.getBigDecimal("monto"));
    }
}
