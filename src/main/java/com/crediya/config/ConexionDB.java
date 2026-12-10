package com.crediya.config;

import com.crediya.exception.PersistenciaException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;

/**
 * Patrón Singleton: una única conexión JDBC compartida por los repositorios.
 * Si la conexión se cae, se reabre automáticamente en la siguiente llamada.
 */
public final class ConexionDB {

    private static ConexionDB instancia;

    private final String url;
    private final String usuario;
    private final String password;
    private Connection conexion;

    private ConexionDB(String url, String usuario, String password) {
        this.url = url;
        this.usuario = usuario;
        this.password = password;
    }

    public static synchronized ConexionDB inicializar(AppConfig config) {
        if (instancia == null) {
            instancia = new ConexionDB(config.dbUrl(), config.dbUsuario(), config.dbPassword());
        }
        return instancia;
    }

    public static ConexionDB getInstancia() {
        if (instancia == null) {
            throw new IllegalStateException("ConexionDB no ha sido inicializada.");
        }
        return instancia;
    }

    public synchronized Connection getConexion() {
        try {
            if (conexion == null || !conexion.isValid(2)) {
                conexion = DriverManager.getConnection(url, usuario, password);
            }
            return conexion;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectar a MySQL (" + url + ")", e);
        }
    }

    /**
     * Ejecuta el script de esquema (solo sentencias idempotentes: CREATE ... IF NOT EXISTS).
     * Se ignoran comentarios "--" y se separa por ';'.
     */
    public void ejecutarScript(Path script) {
        if (!Files.exists(script)) {
            return;
        }
        try {
            StringBuilder sb = new StringBuilder();
            for (String linea : Files.readAllLines(script)) {
                String l = linea.strip();
                if (!l.startsWith("--")) {
                    sb.append(linea).append('\n');
                }
            }
            try (Statement st = getConexion().createStatement()) {
                for (String sentencia : Arrays.stream(sb.toString().split(";"))
                        .map(String::strip).filter(s -> !s.isEmpty()).toList()) {
                    st.execute(sentencia);
                }
            }
        } catch (IOException | SQLException e) {
            throw new PersistenciaException("Error ejecutando el script " + script, e);
        }
    }

    public synchronized void cerrar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException ignored) {
            // se está cerrando la aplicación
        }
    }
}
