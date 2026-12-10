package com.crediya.repository.jdbc;

import com.crediya.config.ConexionDB;
import com.crediya.model.Cliente;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ClienteJdbcRepositorio extends JdbcRepositorio<Cliente> {

    public ClienteJdbcRepositorio(ConexionDB conexionDB) {
        super(conexionDB);
    }

    @Override
    protected String tabla() {
        return "clientes";
    }

    @Override
    protected String[] columnas() {
        return new String[]{"nombre", "documento", "correo", "telefono"};
    }

    @Override
    protected void asignarParametros(PreparedStatement ps, Cliente c) throws SQLException {
        ps.setString(1, c.getNombre());
        ps.setString(2, c.getDocumento());
        ps.setString(3, c.getCorreo());
        ps.setString(4, c.getTelefono());
    }

    @Override
    protected Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(rs.getInt("id"), rs.getString("nombre"), rs.getString("documento"),
                rs.getString("correo"), rs.getString("telefono"));
    }
}
