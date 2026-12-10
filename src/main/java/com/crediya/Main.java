package com.crediya;

import com.crediya.config.AppConfig;
import com.crediya.config.ConexionDB;
import com.crediya.repository.RepositorioFactory;
import com.crediya.service.ClienteService;
import com.crediya.service.EmpleadoService;
import com.crediya.service.PagoService;
import com.crediya.service.PrestamoService;
import com.crediya.service.ReporteService;
import com.crediya.service.calculo.CalculadoraInteres;
import com.crediya.service.calculo.InteresCompuesto;
import com.crediya.service.calculo.InteresSimple;
import com.crediya.ui.Consola;
import com.crediya.ui.menu.MenuClientes;
import com.crediya.ui.menu.MenuEmpleados;
import com.crediya.ui.menu.MenuPagos;
import com.crediya.ui.menu.MenuPrestamos;
import com.crediya.ui.menu.MenuPrincipal;
import com.crediya.ui.menu.MenuReportes;

import java.nio.file.Path;
import java.util.List;

/** Punto de entrada: arma las dependencias (inyección manual) y lanza el menú principal. */
public class Main {

    public static void main(String[] args) {
        Consola consola = new Consola();
        AppConfig config = new AppConfig(Path.of(args.length > 0 ? args[0] : "config/config.properties"));

        RepositorioFactory repos = RepositorioFactory.crear(config);
        if (repos.getModo() == RepositorioFactory.Modo.MYSQL_Y_ARCHIVO) {
            consola.exito("Conectado a MySQL: " + repos.getDetalleModo());
        } else {
            consola.error("MySQL no disponible: " + repos.getDetalleModo());
            consola.info("Se trabajará solo con archivos en '" + config.directorioDatos()
                    + "'. Al reconectar, los datos se migrarán a MySQL si las tablas están vacías.");
        }

        CalculadoraInteres calculadora = "frances".equalsIgnoreCase(config.get("prestamo.calculo", "simple"))
                ? new InteresCompuesto() : new InteresSimple();

        EmpleadoService empleados = new EmpleadoService(repos.empleados());
        ClienteService clientes = new ClienteService(repos.clientes());
        PrestamoService prestamos = new PrestamoService(repos.prestamos(), clientes, empleados, calculadora);
        PagoService pagos = new PagoService(repos.pagos(), prestamos);
        ReporteService reportes = new ReporteService(prestamos, clientes, empleados, pagos);

        String estado = repos.getModo() == RepositorioFactory.Modo.MYSQL_Y_ARCHIVO ? "MySQL + archivos" : "solo archivos";
        MenuPrincipal menu = new MenuPrincipal(consola, estado, List.of(
                new MenuEmpleados(consola, empleados),
                new MenuClientes(consola, clientes, prestamos),
                new MenuPrestamos(consola, prestamos, clientes, empleados),
                new MenuPagos(consola, pagos, prestamos, clientes),
                new MenuReportes(consola, reportes, clientes)));
        try {
            menu.ejecutar();
        } catch (Consola.FinDeEntradaException e) {
            consola.println("");
        } finally {
            if (repos.getModo() == RepositorioFactory.Modo.MYSQL_Y_ARCHIVO) {
                ConexionDB.getInstancia().cerrar();
            }
        }
        consola.println("¡Hasta pronto!");
    }
}
