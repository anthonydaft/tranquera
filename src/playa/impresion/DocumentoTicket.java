// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.impresion;

import java.util.ArrayList;
import java.util.List;

/**
 * Contenido de un ticket o boleta, independiente de como se imprima.
 * Lo usan la impresora termica (ESC/POS) y la vista previa en pantalla.
 */
public class DocumentoTicket {

    public enum Alineacion { IZQUIERDA, CENTRO, DERECHA }

    public static class Linea {
        public final String texto;
        public final Alineacion alineacion;
        public final boolean negrita;
        public final boolean grande;      // doble alto y doble ancho
        public final String codigoBarras; // si no es null, esta linea es un codigo de barras

        Linea(String texto, Alineacion alineacion, boolean negrita, boolean grande, String codigoBarras) {
            this.texto = texto;
            this.alineacion = alineacion;
            this.negrita = negrita;
            this.grande = grande;
            this.codigoBarras = codigoBarras;
        }
    }

    private final int columnas;
    private final List<Linea> lineas = new ArrayList<>();

    public DocumentoTicket(int columnas) {
        this.columnas = columnas;
    }

    public int getColumnas() { return columnas; }

    public List<Linea> getLineas() { return lineas; }

    public DocumentoTicket texto(String t) {
        lineas.add(new Linea(t, Alineacion.IZQUIERDA, false, false, null));
        return this;
    }

    public DocumentoTicket centro(String t) {
        lineas.add(new Linea(t, Alineacion.CENTRO, false, false, null));
        return this;
    }

    public DocumentoTicket titulo(String t) {
        lineas.add(new Linea(t, Alineacion.CENTRO, true, true, null));
        return this;
    }

    public DocumentoTicket negrita(String t, Alineacion a) {
        lineas.add(new Linea(t, a, true, false, null));
        return this;
    }

    public DocumentoTicket grande(String t, Alineacion a) {
        lineas.add(new Linea(t, a, true, true, null));
        return this;
    }

    /** "Etiqueta ........ valor" ocupando todo el ancho del papel. */
    public DocumentoTicket par(String etiqueta, String valor) {
        int espacios = Math.max(1, columnas - etiqueta.length() - valor.length());
        lineas.add(new Linea(etiqueta + repetir(' ', espacios) + valor, Alineacion.IZQUIERDA, false, false, null));
        return this;
    }

    public DocumentoTicket separador() {
        lineas.add(new Linea(repetir('-', columnas), Alineacion.IZQUIERDA, false, false, null));
        return this;
    }

    public DocumentoTicket vacia() {
        lineas.add(new Linea("", Alineacion.IZQUIERDA, false, false, null));
        return this;
    }

    public DocumentoTicket codigoBarras(String codigo) {
        lineas.add(new Linea(codigo, Alineacion.CENTRO, false, false, codigo));
        return this;
    }

    static String repetir(char c, int n) {
        StringBuilder sb = new StringBuilder();
        for (int k = 0; k < n; k++) {
            sb.append(c);
        }
        return sb.toString();
    }
}
