// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.reportes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import playa.datos.DatosException;
import playa.modelo.Ingreso;
import playa.modelo.TipoVehiculo;
import playa.negocio.ServicioPlaya;

/**
 * Datos de un reporte entre dos fechas:
 *  - detalle: vehiculos que ingresaron o salieron en el periodo
 *  - por tipo: ingresos, salidas cobradas, horas y total
 *  - por dia: ingresos, salidas cobradas y total
 * La caja (dinero) se cuenta por la FECHA DE SALIDA.
 */
public class DatosReporte {

    public static final int MAX_DIAS = 400;

    public final LocalDate desde;
    public final LocalDate hasta;
    public final List<Ingreso> detalle;
    public final List<Fila> porTipo = new ArrayList<>();
    public final List<Fila> porDia = new ArrayList<>();
    public final Fila total = new Fila("TOTAL");
    public int enPlaya;

    /** Una fila del resumen (por tipo o por dia). */
    public static class Fila {
        public final String nombre;
        public LocalDate dia;
        public int ingresos;
        public int salidas;
        public int horas;
        public BigDecimal monto = BigDecimal.ZERO.setScale(2);

        Fila(String nombre) {
            this.nombre = nombre;
        }
    }

    private DatosReporte(LocalDate desde, LocalDate hasta, List<Ingreso> detalle) {
        this.desde = desde;
        this.hasta = hasta;
        this.detalle = detalle;
    }

    public static DatosReporte generar(ServicioPlaya servicio, LocalDate desde, LocalDate hasta) throws DatosException {
        if (hasta.isBefore(desde)) {
            LocalDate t = desde;
            desde = hasta;
            hasta = t;
        }
        if (desde.plusDays(MAX_DIAS).isBefore(hasta)) {
            throw new DatosException("El periodo es muy largo (maximo " + MAX_DIAS + " dias).");
        }
        DatosReporte r = new DatosReporte(desde, hasta, servicio.listarEntre(desde, hasta));

        Map<String, Fila> tipos = new LinkedHashMap<>();
        for (TipoVehiculo t : servicio.listarTipos()) {
            tipos.put(t.getNombre(), new Fila(t.getNombre()));
        }
        Map<LocalDate, Fila> dias = new LinkedHashMap<>();
        for (LocalDate d = desde; !d.isAfter(hasta); d = d.plusDays(1)) {
            Fila f = new Fila(d.toString());
            f.dia = d;
            dias.put(d, f);
        }

        for (Ingreso i : r.detalle) {
            Fila ft = tipos.computeIfAbsent(i.getTipo(), Fila::new);
            if (r.dentro(i.getFechaIngreso())) {
                ft.ingresos++;
                r.total.ingresos++;
                dias.get(i.getFechaIngreso().toLocalDate()).ingresos++;
            }
            if (i.estaEnPlaya()) {
                r.enPlaya++;
            } else if (r.dentro(i.getFechaSalida())) {
                BigDecimal monto = i.getTotal() == null ? BigDecimal.ZERO : i.getTotal();
                ft.salidas++;
                ft.horas += i.getHoras();
                ft.monto = ft.monto.add(monto);
                r.total.salidas++;
                r.total.horas += i.getHoras();
                r.total.monto = r.total.monto.add(monto);
                Fila fd = dias.get(i.getFechaSalida().toLocalDate());
                fd.salidas++;
                fd.monto = fd.monto.add(monto);
            }
        }
        r.porTipo.addAll(tipos.values());
        r.porDia.addAll(dias.values());
        return r;
    }

    private boolean dentro(LocalDateTime f) {
        if (f == null) {
            return false;
        }
        LocalDate d = f.toLocalDate();
        return !d.isBefore(desde) && !d.isAfter(hasta);
    }
}
