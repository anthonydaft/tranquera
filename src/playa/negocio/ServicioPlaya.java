// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.negocio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import playa.Config;
import playa.datos.DatosException;
import playa.datos.Repositorio;
import playa.modelo.Ingreso;
import playa.modelo.TipoVehiculo;

/** Reglas del negocio: ingreso, busqueda, calculo y salida. */
public class ServicioPlaya {

    private final Repositorio repo;

    public ServicioPlaya(Repositorio repo) {
        this.repo = repo;
    }

    public List<TipoVehiculo> listarTipos() throws DatosException {
        return repo.listarTipos();
    }

    // ------------------------------------------------------------------ placa

    /**
     * Pone la placa en mayusculas, quita espacios y agrega el guion si falta
     * (ALM625 -> ALM-625). Devuelve null si el formato no es valido.
     */
    public static String normalizarPlaca(String texto) {
        if (texto == null) {
            return null;
        }
        String p = texto.trim().toUpperCase().replace(" ", "");
        if (p.length() == 6 && !p.contains("-")) {
            p = p.substring(0, 3) + "-" + p.substring(3);
        }
        // Formatos peruanos: ABC-123, A1B-234, motos 1234-AB / AB-1234
        if (!p.matches("[A-Z0-9]{2,4}-?[A-Z0-9]{2,4}") || p.replace("-", "").length() < 5) {
            return null;
        }
        return p;
    }

    // ---------------------------------------------------------------- ingreso

    public Ingreso registrarIngreso(String placaTexto, TipoVehiculo tipo) throws DatosException, NegocioException {
        String placa = normalizarPlaca(placaTexto);
        if (placa == null) {
            throw new NegocioException("La placa \"" + placaTexto + "\" no es valida.\nEjemplo: ALM-625");
        }
        if (tipo == null) {
            throw new NegocioException("Seleccione el tipo de vehiculo.");
        }
        Ingreso existente = repo.buscarEnPlayaPorPlaca(placa);
        if (existente != null) {
            throw new NegocioException("La placa " + placa + " ya esta dentro de la playa\n"
                    + "(ticket " + existente.getCodigoTicket() + ", ingreso "
                    + Formato.fechaHora(existente.getFechaIngreso()) + ").");
        }
        Ingreso i = new Ingreso();
        i.setPlaca(placa);
        i.setTipo(tipo.getNombre());
        i.setTarifaHora(tipo.getTarifaHora());
        i.setFechaIngreso(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        i.setEstado(Ingreso.EN_PLAYA);
        repo.insertarIngreso(i);
        return i;
    }

    // ---------------------------------------------------------------- busqueda

    /**
     * Busca por codigo de ticket (lo que manda el escaner: solo numeros)
     * o por placa (lo que escribe el operador).
     */
    public Ingreso buscarParaSalida(String texto) throws DatosException, NegocioException {
        String t = texto == null ? "" : texto.trim().toUpperCase();
        if (t.isEmpty()) {
            throw new NegocioException("Escanee el ticket o escriba la placa.");
        }
        Ingreso i;
        if (t.matches("\\d{1,9}")) {
            i = repo.buscarPorId(Integer.parseInt(t));
            if (i == null) {
                throw new NegocioException("No existe el ticket " + t + ".");
            }
            if (!i.estaEnPlaya()) {
                throw new NegocioException("El ticket " + t + " (placa " + i.getPlaca()
                        + ") ya fue cobrado.\nBoleta " + i.getNroBoleta() + " - "
                        + Formato.fechaHora(i.getFechaSalida()));
            }
        } else {
            String placa = normalizarPlaca(t);
            i = placa == null ? null : repo.buscarEnPlayaPorPlaca(placa);
            if (i == null) {
                throw new NegocioException("No hay ningun vehiculo con placa " + t + " dentro de la playa.");
            }
        }
        return i;
    }

    /** Calcula horas y total a la hora actual, SIN guardar (para mostrar en pantalla). */
    public void calcularCobro(Ingreso i) {
        LocalDateTime ahora = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        int horas = CalculadoraCobro.calcularHoras(i.getFechaIngreso(), ahora,
                Config.getInt("cobro.toleranciaMinutos", 0));
        i.setFechaSalida(ahora);
        i.setHoras(horas);
        i.setTotal(CalculadoraCobro.calcularTotal(i.getTarifaHora(), horas));
    }

    // ----------------------------------------------------------------- salida

    /** Cierra el registro, genera el numero de boleta y guarda. */
    public Ingreso confirmarSalida(Ingreso i) throws DatosException, NegocioException {
        if (!i.estaEnPlaya()) {
            throw new NegocioException("Este vehiculo ya fue cobrado.");
        }
        calcularCobro(i);   // se recalcula al momento exacto de cobrar
        i.setNroBoleta(String.format("B001-%06d", repo.siguienteNumeroBoleta()));
        i.setEstado(Ingreso.RETIRADO);
        repo.actualizarIngreso(i);
        return i;
    }

    // ---------------------------------------------------------------- reportes

    public List<Ingreso> listarEnPlaya() throws DatosException {
        return repo.listarEnPlaya();
    }

    public List<Ingreso> listarSalidasDelDia(LocalDate dia) throws DatosException {
        return repo.listarSalidasDelDia(dia);
    }

    public List<Ingreso> listarEntre(LocalDate desde, LocalDate hasta) throws DatosException {
        return repo.listarEntre(desde, hasta);
    }

    /** Nombre del lugar donde se guardan los datos, para mostrarlo en pantalla. */
    public String descripcionAlmacen() {
        if (repo instanceof playa.datos.RepositorioSQLServer) {
            return "SQL Server (" + playa.ConfigSqlServer.get("servidor")
                    + (playa.ConfigSqlServer.get("instancia").isEmpty() ? "" : "\\" + playa.ConfigSqlServer.get("instancia"))
                    + " / " + playa.ConfigSqlServer.get("baseDatos") + ")";
        }
        if (repo instanceof playa.datos.RepositorioMySQL) {
            return "MySQL";
        }
        return "Archivo local (data/ingresos.csv)";
    }

    public static BigDecimal sumarTotales(List<Ingreso> lista) {
        BigDecimal suma = BigDecimal.ZERO.setScale(2);
        for (Ingreso i : lista) {
            if (i.getTotal() != null) {
                suma = suma.add(i.getTotal());
            }
        }
        return suma;
    }
}
