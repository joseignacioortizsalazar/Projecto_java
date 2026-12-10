package com.crediya.repository;

import com.crediya.model.Identificable;

import java.util.List;
import java.util.Optional;

/**
 * Contrato genérico de persistencia (patrón Repository).
 * Los servicios dependen de esta abstracción y no de archivos o JDBC (principio D de SOLID).
 */
public interface Repositorio<T extends Identificable> {

    /** Inserta la entidad y le asigna id si no lo tiene. */
    T guardar(T entidad);

    void actualizar(T entidad);

    Optional<T> buscarPorId(int id);

    List<T> listar();
}
