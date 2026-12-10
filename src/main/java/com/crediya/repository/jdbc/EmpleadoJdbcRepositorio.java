package com.crediya.repository.jdbc;

import com.crediya.config.ConexionDB;
import com.crediya.model.Empleado;
import com.crediya.model.RolEmpleado;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EmpleadoJdbcRepositorio extends JdbcRepositorio<Empleado> {

    public EmpleadoJdbcRepositorio(ConexionDB conexionDB) {
        super(conexionDB);
    }

    @Override
    protected String tabla() {
        return "empleados";
    }

    @Override
    protected String[] columnas() {
        return new String[]{"nombre", "documento", "rol", "correo", "salario"};
    }

    @Override
    protected void asignarParametros(PreparedStatement ps, Empleado e) throws SQLException {
        ps.setString(1, e.getNombre());
        ps.setString(2, e.getDocumento());
        ps.setString(3, e.getRol().name());
        ps.setString(4, e.getCorreo());
        ps.setBigDecimal(5, e.getSalario());
    }

    @Override
    protected Empleado mapear(ResultSet rs) throws SQLException {
        return new Empleado(rs.getInt("id"), rs.getString("nombre"), rs.getString("documento"),
                RolEmpleado.desdeTexto(rs.getString("rol")), rs.getString("correo"), rs.getBigDecimal("salario"));
    }
}
