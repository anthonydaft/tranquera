// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa;

import java.io.IOException;
import java.io.InputStream;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Configuracion de la conexion a SQL Server, en el archivo sqlserver.properties (junto al .jar).
 * Se puede editar con el Bloc de notas o desde el boton "Base de datos" del programa.
 */
public final class ConfigSqlServer {

    public static final Path ARCHIVO = Paths.get("sqlserver.properties");
    private static final Properties props = new Properties();

    static {
        props.setProperty("servidor", "localhost");
        props.setProperty("instancia", "SQLEXPRESS");
        props.setProperty("puerto", "");
        props.setProperty("baseDatos", "Tranquera");
        props.setProperty("usuario", "sa");
        props.setProperty("clave", "");
        props.setProperty("encrypt", "true");
        props.setProperty("trustServerCertificate", "true");
        props.setProperty("timeoutSegundos", "5");
        props.setProperty("url", "");
        if (Files.exists(ARCHIVO)) {
            try (InputStream in = Files.newInputStream(ARCHIVO)) {
                props.load(in);
            } catch (IOException e) {
                System.err.println("No se pudo leer sqlserver.properties: " + e.getMessage());
            }
        } else {
            guardar();
        }
    }

    private ConfigSqlServer() { }

    public static String get(String clave) {
        return props.getProperty(clave, "").trim();
    }

    public static void set(String clave, String valor) {
        props.setProperty(clave, valor == null ? "" : valor.trim());
    }

    /**
     * Arma la URL JDBC. Si en el archivo se escribio "url=", se usa tal cual.
     * Ej: jdbc:sqlserver://localhost\SQLEXPRESS;databaseName=Tranquera;encrypt=true;...
     */
    public static String url(boolean conBase) {
        String manual = get("url");
        if (!manual.isEmpty()) {
            return manual;
        }
        StringBuilder u = new StringBuilder("jdbc:sqlserver://").append(get("servidor"));
        if (!get("instancia").isEmpty()) {
            u.append('\\').append(get("instancia"));
        }
        if (!get("puerto").isEmpty()) {
            u.append(':').append(get("puerto"));
        }
        if (conBase && !get("baseDatos").isEmpty()) {
            u.append(";databaseName=").append(get("baseDatos"));
        }
        u.append(";encrypt=").append(get("encrypt").isEmpty() ? "true" : get("encrypt"));
        u.append(";trustServerCertificate=").append(get("trustServerCertificate").isEmpty() ? "true" : get("trustServerCertificate"));
        u.append(";loginTimeout=").append(get("timeoutSegundos").isEmpty() ? "5" : get("timeoutSegundos"));
        u.append(";applicationName=Tranquera");
        return u.toString();
    }

    /** Guarda el archivo con comentarios explicativos (no se pierden al guardar desde el programa). */
    public static void guardar() {
        String texto = "# ==========================================================\n"
                + "#  Conexion a SQL Server - Sistema Playa de Estacionamiento\n"
                + "#  Para usarlo: en config.properties poner almacenamiento=SQLSERVER\n"
                + "#  (o elegir \"SQL Server\" en el boton \"Base de datos\" del programa)\n"
                + "# ==========================================================\n\n"
                + "# Nombre o IP de la PC donde esta SQL Server (localhost = esta misma PC)\n"
                + "servidor=" + escapar(get("servidor")) + "\n\n"
                + "# Instancia con nombre (SQL Server Express suele ser SQLEXPRESS). Vacio = instancia por defecto\n"
                + "instancia=" + escapar(get("instancia")) + "\n\n"
                + "# Puerto TCP. Vacio = automatico (requiere el servicio SQL Server Browser). Normalmente 1433\n"
                + "puerto=" + escapar(get("puerto")) + "\n\n"
                + "# Base de datos (el programa la puede crear con el boton \"Crear base y tablas\")\n"
                + "baseDatos=" + escapar(get("baseDatos")) + "\n\n"
                + "# Usuario y clave de SQL Server (autenticacion SQL Server, no de Windows)\n"
                + "usuario=" + escapar(get("usuario")) + "\n"
                + "clave=" + escapar(get("clave")) + "\n\n"
                + "# Seguridad de la conexion (true/false)\n"
                + "encrypt=" + escapar(get("encrypt")) + "\n"
                + "trustServerCertificate=" + escapar(get("trustServerCertificate")) + "\n\n"
                + "# Segundos de espera al conectar\n"
                + "timeoutSegundos=" + escapar(get("timeoutSegundos")) + "\n\n"
                + "# Avanzado: URL JDBC completa. Si se llena, se ignoran los datos de arriba\n"
                + "url=" + escapar(get("url")) + "\n";
        try (Writer w = Files.newBufferedWriter(ARCHIVO, StandardCharsets.ISO_8859_1)) {
            w.write(texto);
        } catch (IOException e) {
            System.err.println("No se pudo guardar sqlserver.properties: " + e.getMessage());
        }
    }

    /** Escapa un valor para el formato .properties (barras invertidas, acentos, etc.). */
    private static String escapar(String v) {
        StringBuilder s = new StringBuilder();
        for (int k = 0; k < v.length(); k++) {
            char c = v.charAt(k);
            if (c == '\\' || c == '=' || c == ':' || c == '#' || c == '!' || (c == ' ' && k == 0)) {
                s.append('\\').append(c);
            } else if (c < 0x20 || c > 0x7e) {
                s.append(String.format("\\u%04x", (int) c));
            } else {
                s.append(c);
            }
        }
        return s.toString();
    }
}
