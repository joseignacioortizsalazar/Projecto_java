package com.crediya.repository.jdbc;

import com.crediya.config.ConexionDB;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Prestamo;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PrestamoJdbcRepositorio extends JdbcRepositorio<Prestamo> {

    public PrestamoJdbcRepositorio(ConexionDB conexionDB) {
        super(conexionDB);
    }

    @Override
    protected String tabla() {
        return "prestamos";
    }

    @Override
    protected String[] columnas() {
        return new String[]{"cliente_id", "empleado_id", "monto", "interes", "cuotas", "fecha_inicio",
                "monto_total", "valor_cuota", "saldo_pendiente", "estado"};
    }

    @Override
    protected void asignarParametros(PreparedStatement ps, Prestamo p) throws SQLException {
        ps.setInt(1, p.getClienteId());
        ps.setInt(2, p.getEmpleadoId());
        ps.setBigDecimal(3, p.getMonto());
        ps.setBigDecimal(4, p.getInteres());
        ps.setInt(5, p.getCuotas());
        ps.setDate(6, Date.valueOf(p.getFechaInicio()));
        ps.setBigDecimal(7, p.getMontoTotal());
        ps.setBigDecimal(8, p.getValorCuota());
        ps.setBigDecimal(9, p.getSaldoPendiente());
        ps.setString(10, p.getEstado().name());
    }

    @Override
    protected Prestamo mapear(ResultSet rs) throws SQLException {
        return new Prestamo(rs.getInt("id"), rs.getInt("cliente_id"), rs.getInt("empleado_id"),
                rs.getBigDecimal("monto"), rs.getBigDecimal("interes"), rs.getInt("cuotas"),
                rs.getDate("fecha_inicio").toLocalDate(), rs.getBigDecimal("monto_total"),
                rs.getBigDecimal("valor_cuota"), rs.getBigDecimal("saldo_pendiente"),
                EstadoPrestamo.desdeTexto(rs.getString("estado")));
    }
}
