// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.datos;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.DriverPropertyInfo;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import java.util.logging.Logger;

/**
 * Carga los drivers JDBC que esten en la carpeta lib/ (SQL Server, MySQL...).
 * Asi basta con copiar el .jar del driver en lib/: no hay que recompilar ni tocar el manifest.
 */
public final class Drivers {

    private static boolean cargados;

    private Drivers() { }

    public static synchronized void cargar() {
        if (cargados) {
            return;
        }
        cargados = true;
        File[] jars = new File("lib").listFiles((dir, nombre) -> nombre.toLowerCase().endsWith(".jar"));
        if (jars == null || jars.length == 0) {
            return;
        }
        List<URL> urls = new ArrayList<>();
        for (File f : jars) {
            try {
                urls.add(f.toURI().toURL());
            } catch (MalformedURLException ignorar) {
                // ruta rara: se omite
            }
        }
        URLClassLoader cl = new URLClassLoader(urls.toArray(new URL[0]), Drivers.class.getClassLoader());
        Iterator<Driver> it = ServiceLoader.load(Driver.class, cl).iterator();
        while (true) {
            try {
                if (!it.hasNext()) {
                    break;
                }
                Driver d = it.next();
                if (d.getClass().getClassLoader() == cl) {
                    DriverManager.registerDriver(new Envoltorio(d));
                }
            } catch (ServiceConfigurationError | SQLException | LinkageError e) {
                System.err.println("Driver omitido: " + e.getMessage());
            }
        }
    }

    /** DriverManager solo acepta drivers del classloader principal: este envoltorio lo resuelve. */
    private static final class Envoltorio implements Driver {
        private final Driver d;

        Envoltorio(Driver d) { this.d = d; }

        @Override public Connection connect(String url, Properties info) throws SQLException { return d.connect(url, info); }
        @Override public boolean acceptsURL(String url) throws SQLException { return d.acceptsURL(url); }
        @Override public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) throws SQLException {
            return d.getPropertyInfo(url, info);
        }
        @Override public int getMajorVersion() { return d.getMajorVersion(); }
        @Override public int getMinorVersion() { return d.getMinorVersion(); }
        @Override public boolean jdbcCompliant() { return d.jdbcCompliant(); }
        @Override public Logger getParentLogger() throws SQLFeatureNotSupportedException { return d.getParentLogger(); }
    }
}
