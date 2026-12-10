package com.crediya.config;

import com.crediya.exception.PersistenciaException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Lee config/config.properties. Cada clave puede sobrescribirse con una
 * propiedad del sistema, por ejemplo: java -Ddb.password=otra ...
 */
public class AppConfig {

    private final Properties props = new Properties();

    public AppConfig(Path archivo) {
        if (Files.exists(archivo)) {
            try (InputStream in = Files.newInputStream(archivo)) {
                props.load(in);
            } catch (IOException e) {
                throw new PersistenciaException("No se pudo leer " + archivo, e);
            }
        }
    }

    public String get(String clave, String porDefecto) {
        return System.getProperty(clave, props.getProperty(clave, porDefecto)).trim();
    }

    public boolean getBoolean(String clave, boolean porDefecto) {
        return Boolean.parseBoolean(get(clave, String.valueOf(porDefecto)));
    }

    public String dbUrl() {
        return get("db.url", "jdbc:mysql://localhost:3306/crediya_db");
    }

    public String dbUsuario() {
        return get("db.usuario", "root");
    }

    public String dbPassword() {
        return get("db.password", "");
    }

    public boolean dbHabilitada() {
        return getBoolean("db.habilitada", true);
    }

    public boolean dbCrearEsquema() {
        return getBoolean("db.crear_esquema", true);
    }

    public Path directorioDatos() {
        return Path.of(get("datos.directorio", "data"));
    }

    public Path scriptEsquema() {
        return Path.of(get("db.script", "sql/crediya_db.sql"));
    }
}
