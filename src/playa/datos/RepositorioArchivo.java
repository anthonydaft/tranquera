// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.datos;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import playa.Config;
import playa.modelo.Ingreso;
import playa.modelo.TipoVehiculo;

/**
 * Guarda los registros en data/ingresos.csv.
 * No necesita instalar base de datos: ideal para empezar o para una sola PC.
 */
public class RepositorioArchivo implements Repositorio {

    private static final String CABECERA =
            "id;placa;tipo;tarifa;fecha_ingreso;fecha_salida;horas;total;estado;nro_boleta";

    private final Path carpeta = Paths.get("data");
    private final Path archivo = carpeta.resolve("ingresos.csv");
    private final List<Ingreso> registros = new ArrayList<>();

    public RepositorioArchivo() throws DatosException {
        cargar();
    }

    // ---------------------------------------------------------------- tipos

    @Override
    public List<TipoVehiculo> listarTipos() throws DatosException {
        List<TipoVehiculo> tipos = new ArrayList<>();
        for (String par : Config.get("tarifas").split(";")) {
            String[] p = par.split("=");
            if (p.length == 2 && !p[0].trim().isEmpty()) {
                try {
                    tipos.add(new TipoVehiculo(p[0], new BigDecimal(p[1].trim())));
                } catch (NumberFormatException e) {
                    throw new DatosException("Tarifa mal escrita en config.properties: " + par);
                }
            }
        }
        if (tipos.isEmpty()) {
            throw new DatosException("No hay tarifas en config.properties");
        }
        return tipos;
    }

    // ------------------------------------------------------------- ingresos

    @Override
    public synchronized void insertarIngreso(Ingreso ingreso) throws DatosException {
        int max = 0;
        for (Ingreso i : registros) {
            max = Math.max(max, i.getId());
        }
        ingreso.setId(max + 1);
        registros.add(ingreso);
        guardar();
    }

    @Override
    public synchronized void actualizarIngreso(Ingreso ingreso) throws DatosException {
        for (int k = 0; k < registros.size(); k++) {
            if (registros.get(k).getId() == ingreso.getId()) {
                registros.set(k, ingreso);
                guardar();
                return;
            }
        }
        throw new DatosException("No existe el ingreso " + ingreso.getId());
    }

    @Override
    public synchronized Ingreso buscarPorId(int id) {
        for (Ingreso i : registros) {
            if (i.getId() == id) {
                return i;
            }
        }
        return null;
    }

    @Override
    public synchronized Ingreso buscarEnPlayaPorPlaca(String placa) {
        for (Ingreso i : registros) {
            if (i.estaEnPlaya() && i.getPlaca().equalsIgnoreCase(placa)) {
                return i;
            }
        }
        return null;
    }

    @Override
    public synchronized List<Ingreso> listarEnPlaya() {
        List<Ingreso> lista = new ArrayList<>();
        for (Ingreso i : registros) {
            if (i.estaEnPlaya()) {
                lista.add(i);
            }
        }
        return lista;
    }

    @Override
    public synchronized List<Ingreso> listarSalidasDelDia(LocalDate dia) {
        List<Ingreso> lista = new ArrayList<>();
        for (Ingreso i : registros) {
            if (!i.estaEnPlaya() && i.getFechaSalida() != null
                    && i.getFechaSalida().toLocalDate().equals(dia)) {
                lista.add(i);
            }
        }
        return lista;
    }

    @Override
    public synchronized List<Ingreso> listarEntre(LocalDate desde, LocalDate hasta) {
        List<Ingreso> lista = new ArrayList<>();
        for (Ingreso i : registros) {
            if (dentro(i.getFechaIngreso(), desde, hasta) || dentro(i.getFechaSalida(), desde, hasta)) {
                lista.add(i);
            }
        }
        return lista;
    }

    private static boolean dentro(LocalDateTime f, LocalDate desde, LocalDate hasta) {
        if (f == null) {
            return false;
        }
        LocalDate d = f.toLocalDate();
        return !d.isBefore(desde) && !d.isAfter(hasta);
    }

    @Override
    public synchronized int siguienteNumeroBoleta() {
        int max = 0;
        for (Ingreso i : registros) {
            String b = i.getNroBoleta();
            if (b != null && b.contains("-")) {
                try {
                    max = Math.max(max, Integer.parseInt(b.substring(b.indexOf('-') + 1)));
                } catch (NumberFormatException ignorar) {
                    // boleta con formato raro: se ignora
                }
            }
        }
        return max + 1;
    }

    // ------------------------------------------------------ lectura/escritura

    private void cargar() throws DatosException {
        registros.clear();
        if (!Files.exists(archivo)) {
            return;
        }
        try {
            List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
            for (int n = 1; n < lineas.size(); n++) {      // n=0 es la cabecera
                String linea = lineas.get(n).trim();
                if (linea.isEmpty()) {
                    continue;
                }
                String[] c = linea.split(";", -1);
                Ingreso i = new Ingreso();
                i.setId(Integer.parseInt(c[0]));
                i.setPlaca(c[1]);
                i.setTipo(c[2]);
                i.setTarifaHora(new BigDecimal(c[3]));
                i.setFechaIngreso(LocalDateTime.parse(c[4]));
                i.setFechaSalida(c[5].isEmpty() ? null : LocalDateTime.parse(c[5]));
                i.setHoras(c[6].isEmpty() ? 0 : Integer.parseInt(c[6]));
                i.setTotal(c[7].isEmpty() ? null : new BigDecimal(c[7]));
                i.setEstado(c[8]);
                i.setNroBoleta(c[9].isEmpty() ? null : c[9]);
                registros.add(i);
            }
        } catch (IOException | RuntimeException e) {
            throw new DatosException("No se pudo leer " + archivo.toAbsolutePath(), e);
        }
    }

    private void guardar() throws DatosException {
        List<String> lineas = new ArrayList<>();
        lineas.add(CABECERA);
        for (Ingreso i : registros) {
            lineas.add(i.getId() + ";" + i.getPlaca() + ";" + i.getTipo() + ";"
                    + i.getTarifaHora().toPlainString() + ";" + i.getFechaIngreso() + ";"
                    + (i.getFechaSalida() == null ? "" : i.getFechaSalida()) + ";"
                    + (i.getHoras() == 0 ? "" : i.getHoras()) + ";"
                    + (i.getTotal() == null ? "" : i.getTotal().toPlainString()) + ";"
                    + i.getEstado() + ";"
                    + (i.getNroBoleta() == null ? "" : i.getNroBoleta()));
        }
        try {
            Files.createDirectories(carpeta);
            // Se escribe primero un temporal y luego se reemplaza: si se va la luz
            // a mitad de la escritura, el archivo original no se corrompe.
            Path temporal = carpeta.resolve("ingresos.tmp");
            Files.write(temporal, lineas, StandardCharsets.UTF_8);
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new DatosException("No se pudo guardar en " + archivo.toAbsolutePath(), e);
        }
    }
}
