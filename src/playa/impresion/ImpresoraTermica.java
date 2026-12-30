// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.impresion;

import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import javax.print.Doc;
import javax.print.DocFlavor;
import javax.print.DocPrintJob;
import javax.print.PrintException;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.print.SimpleDoc;
import playa.Config;

/**
 * Imprime en impresoras termicas de tickets (58 mm / 80 mm) usando comandos ESC/POS.
 * Funciona con la mayoria de "maquinitas": Epson TM-T20, Xprinter, 3nStar, Bixolon,
 * POS-58, POS-80, etc. La impresora debe estar instalada en Windows; en
 * config.properties se pone su nombre (o una parte del nombre).
 *
 * El codigo de barras lo dibuja la propia impresora (CODE39), que es el que
 * leen todos los escaneres sin configurar nada.
 */
public class ImpresoraTermica {

    // ---- Comandos ESC/POS
    private static final byte ESC = 0x1B;
    private static final byte GS = 0x1D;

    private static final byte[] INICIALIZAR = {ESC, '@'};
    private static final byte[] CODEPAGE_PC850 = {ESC, 't', 2};
    private static final byte[] ALINEAR_IZQ = {ESC, 'a', 0};
    private static final byte[] ALINEAR_CENTRO = {ESC, 'a', 1};
    private static final byte[] ALINEAR_DER = {ESC, 'a', 2};
    private static final byte[] NEGRITA_ON = {ESC, 'E', 1};
    private static final byte[] NEGRITA_OFF = {ESC, 'E', 0};
    private static final byte[] TAMANO_DOBLE = {GS, '!', 0x11};
    private static final byte[] TAMANO_NORMAL = {GS, '!', 0x00};
    private static final byte[] BARRAS_ALTO = {GS, 'h', 80};          // alto en puntos
    private static final byte[] BARRAS_ANCHO = {GS, 'w', 2};          // ancho de modulo 2..6
    private static final byte[] BARRAS_TEXTO_ABAJO = {GS, 'H', 2};    // numero debajo de las barras
    private static final byte[] AVANZAR_Y_CORTAR = {GS, 'V', 66, 0};  // avanza y corte parcial

    /** Lista los nombres de las impresoras instaladas en la PC. */
    public static List<String> impresorasInstaladas() {
        List<String> nombres = new ArrayList<>();
        for (PrintService ps : PrintServiceLookup.lookupPrintServices(null, null)) {
            nombres.add(ps.getName());
        }
        return nombres;
    }

    /** Busca la impresora por nombre exacto o por parte del nombre (sin importar mayusculas). */
    private static PrintService buscarImpresora(String nombre) {
        PrintService[] servicios = PrintServiceLookup.lookupPrintServices(null, null);
        for (PrintService ps : servicios) {
            if (ps.getName().equalsIgnoreCase(nombre)) {
                return ps;
            }
        }
        for (PrintService ps : servicios) {
            if (ps.getName().toLowerCase().contains(nombre.toLowerCase())) {
                return ps;
            }
        }
        return null;
    }

    /**
     * Envia el documento a la impresora configurada.
     * @throws ImpresionException si la impresora no existe o falla.
     */
    public static void imprimir(DocumentoTicket doc) throws ImpresionException {
        String nombre = Config.get("impresora.nombre");
        PrintService servicio = buscarImpresora(nombre);
        if (servicio == null) {
            throw new ImpresionException("No se encontro la impresora \"" + nombre + "\".\n"
                    + "Impresoras instaladas: " + impresorasInstaladas() + "\n"
                    + "Corrija impresora.nombre en config.properties o en Configuracion.");
        }
        byte[] datos = generarEscPos(doc, Config.getBool("impresora.cortar"));
        try {
            DocPrintJob trabajo = servicio.createPrintJob();
            Doc documento = new SimpleDoc(datos, DocFlavor.BYTE_ARRAY.AUTOSENSE, null);
            trabajo.print(documento, null);
        } catch (PrintException e) {
            throw new ImpresionException("Error al imprimir en \"" + servicio.getName() + "\": " + e.getMessage());
        }
    }

    /** Convierte el documento a bytes ESC/POS (publico para pruebas). */
    public static byte[] generarEscPos(DocumentoTicket doc, boolean cortar) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        escribir(out, INICIALIZAR);
        escribir(out, CODEPAGE_PC850);

        for (DocumentoTicket.Linea l : doc.getLineas()) {
            switch (l.alineacion) {
                case CENTRO:  escribir(out, ALINEAR_CENTRO); break;
                case DERECHA: escribir(out, ALINEAR_DER); break;
                default:      escribir(out, ALINEAR_IZQ); break;
            }
            if (l.codigoBarras != null) {
                escribirCodigoBarras(out, l.codigoBarras);
                continue;
            }
            escribir(out, l.negrita ? NEGRITA_ON : NEGRITA_OFF);
            escribir(out, l.grande ? TAMANO_DOBLE : TAMANO_NORMAL);
            escribir(out, texto(l.texto));
            out.write('\n');
        }
        escribir(out, NEGRITA_OFF);
        escribir(out, TAMANO_NORMAL);
        escribir(out, ALINEAR_IZQ);
        if (cortar) {
            escribir(out, AVANZAR_Y_CORTAR);
        } else {
            escribir(out, "\n\n\n\n".getBytes(Charset.forName("US-ASCII")));
        }
        return out.toByteArray();
    }

    private static void escribirCodigoBarras(ByteArrayOutputStream out, String codigo) {
        byte[] datos = codigo.toUpperCase().getBytes(Charset.forName("US-ASCII"));
        escribir(out, BARRAS_ALTO);
        escribir(out, BARRAS_ANCHO);
        escribir(out, BARRAS_TEXTO_ABAJO);
        // GS k m=69 (CODE39) n datos
        out.write(GS);
        out.write('k');
        out.write(69);
        out.write(datos.length);
        escribir(out, datos);
        out.write('\n');
    }

    /** Texto en code page 850 (la mayoria de termicas). Si algo falla, quita tildes. */
    private static byte[] texto(String t) {
        try {
            return t.getBytes(Charset.forName("IBM850"));
        } catch (RuntimeException e) {
            String sinTildes = Normalizer.normalize(t, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
            return sinTildes.getBytes(Charset.forName("US-ASCII"));
        }
    }

    private static void escribir(ByteArrayOutputStream out, byte[] b) {
        out.write(b, 0, b.length);
    }
}
