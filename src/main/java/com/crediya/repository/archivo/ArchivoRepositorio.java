package com.crediya.repository.archivo;

import com.crediya.exception.EntidadNoEncontradaException;
import com.crediya.exception.PersistenciaException;
import com.crediya.model.Identificable;
import com.crediya.repository.Repositorio;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Repositorio sobre archivo de texto plano (una línea por registro, campos separados por ';').
 * Mantiene los datos en un Map en memoria y reescribe el archivo en cada cambio.
 * Patrón Template Method: las subclases solo definen cómo convertir entidad ⇄ línea.
 */
public abstract class ArchivoRepositorio<T extends Identificable> implements Repositorio<T> {

    protected static final String SEP = ";";

    private final Path archivo;
    private final Map<Integer, T> datos = new TreeMap<>();

    protected ArchivoRepositorio(Path directorio, String nombreArchivo) {
        this.archivo = directorio.resolve(nombreArchivo);
        cargar();
    }

    protected abstract String encabezado();

    protected abstract String aLinea(T entidad);

    protected abstract T desdeCampos(String[] campos);

    private void cargar() {
        try {
            Files.createDirectories(archivo.getParent());
            if (!Files.exists(archivo)) {
                escribir();
                return;
            }
            List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
            for (int i = 0; i < lineas.size(); i++) {
                String linea = lineas.get(i).strip();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                try {
                    T entidad = desdeCampos(linea.split(SEP, -1));
                    datos.put(entidad.getId(), entidad);
                } catch (RuntimeException e) {
                    System.err.printf("⚠ %s línea %d ignorada (formato inválido): %s%n", archivo, i + 1, linea);
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer " + archivo, e);
        }
    }

    private void escribir() {
        try (BufferedWriter w = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            w.write("# " + encabezado());
            w.newLine();
            for (T entidad : datos.values()) {
                w.write(aLinea(entidad));
                w.newLine();
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo escribir " + archivo, e);
        }
    }

    private int siguienteId() {
        return datos.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
    }

    /** Si la entidad ya trae id (p. ej. asignado por MySQL) se respeta; si no, se genera. */
    @Override
    public synchronized T guardar(T entidad) {
        if (entidad.getId() <= 0) {
            entidad.setId(siguienteId());
        }
        datos.put(entidad.getId(), entidad);
        escribir();
        return entidad;
    }

    @Override
    public synchronized void actualizar(T entidad) {
        if (!datos.containsKey(entidad.getId())) {
            throw new EntidadNoEncontradaException(entidad.getClass().getSimpleName(), entidad.getId());
        }
        datos.put(entidad.getId(), entidad);
        escribir();
    }

    @Override
    public Optional<T> buscarPorId(int id) {
        return Optional.ofNullable(datos.get(id));
    }

    @Override
    public List<T> listar() {
        return new ArrayList<>(datos.values());
    }

    /** Sustituye todo el contenido (usado para sincronizar el archivo con MySQL). */
    public synchronized void reemplazarTodo(Collection<T> entidades) {
        datos.clear();
        entidades.forEach(e -> datos.put(e.getId(), e));
        escribir();
    }

    public Path getArchivo() {
        return archivo;
    }
}
