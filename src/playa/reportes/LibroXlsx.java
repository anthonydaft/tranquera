// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.reportes;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Escritor minimo de archivos Excel (.xlsx) sin librerias externas.
 * Soporta textos, numeros, fechas, formulas, anchos de columna, celdas combinadas,
 * paneles fijos y tablas de Excel (ListObject) con estilo azul.
 */
public class LibroXlsx {

    // Estilos (indices de cellXfs en styles.xml)
    public static final int NORMAL = 0;
    public static final int TITULO = 1;
    public static final int CABECERA = 2;
    public static final int SUBTITULO = 3;
    public static final int ENTERO = 4;
    public static final int DINERO = 5;
    public static final int FECHA_HORA = 6;
    public static final int FECHA = 7;
    public static final int TOTAL_TEXTO = 8;
    public static final int TOTAL_ENTERO = 9;
    public static final int TOTAL_DINERO = 10;
    public static final int TEXTO_BORDE = 11;
    public static final int ENTERO_BORDE = 12;
    public static final int DINERO_BORDE = 13;
    public static final int FECHA_BORDE = 14;
    public static final int ETIQUETA = 15;

    private static final LocalDateTime BASE_EXCEL = LocalDateTime.of(1899, 12, 30, 0, 0);

    private final List<Hoja> hojas = new ArrayList<>();
    private int tablas;

    public Hoja hoja(String nombre) {
        Hoja h = new Hoja(nombre);
        hojas.add(h);
        return h;
    }

    /** Numero de serie de Excel para una fecha (dias desde 30/12/1899). */
    public static double serial(LocalDateTime f) {
        return Duration.between(BASE_EXCEL, f).getSeconds() / 86400.0;
    }

    public static double serial(LocalDate f) {
        return serial(f.atStartOfDay());
    }

    /** Referencia tipo "A1" (fila y columna empiezan en 0). */
    public static String ref(int fila, int col) {
        return columna(col) + (fila + 1);
    }

    public static String columna(int col) {
        StringBuilder s = new StringBuilder();
        int c = col + 1;
        while (c > 0) {
            int r = (c - 1) % 26;
            s.insert(0, (char) ('A' + r));
            c = (c - 1) / 26;
        }
        return s.toString();
    }

    // =================================================================== hoja

    public final class Hoja {
        private final String nombre;
        private final TreeMap<Integer, TreeMap<Integer, String>> filas = new TreeMap<>();
        private final TreeMap<Integer, Double> altos = new TreeMap<>();
        private final TreeMap<Integer, Double> anchos = new TreeMap<>();
        private final List<String> combinadas = new ArrayList<>();
        private int filasFijas;
        private Tabla tabla;

        private Hoja(String nombre) {
            this.nombre = nombre;
        }

        private void poner(int f, int c, String xml) {
            filas.computeIfAbsent(f, k -> new TreeMap<>()).put(c, xml);
        }

        public Hoja texto(int f, int c, String valor, int estilo) {
            if (valor == null) {
                valor = "";
            }
            poner(f, c, "<c r=\"" + ref(f, c) + "\" s=\"" + estilo + "\" t=\"inlineStr\"><is><t xml:space=\"preserve\">"
                    + esc(valor) + "</t></is></c>");
            return this;
        }

        public Hoja numero(int f, int c, double valor, int estilo) {
            poner(f, c, "<c r=\"" + ref(f, c) + "\" s=\"" + estilo + "\"><v>" + num(valor) + "</v></c>");
            return this;
        }

        public Hoja fecha(int f, int c, LocalDateTime valor, int estilo) {
            if (valor == null) {
                return vacia(f, c, estilo);
            }
            return numero(f, c, serial(valor), estilo);
        }

        public Hoja vacia(int f, int c, int estilo) {
            poner(f, c, "<c r=\"" + ref(f, c) + "\" s=\"" + estilo + "\"/>");
            return this;
        }

        /** Formula sin el signo "=" ; "cache" es el valor que se muestra antes de recalcular. */
        public Hoja formula(int f, int c, String formula, double cache, int estilo) {
            poner(f, c, "<c r=\"" + ref(f, c) + "\" s=\"" + estilo + "\"><f>" + esc(formula) + "</f><v>"
                    + num(cache) + "</v></c>");
            return this;
        }

        public Hoja ancho(int col, double ancho) {
            anchos.put(col, ancho);
            return this;
        }

        public Hoja alto(int fila, double alto) {
            altos.put(fila, alto);
            return this;
        }

        public Hoja combinar(int f1, int c1, int f2, int c2) {
            combinadas.add(ref(f1, c1) + ":" + ref(f2, c2));
            return this;
        }

        /** Deja fijas las primeras "n" filas al desplazarse. */
        public Hoja fijarFilas(int n) {
            filasFijas = n;
            return this;
        }

        /**
         * Convierte un rango en Tabla de Excel (con filtros y filas alternadas azules).
         * filaCab = fila de la cabecera; ultimaFila >= filaCab + 1.
         */
        public Hoja tabla(String nombreTabla, int filaCab, int colIni, int ultimaFila, String[] columnas) {
            tabla = new Tabla(++tablas, nombreTabla, filaCab, colIni, ultimaFila, columnas);
            for (int k = 0; k < columnas.length; k++) {
                texto(filaCab, colIni + k, columnas[k], NORMAL);
            }
            return this;
        }

        private String xml(boolean primera) {
            StringBuilder s = new StringBuilder();
            s.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n");
            s.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
                    + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">");
            s.append("<sheetViews><sheetView workbookViewId=\"0\"").append(primera ? " tabSelected=\"1\"" : "")
                    .append(" showGridLines=\"0\">");
            if (filasFijas > 0) {
                s.append("<pane ySplit=\"").append(filasFijas).append("\" topLeftCell=\"A").append(filasFijas + 1)
                        .append("\" activePane=\"bottomLeft\" state=\"frozen\"/>");
            }
            s.append("</sheetView></sheetViews>");
            s.append("<sheetFormatPr defaultRowHeight=\"15\"/>");
            if (!anchos.isEmpty()) {
                s.append("<cols>");
                for (Map.Entry<Integer, Double> e : anchos.entrySet()) {
                    int c = e.getKey() + 1;
                    s.append("<col min=\"").append(c).append("\" max=\"").append(c).append("\" width=\"")
                            .append(num(e.getValue())).append("\" customWidth=\"1\"/>");
                }
                s.append("</cols>");
            }
            s.append("<sheetData>");
            TreeMap<Integer, Boolean> todas = new TreeMap<>();
            filas.keySet().forEach(k -> todas.put(k, true));
            altos.keySet().forEach(k -> todas.put(k, true));
            for (Integer f : todas.keySet()) {
                s.append("<row r=\"").append(f + 1).append('"');
                if (altos.containsKey(f)) {
                    s.append(" ht=\"").append(num(altos.get(f))).append("\" customHeight=\"1\"");
                }
                s.append('>');
                TreeMap<Integer, String> celdas = filas.get(f);
                if (celdas != null) {
                    celdas.values().forEach(s::append);
                }
                s.append("</row>");
            }
            s.append("</sheetData>");
            if (!combinadas.isEmpty()) {
                s.append("<mergeCells count=\"").append(combinadas.size()).append("\">");
                for (String m : combinadas) {
                    s.append("<mergeCell ref=\"").append(m).append("\"/>");
                }
                s.append("</mergeCells>");
            }
            s.append("<pageMargins left=\"0.5\" right=\"0.5\" top=\"0.6\" bottom=\"0.6\" header=\"0.3\" footer=\"0.3\"/>");
            s.append("<pageSetup orientation=\"landscape\" paperSize=\"9\" fitToHeight=\"0\"/>");
            if (tabla != null) {
                s.append("<tableParts count=\"1\"><tablePart r:id=\"rId1\"/></tableParts>");
            }
            s.append("</worksheet>");
            return s.toString();
        }
    }

    private static final class Tabla {
        final int id;
        final String nombre;
        final int filaCab;
        final int colIni;
        final int ultimaFila;
        final String[] columnas;

        Tabla(int id, String nombre, int filaCab, int colIni, int ultimaFila, String[] columnas) {
            this.id = id;
            this.nombre = nombre;
            this.filaCab = filaCab;
            this.colIni = colIni;
            this.ultimaFila = Math.max(ultimaFila, filaCab + 1);
            this.columnas = columnas;
        }

        String rango() {
            return ref(filaCab, colIni) + ":" + ref(ultimaFila, colIni + columnas.length - 1);
        }

        String xml() {
            StringBuilder s = new StringBuilder();
            s.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n");
            s.append("<table xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" id=\"").append(id)
                    .append("\" name=\"").append(nombre).append("\" displayName=\"").append(nombre)
                    .append("\" ref=\"").append(rango()).append("\" totalsRowShown=\"0\">");
            s.append("<autoFilter ref=\"").append(rango()).append("\"/>");
            s.append("<tableColumns count=\"").append(columnas.length).append("\">");
            for (int k = 0; k < columnas.length; k++) {
                s.append("<tableColumn id=\"").append(k + 1).append("\" name=\"").append(esc(columnas[k])).append("\"/>");
            }
            s.append("</tableColumns>");
            s.append("<tableStyleInfo name=\"TableStyleMedium2\" showFirstColumn=\"0\" showLastColumn=\"0\" "
                    + "showRowStripes=\"1\" showColumnStripes=\"0\"/>");
            s.append("</table>");
            return s.toString();
        }
    }

    // ================================================================ guardar

    public void guardar(Path archivo) throws IOException {
        Files.createDirectories(archivo.toAbsolutePath().getParent());
        try (OutputStream out = Files.newOutputStream(archivo); ZipOutputStream zip = new ZipOutputStream(out)) {
            StringBuilder tipos = new StringBuilder();
            tipos.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n");
            tipos.append("<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">");
            tipos.append("<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>");
            tipos.append("<Default Extension=\"xml\" ContentType=\"application/xml\"/>");
            tipos.append("<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>");
            tipos.append("<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>");
            tipos.append("<Override PartName=\"/docProps/core.xml\" ContentType=\"application/vnd.openxmlformats-package.core-properties+xml\"/>");
            for (int k = 0; k < hojas.size(); k++) {
                tipos.append("<Override PartName=\"/xl/worksheets/sheet").append(k + 1)
                        .append(".xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>");
                Tabla t = hojas.get(k).tabla;
                if (t != null) {
                    tipos.append("<Override PartName=\"/xl/tables/table").append(t.id)
                            .append(".xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.table+xml\"/>");
                }
            }
            tipos.append("</Types>");
            escribir(zip, "[Content_Types].xml", tipos.toString());

            escribir(zip, "_rels/.rels", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                    + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                    + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                    + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/package/2006/relationships/metadata/core-properties\" Target=\"docProps/core.xml\"/>"
                    + "</Relationships>");

            escribir(zip, "docProps/core.xml", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                    + "<cp:coreProperties xmlns:cp=\"http://schemas.openxmlformats.org/package/2006/metadata/core-properties\" "
                    + "xmlns:dc=\"http://purl.org/dc/elements/1.1/\" xmlns:dcterms=\"http://purl.org/dc/terms/\" "
                    + "xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">"
                    + "<dc:title>Reporte Playa de Estacionamiento</dc:title><dc:creator>Sistema Playa</dc:creator>"
                    + "</cp:coreProperties>");

            StringBuilder libro = new StringBuilder();
            libro.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n");
            libro.append("<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
                    + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">");
            libro.append("<bookViews><workbookView activeTab=\"0\"/></bookViews><sheets>");
            StringBuilder rels = new StringBuilder();
            rels.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n");
            rels.append("<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">");
            for (int k = 0; k < hojas.size(); k++) {
                libro.append("<sheet name=\"").append(esc(hojas.get(k).nombre)).append("\" sheetId=\"").append(k + 1)
                        .append("\" r:id=\"rId").append(k + 1).append("\"/>");
                rels.append("<Relationship Id=\"rId").append(k + 1)
                        .append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet")
                        .append(k + 1).append(".xml\"/>");
            }
            libro.append("</sheets><calcPr calcId=\"191029\" fullCalcOnLoad=\"1\"/></workbook>");
            rels.append("<Relationship Id=\"rId").append(hojas.size() + 1)
                    .append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>");
            rels.append("</Relationships>");
            escribir(zip, "xl/workbook.xml", libro.toString());
            escribir(zip, "xl/_rels/workbook.xml.rels", rels.toString());
            escribir(zip, "xl/styles.xml", ESTILOS);

            for (int k = 0; k < hojas.size(); k++) {
                Hoja h = hojas.get(k);
                escribir(zip, "xl/worksheets/sheet" + (k + 1) + ".xml", h.xml(k == 0));
                if (h.tabla != null) {
                    escribir(zip, "xl/worksheets/_rels/sheet" + (k + 1) + ".xml.rels",
                            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                            + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                            + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/table\" "
                            + "Target=\"../tables/table" + h.tabla.id + ".xml\"/></Relationships>");
                    escribir(zip, "xl/tables/table" + h.tabla.id + ".xml", h.tabla.xml());
                }
            }
        }
    }

    private static void escribir(ZipOutputStream zip, String nombre, String contenido) throws IOException {
        zip.putNextEntry(new ZipEntry(nombre));
        zip.write(contenido.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    private static String num(double v) {
        if (v == Math.rint(v) && Math.abs(v) < 1e15) {
            return String.valueOf((long) v);
        }
        return String.valueOf(v);
    }

    static String esc(String s) {
        StringBuilder b = new StringBuilder(s.length());
        for (char c : s.toCharArray()) {
            switch (c) {
                case '&': b.append("&amp;"); break;
                case '<': b.append("&lt;"); break;
                case '>': b.append("&gt;"); break;
                case '"': b.append("&quot;"); break;
                default:
                    if (c >= 0x20 || c == '\t' || c == '\n' || c == '\r') {
                        b.append(c);
                    }
            }
        }
        return b.toString();
    }

    // Azul noche 0B2545, azul 1565C0, azul claro DCE9F8, borde BFD3EA
    private static final String ESTILOS = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
            + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
            + "<numFmts count=\"3\">"
            + "<numFmt numFmtId=\"164\" formatCode=\"&quot;S/ &quot;#,##0.00\"/>"
            + "<numFmt numFmtId=\"165\" formatCode=\"dd/mm/yyyy hh:mm\"/>"
            + "<numFmt numFmtId=\"166\" formatCode=\"dd/mm/yyyy\"/>"
            + "</numFmts>"
            + "<fonts count=\"5\">"
            + "<font><sz val=\"11\"/><name val=\"Calibri\"/><family val=\"2\"/></font>"
            + "<font><b/><sz val=\"16\"/><color rgb=\"FF0B2545\"/><name val=\"Calibri\"/><family val=\"2\"/></font>"
            + "<font><b/><sz val=\"11\"/><color rgb=\"FFFFFFFF\"/><name val=\"Calibri\"/><family val=\"2\"/></font>"
            + "<font><i/><sz val=\"10\"/><color rgb=\"FF5B6B82\"/><name val=\"Calibri\"/><family val=\"2\"/></font>"
            + "<font><b/><sz val=\"11\"/><color rgb=\"FF0B2545\"/><name val=\"Calibri\"/><family val=\"2\"/></font>"
            + "</fonts>"
            + "<fills count=\"4\">"
            + "<fill><patternFill patternType=\"none\"/></fill>"
            + "<fill><patternFill patternType=\"gray125\"/></fill>"
            + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF1565C0\"/><bgColor indexed=\"64\"/></patternFill></fill>"
            + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFDCE9F8\"/><bgColor indexed=\"64\"/></patternFill></fill>"
            + "</fills>"
            + "<borders count=\"2\">"
            + "<border><left/><right/><top/><bottom/><diagonal/></border>"
            + "<border><left style=\"thin\"><color rgb=\"FFBFD3EA\"/></left><right style=\"thin\"><color rgb=\"FFBFD3EA\"/></right>"
            + "<top style=\"thin\"><color rgb=\"FFBFD3EA\"/></top><bottom style=\"thin\"><color rgb=\"FFBFD3EA\"/></bottom><diagonal/></border>"
            + "</borders>"
            + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
            + "<cellXfs count=\"16\">"
            + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"                                                     // 0 normal
            + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\"/>"                                     // 1 titulo
            + "<xf numFmtId=\"0\" fontId=\"2\" fillId=\"2\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\" applyAlignment=\"1\">"
            + "<alignment horizontal=\"center\" vertical=\"center\" wrapText=\"1\"/></xf>"                                                    // 2 cabecera
            + "<xf numFmtId=\"0\" fontId=\"3\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\"/>"                                     // 3 subtitulo
            + "<xf numFmtId=\"1\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\"/>"                             // 4 entero
            + "<xf numFmtId=\"164\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\"/>"                           // 5 dinero
            + "<xf numFmtId=\"165\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\"/>"                           // 6 fecha hora
            + "<xf numFmtId=\"166\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\"/>"                           // 7 fecha
            + "<xf numFmtId=\"0\" fontId=\"4\" fillId=\"3\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\"/>"   // 8 total texto
            + "<xf numFmtId=\"1\" fontId=\"4\" fillId=\"3\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\"/>"   // 9
            + "<xf numFmtId=\"164\" fontId=\"4\" fillId=\"3\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\"/>" // 10
            + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyBorder=\"1\"/>"                                   // 11 texto borde
            + "<xf numFmtId=\"1\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyBorder=\"1\"/>"           // 12
            + "<xf numFmtId=\"164\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyBorder=\"1\"/>"         // 13
            + "<xf numFmtId=\"166\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyBorder=\"1\"/>"         // 14
            + "<xf numFmtId=\"0\" fontId=\"4\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\"/>"                                     // 15 etiqueta
            + "</cellXfs>"
            + "<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles>"
            + "<dxfs count=\"0\"/>"
            + "<tableStyles count=\"0\" defaultTableStyle=\"TableStyleMedium2\" defaultPivotStyle=\"PivotStyleLight16\"/>"
            + "</styleSheet>";
}
