package com.crediya.repository;

import com.crediya.config.AppConfig;
import com.crediya.config.ConexionDB;
import com.crediya.exception.CrediYaException;
import com.crediya.model.Cliente;
import com.crediya.model.Empleado;
import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import com.crediya.repository.archivo.ClienteArchivoRepositorio;
import com.crediya.repository.archivo.EmpleadoArchivoRepositorio;
import com.crediya.repository.archivo.PagoArchivoRepositorio;
import com.crediya.repository.archivo.PrestamoArchivoRepositorio;
import com.crediya.repository.jdbc.ClienteJdbcRepositorio;
import com.crediya.repository.jdbc.EmpleadoJdbcRepositorio;
import com.crediya.repository.jdbc.PagoJdbcRepositorio;
import com.crediya.repository.jdbc.PrestamoJdbcRepositorio;

import java.nio.file.Path;

/**
 * Patrón Factory: decide qué implementación de repositorio usar.
 * Con MySQL disponible → {@link RepositorioDual} (BD + archivo); si no → solo archivo.
 */
public final class RepositorioFactory {

    public enum Modo { MYSQL_Y_ARCHIVO, SOLO_ARCHIVO }

    private final Modo modo;
    private final String detalleModo;
    private final Repositorio<Empleado> empleados;
    private final Repositorio<Cliente> clientes;
    private final Repositorio<Prestamo> prestamos;
    private final Repositorio<Pago> pagos;

    private RepositorioFactory(Modo modo, String detalleModo, Repositorio<Empleado> empleados,
                               Repositorio<Cliente> clientes, Repositorio<Prestamo> prestamos, Repositorio<Pago> pagos) {
        this.modo = modo;
        this.detalleModo = detalleModo;
        this.empleados = empleados;
        this.clientes = clientes;
        this.prestamos = prestamos;
        this.pagos = pagos;
    }

    public static RepositorioFactory crear(AppConfig config) {
        Path dir = config.directorioDatos();
        var empArchivo = new EmpleadoArchivoRepositorio(dir);
        var cliArchivo = new ClienteArchivoRepositorio(dir);
        var preArchivo = new PrestamoArchivoRepositorio(dir);
        var pagArchivo = new PagoArchivoRepositorio(dir);

        if (!config.dbHabilitada()) {
            return new RepositorioFactory(Modo.SOLO_ARCHIVO, "MySQL deshabilitado en config.properties",
                    empArchivo, cliArchivo, preArchivo, pagArchivo);
        }
        try {
            ConexionDB db = ConexionDB.inicializar(config);
            db.getConexion();
            if (config.dbCrearEsquema()) {
                db.ejecutarScript(config.scriptEsquema());
            }
            // El orden importa por las llaves foráneas.
            var emp = new RepositorioDual<>(new EmpleadoJdbcRepositorio(db), empArchivo);
            var cli = new RepositorioDual<>(new ClienteJdbcRepositorio(db), cliArchivo);
            var pre = new RepositorioDual<>(new PrestamoJdbcRepositorio(db), preArchivo);
            var pag = new RepositorioDual<>(new PagoJdbcRepositorio(db), pagArchivo);
            int migrados = emp.sincronizar() + cli.sincronizar() + pre.sincronizar() + pag.sincronizar();
            String detalle = config.dbUrl() + (migrados > 0 ? " (" + migrados + " registros migrados desde archivos)" : "");
            return new RepositorioFactory(Modo.MYSQL_Y_ARCHIVO, detalle, emp, cli, pre, pag);
        } catch (CrediYaException e) {
            return new RepositorioFactory(Modo.SOLO_ARCHIVO, e.getMessage(),
                    empArchivo, cliArchivo, preArchivo, pagArchivo);
        }
    }

    public Modo getModo() {
        return modo;
    }

    public String getDetalleModo() {
        return detalleModo;
    }

    public Repositorio<Empleado> empleados() {
        return empleados;
    }

    public Repositorio<Cliente> clientes() {
        return clientes;
    }

    public Repositorio<Prestamo> prestamos() {
        return prestamos;
    }

    public Repositorio<Pago> pagos() {
        return pagos;
    }
}
