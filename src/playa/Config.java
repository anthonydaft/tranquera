// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Lee la configuracion desde config.properties (junto al .jar).
 * Si el archivo no existe, se crea con valores por defecto.
 */
public final class Config {

    private static final Path ARCHIVO = Paths.get("config.properties");
    private static final Properties props = new Properties();

    static {
        // Valores por defecto
        props.setProperty("playa.nombre", "MI PLAYA");
        props.setProperty("playa.direccion", "");
        props.setProperty("playa.ruc", "");
        props.setProperty("playa.telefono", "");

        // ARCHIVO = guarda en carpeta data/ (no necesita instalar nada)
        // MYSQL   = usa la base de datos (ver sql/playa.sql y agregar el driver)
        props.setProperty("almacenamiento", "ARCHIVO");
        props.setProperty("mysql.url", "jdbc:mysql://localhost:3306/playa?useSSL=false&serverTimezone=America/Lima");
        props.setProperty("mysql.usuario", "root");
        props.setProperty("mysql.clave", "");

        // Impresora termica (nombre como aparece en Windows: Dispositivos e impresoras)
        props.setProperty("impresora.habilitada", "true");
        props.setProperty("impresora.nombre", "POS-58");
        // 32 caracteres = papel 58 mm ; 48 caracteres = papel 80 mm
        props.setProperty("impresora.columnas", "32");
        props.setProperty("impresora.cortar", "true");
        props.setProperty("impresora.mostrarVistaPrevia", "true");

        // Cobro: toda fraccion de hora se cobra como hora completa (minimo 1 hora).
        // Tolerancia: minutos extra que NO se cobran (0 = sin tolerancia).
        props.setProperty("cobro.toleranciaMinutos", "0");

        // Tarifas por hora (S/)
        props.setProperty("tarifas", "MOTO=2.50;AUTO=4.50;CAMIONETA=7.50;COMBI=9.50;BUS=12.00");

        if (Files.exists(ARCHIVO)) {
            try (InputStream in = new FileInputStream(ARCHIVO.toFile())) {
                props.load(in);
            } catch (IOException e) {
                System.err.println("No se pudo leer config.properties: " + e.getMessage());
            }
        } else {
            guardar();
        }
    }

    private Config() { }

    public static String get(String clave) {
        return props.getProperty(clave, "").trim();
    }

    public static int getInt(String clave, int defecto) {
        try {
            return Integer.parseInt(get(clave));
        } catch (NumberFormatException e) {
            return defecto;
        }
    }

    public static boolean getBool(String clave) {
        return Boolean.parseBoolean(get(clave));
    }

    public static void set(String clave, String valor) {
        props.setProperty(clave, valor);
    }

    /**
     * Guarda los valores. Si el archivo ya existe, solo cambia las lineas "clave=valor"
     * y conserva los comentarios; las claves nuevas se agregan al final.
     */
    public static void guardar() {
        if (!Files.exists(ARCHIVO)) {
            try (OutputStream out = new FileOutputStream(ARCHIVO.toFile())) {
                props.store(out, "Configuracion - Sistema Playa de Estacionamiento");
            } catch (IOException e) {
                System.err.println("No se pudo guardar config.properties: " + e.getMessage());
            }
            return;
        }
        try {
            java.util.List<String> lineas = Files.readAllLines(ARCHIVO, java.nio.charset.StandardCharsets.ISO_8859_1);
            java.util.Set<String> escritas = new java.util.HashSet<>();
            for (int k = 0; k < lineas.size(); k++) {
                String l = lineas.get(k).trim();
                int igual = l.indexOf('=');
                if (l.isEmpty() || l.startsWith("#") || l.startsWith("!") || igual <= 0) {
                    continue;
                }
                String clave = l.substring(0, igual).trim();
                if (props.containsKey(clave)) {
                    lineas.set(k, clave + "=" + escapar(props.getProperty(clave)));
                    escritas.add(clave);
                }
            }
            for (String clave : new java.util.TreeSet<>(props.stringPropertyNames())) {
                if (!escritas.contains(clave)) {
                    lineas.add(clave + "=" + escapar(props.getProperty(clave)));
                }
            }
            Files.write(ARCHIVO, lineas, java.nio.charset.StandardCharsets.ISO_8859_1);
        } catch (IOException e) {
            System.err.println("No se pudo guardar config.properties: " + e.getMessage());
        }
    }

    /** Escapa un valor al formato .properties (barras, acentos y espacios iniciales). */
    private static String escapar(String v) {
        StringBuilder s = new StringBuilder();
        for (int k = 0; k < v.length(); k++) {
            char c = v.charAt(k);
            if (c == '\\' || (c == ' ' && k == 0)) {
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
