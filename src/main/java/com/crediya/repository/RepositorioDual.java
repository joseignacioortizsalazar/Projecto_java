package com.crediya.repository;

import com.crediya.model.Identificable;
import com.crediya.repository.archivo.ArchivoRepositorio;
import com.crediya.repository.jdbc.JdbcRepositorio;

import java.util.List;
import java.util.Optional;

/**
 * Persiste en MySQL (fuente principal) y replica cada cambio en el archivo de texto.
 * Las lecturas se hacen siempre desde MySQL.
 */
public class RepositorioDual<T extends Identificable> implements Repositorio<T> {

    private final JdbcRepositorio<T> principal;
    private final ArchivoRepositorio<T> espejo;

    public RepositorioDual(JdbcRepositorio<T> principal, ArchivoRepositorio<T> espejo) {
        this.principal = principal;
        this.espejo = espejo;
    }

    /**
     * Al iniciar: si la tabla está vacía pero el archivo tiene datos (por ejemplo, se trabajó
     * sin base de datos), se migran los registros a MySQL; en otro caso el archivo se
     * regenera a partir de MySQL.
     *
     * @return número de registros migrados del archivo a MySQL
     */
    public int sincronizar() {
        List<T> enBD = principal.listar();
        List<T> enArchivo = espejo.listar();
        if (enBD.isEmpty() && !enArchivo.isEmpty()) {
            enArchivo.forEach(principal::importar);
            return enArchivo.size();
        }
        espejo.reemplazarTodo(enBD);
        return 0;
    }

    @Override
    public T guardar(T entidad) {
        T guardada = principal.guardar(entidad); // MySQL asigna el id
        espejo.guardar(guardada);                 // el archivo respeta ese id
        return guardada;
    }

    @Override
    public void actualizar(T entidad) {
        principal.actualizar(entidad);
        espejo.guardar(entidad);
    }

    @Override
    public Optional<T> buscarPorId(int id) {
        return principal.buscarPorId(id);
    }

    @Override
    public List<T> listar() {
        return principal.listar();
    }
}
