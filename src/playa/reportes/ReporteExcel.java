// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.reportes;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import playa.Config;
import playa.datos.DatosException;
import playa.modelo.Ingreso;
import playa.negocio.Formato;
import playa.negocio.ServicioPlaya;

/**
 * Genera el reporte en Excel (.xlsx) con tres hojas:
 *  - Resumen : totales por tipo de vehiculo (con formulas)
 *  - Por dia : ingresos, salidas y caja de cada dia (con formulas)
 *  - Detalle : tabla "tblDetalle" con cada vehiculo (la que edita el formulario VBA)
 *
 * Las hojas de resumen usan formulas sobre tblDetalle: si se corrige un registro
 * en el Detalle (a mano o con el editor VBA), los totales se recalculan solos.
 */
public final class ReporteExcel {

    public static final Path CARPETA = Paths.get("reportes");
    public static final String TABLA = "tblDetalle";
    public static final String[] COLUMNAS = {
        "Ticket", "Placa", "Tipo", "Tarifa", "Ingreso", "Salida", "Horas", "Total", "Estado", "Comprobante"};
    public static final String COBRADO = "COBRADO";
    public static final String EN_PLAYA = "EN PLAYA";

    private static final DateTimeFormatter ARCHIVO = DateTimeFormatter.ofPattern("HHmmss");

    private ReporteExcel() { }

    /** Consulta los datos y guarda el reporte en la carpeta reportes/. Devuelve la ruta del archivo. */
    public static Path generar(ServicioPlaya servicio, LocalDate desde, LocalDate hasta) throws DatosException, IOException {
        DatosReporte d = DatosReporte.generar(servicio, desde, hasta);
        String nombre = "Reporte_" + d.desde + (d.desde.equals(d.hasta) ? "" : "_al_" + d.hasta)
                + "_" + ARCHIVO.format(LocalDateTime.now()) + ".xlsx";
        Path archivo = CARPETA.resolve(nombre).toAbsolutePath();
        guardar(d, archivo, servicio.descripcionAlmacen());
        return archivo;
    }

    public static void guardar(DatosReporte d, Path archivo, String fuente) throws IOException {
        LibroXlsx libro = new LibroXlsx();
        String titulo = Config.get("playa.nombre");
        String periodo = d.desde.equals(d.hasta)
                ? "Día " + Formato.fecha(d.desde.atStartOfDay())
                : "Del " + Formato.fecha(d.desde.atStartOfDay()) + " al " + Formato.fecha(d.hasta.atStartOfDay());
        String generado = "Generado el " + Formato.fechaHora(LocalDateTime.now()) + "  ·  Datos: " + fuente;

        hojaResumen(libro.hoja("Resumen"), d, titulo, generado);
        hojaPorDia(libro.hoja("Por día"), d, titulo, periodo);
        hojaDetalle(libro.hoja("Detalle"), d, titulo, periodo);
        libro.guardar(archivo);
    }

    // ------------------------------------------------------------------ Resumen

    private static void hojaResumen(LibroXlsx.Hoja h, DatosReporte d, String titulo, String generado) {
        h.ancho(0, 18).ancho(1, 14).ancho(2, 18).ancho(3, 16).ancho(4, 16);
        h.texto(0, 0, titulo + "  —  Reporte de movimientos", LibroXlsx.TITULO).combinar(0, 0, 0, 4).alto(0, 26);
        h.texto(1, 0, "Desde", LibroXlsx.ETIQUETA);
        h.numero(1, 1, LibroXlsx.serial(d.desde), LibroXlsx.FECHA_BORDE);
        h.texto(1, 2, "Hasta", LibroXlsx.ETIQUETA);
        h.numero(1, 3, LibroXlsx.serial(d.hasta), LibroXlsx.FECHA_BORDE);
        h.texto(2, 0, generado, LibroXlsx.SUBTITULO).combinar(2, 0, 2, 4);

        int f = 4;
        String[] cab = {"Tipo", "Ingresos", "Salidas cobradas", "Horas cobradas", "Total S/"};
        for (int c = 0; c < cab.length; c++) {
            h.texto(f, c, cab[c], LibroXlsx.CABECERA);
        }
        h.alto(f, 22);
        int primera = f + 1;
        String rangoIngreso = ",tblDetalle[Ingreso],\">=\"&$B$2,tblDetalle[Ingreso],\"<\"&($D$2+1)";
        String rangoSalida = ",tblDetalle[Estado],\"" + COBRADO + "\",tblDetalle[Salida],\">=\"&$B$2,tblDetalle[Salida],\"<\"&($D$2+1)";
        for (DatosReporte.Fila t : d.porTipo) {
            f++;
            String a = "$A" + (f + 1);
            h.texto(f, 0, t.nombre, LibroXlsx.TEXTO_BORDE);
            h.formula(f, 1, "COUNTIFS(tblDetalle[Tipo]," + a + rangoIngreso + ")", t.ingresos, LibroXlsx.ENTERO_BORDE);
            h.formula(f, 2, "COUNTIFS(tblDetalle[Tipo]," + a + rangoSalida + ")", t.salidas, LibroXlsx.ENTERO_BORDE);
            h.formula(f, 3, "SUMIFS(tblDetalle[Horas],tblDetalle[Tipo]," + a + rangoSalida + ")", t.horas, LibroXlsx.ENTERO_BORDE);
            h.formula(f, 4, "SUMIFS(tblDetalle[Total],tblDetalle[Tipo]," + a + rangoSalida + ")",
                    t.monto.doubleValue(), LibroXlsx.DINERO_BORDE);
        }
        int ultima = f;
        f++;
        h.texto(f, 0, "TOTAL", LibroXlsx.TOTAL_TEXTO);
        String[] cols = {"B", "C", "D", "E"};
        double[] cache = {d.total.ingresos, d.total.salidas, d.total.horas, d.total.monto.doubleValue()};
        for (int c = 0; c < cols.length; c++) {
            String rango = cols[c] + (primera + 1) + ":" + cols[c] + (ultima + 1);
            h.formula(f, c + 1, "SUM(" + rango + ")", cache[c], c == 3 ? LibroXlsx.TOTAL_DINERO : LibroXlsx.TOTAL_ENTERO);
        }
        f += 2;
        h.texto(f, 0, "Vehículos que siguen en playa:", LibroXlsx.ETIQUETA).combinar(f, 0, f, 1);
        h.formula(f, 2, "COUNTIFS(tblDetalle[Estado],\"" + EN_PLAYA + "\")", d.enPlaya, LibroXlsx.ENTERO_BORDE);
        f += 2;
        h.texto(f, 0, "La caja se cuenta por la fecha de salida. Los totales usan fórmulas sobre la hoja Detalle: "
                + "si corrige un registro allí (o con el editor VBA), se recalculan solos.", LibroXlsx.SUBTITULO)
                .combinar(f, 0, f, 4);
    }

    // ------------------------------------------------------------------ Por dia

    private static void hojaPorDia(LibroXlsx.Hoja h, DatosReporte d, String titulo, String periodo) {
        h.ancho(0, 16).ancho(1, 14).ancho(2, 18).ancho(3, 16);
        h.texto(0, 0, titulo + "  —  Caja por día", LibroXlsx.TITULO).combinar(0, 0, 0, 3).alto(0, 26);
        h.texto(1, 0, periodo, LibroXlsx.SUBTITULO).combinar(1, 0, 1, 3);
        int f = 3;
        String[] cab = {"Fecha", "Ingresos", "Salidas cobradas", "Total S/"};
        for (int c = 0; c < cab.length; c++) {
            h.texto(f, c, cab[c], LibroXlsx.CABECERA);
        }
        h.alto(f, 22).fijarFilas(4);
        int primera = f + 1;
        for (DatosReporte.Fila x : d.porDia) {
            f++;
            String a = "$A" + (f + 1);
            String salida = "tblDetalle[Estado],\"" + COBRADO + "\",tblDetalle[Salida],\">=\"&" + a
                    + ",tblDetalle[Salida],\"<\"&(" + a + "+1)";
            h.numero(f, 0, LibroXlsx.serial(x.dia), LibroXlsx.FECHA_BORDE);
            h.formula(f, 1, "COUNTIFS(tblDetalle[Ingreso],\">=\"&" + a + ",tblDetalle[Ingreso],\"<\"&(" + a + "+1))",
                    x.ingresos, LibroXlsx.ENTERO_BORDE);
            h.formula(f, 2, "COUNTIFS(" + salida + ")", x.salidas, LibroXlsx.ENTERO_BORDE);
            h.formula(f, 3, "SUMIFS(tblDetalle[Total]," + salida + ")", x.monto.doubleValue(), LibroXlsx.DINERO_BORDE);
        }
        int ultima = f;
        f++;
        h.texto(f, 0, "TOTAL", LibroXlsx.TOTAL_TEXTO);
        h.formula(f, 1, "SUM(B" + (primera + 1) + ":B" + (ultima + 1) + ")", d.total.ingresos, LibroXlsx.TOTAL_ENTERO);
        h.formula(f, 2, "SUM(C" + (primera + 1) + ":C" + (ultima + 1) + ")", d.total.salidas, LibroXlsx.TOTAL_ENTERO);
        h.formula(f, 3, "SUM(D" + (primera + 1) + ":D" + (ultima + 1) + ")", d.total.monto.doubleValue(), LibroXlsx.TOTAL_DINERO);
    }

    // ------------------------------------------------------------------ Detalle

    private static void hojaDetalle(LibroXlsx.Hoja h, DatosReporte d, String titulo, String periodo) {
        double[] anchos = {10, 12, 13, 11, 17, 17, 8, 12, 12, 15};
        for (int c = 0; c < anchos.length; c++) {
            h.ancho(c, anchos[c]);
        }
        h.texto(0, 0, titulo + "  —  Detalle de vehículos", LibroXlsx.TITULO).combinar(0, 0, 0, 9).alto(0, 26);
        h.texto(1, 0, periodo + "  ·  Puede editar esta tabla con el formulario VBA (EditorReportes.xlsm)",
                LibroXlsx.SUBTITULO).combinar(1, 0, 1, 9);
        int cab = 3;
        int f = cab;
        for (Ingreso i : d.detalle) {
            f++;
            h.texto(f, 0, i.getCodigoTicket(), LibroXlsx.NORMAL);
            h.texto(f, 1, i.getPlaca(), LibroXlsx.NORMAL);
            h.texto(f, 2, i.getTipo(), LibroXlsx.NORMAL);
            h.numero(f, 3, i.getTarifaHora().doubleValue(), LibroXlsx.DINERO);
            h.fecha(f, 4, i.getFechaIngreso(), LibroXlsx.FECHA_HORA);
            h.fecha(f, 5, i.getFechaSalida(), LibroXlsx.FECHA_HORA);
            if (i.estaEnPlaya()) {
                h.vacia(f, 6, LibroXlsx.ENTERO).vacia(f, 7, LibroXlsx.DINERO);
            } else {
                h.numero(f, 6, i.getHoras(), LibroXlsx.ENTERO);
                h.numero(f, 7, i.getTotal() == null ? 0 : i.getTotal().doubleValue(), LibroXlsx.DINERO);
            }
            h.texto(f, 8, i.estaEnPlaya() ? EN_PLAYA : COBRADO, LibroXlsx.NORMAL);
            h.texto(f, 9, i.getNroBoleta() == null ? "" : i.getNroBoleta(), LibroXlsx.NORMAL);
        }
        if (d.detalle.isEmpty()) {
            f++;   // una tabla de Excel necesita al menos una fila
        }
        h.tabla(TABLA, cab, 0, f, COLUMNAS).alto(cab, 22).fijarFilas(cab + 1);
    }
}
