package com.crediya.repository.jdbc;

import com.crediya.config.ConexionDB;
import com.crediya.exception.EntidadNoEncontradaException;
import com.crediya.exception.PersistenciaException;
import com.crediya.model.Identificable;
import com.crediya.repository.Repositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Repositorio JDBC genérico (Template Method). Las subclases indican la tabla,
 * las columnas y cómo mapear la entidad ⇄ PreparedStatement/ResultSet.
 * Todas las consultas usan PreparedStatement (evita inyección SQL).
 */
public abstract class JdbcRepositorio<T extends Identificable> implements Repositorio<T> {

    private final ConexionDB conexionDB;

    protected JdbcRepositorio(ConexionDB conexionDB) {
        this.conexionDB = conexionDB;
    }

    protected abstract String tabla();

    /** Columnas sin incluir "id", en el mismo orden que {@link #asignarParametros}. */
    protected abstract String[] columnas();

    protected abstract void asignarParametros(PreparedStatement ps, T entidad) throws SQLException;

    protected abstract T mapear(ResultSet rs) throws SQLException;

    protected Connection conexion() {
        return conexionDB.getConexion();
    }

    private String marcadores(int n) {
        return String.join(",", Collections.nCopies(n, "?"));
    }

    @Override
    public T guardar(T entidad) {
        String sql = "INSERT INTO " + tabla() + " (" + String.join(",", columnas()) + ") VALUES ("
                + marcadores(columnas().length) + ")";
        try (PreparedStatement ps = conexion().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignarParametros(ps, entidad);
            ps.executeUpdate();
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                if (llaves.next()) {
                    entidad.setId(llaves.getInt(1));
                }
            }
            return entidad;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar en " + tabla(), e);
        }
    }

    /** Inserta conservando el id existente (migración archivo → MySQL). */
    public void importar(T entidad) {
        String sql = "INSERT INTO " + tabla() + " (" + String.join(",", columnas()) + ",id) VALUES ("
                + marcadores(columnas().length + 1) + ")";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            asignarParametros(ps, entidad);
            ps.setInt(columnas().length + 1, entidad.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al importar en " + tabla(), e);
        }
    }

    @Override
    public void actualizar(T entidad) {
        String asignaciones = Arrays.stream(columnas()).map(c -> c + "=?").collect(Collectors.joining(","));
        String sql = "UPDATE " + tabla() + " SET " + asignaciones + " WHERE id=?";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            asignarParametros(ps, entidad);
            ps.setInt(columnas().length + 1, entidad.getId());
            if (ps.executeUpdate() == 0) {
                throw new EntidadNoEncontradaException(tabla(), entidad.getId());
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar " + tabla(), e);
        }
    }

    @Override
    public Optional<T> buscarPorId(int id) {
        String sql = "SELECT * FROM " + tabla() + " WHERE id=?";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar " + tabla(), e);
        }
    }

    @Override
    public List<T> listar() {
        String sql = "SELECT * FROM " + tabla() + " ORDER BY id";
        List<T> lista = new ArrayList<>();
        try (PreparedStatement ps = conexion().prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar " + tabla(), e);
        }
    }
}
