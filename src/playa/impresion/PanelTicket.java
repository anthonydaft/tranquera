// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.impresion;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import javax.swing.JComponent;

/**
 * Dibuja el ticket como se vera en el papel. Sirve como vista previa
 * y tambien para imprimir en una impresora normal o en PDF.
 */
public class PanelTicket extends JComponent implements Printable {

    private static final int MARGEN = 12;
    private final DocumentoTicket doc;
    private final Font fuente = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    public PanelTicket(DocumentoTicket doc) {
        this.doc = doc;
        setBackground(Color.WHITE);
        setOpaque(true);
        FontMetrics fm = getFontMetrics(fuente);
        int ancho = fm.charWidth('M') * doc.getColumnas() + MARGEN * 2;
        setPreferredSize(new Dimension(ancho, calcularAlto(fm)));
    }

    private int calcularAlto(FontMetrics fm) {
        int alto = MARGEN * 2;
        for (DocumentoTicket.Linea l : doc.getLineas()) {
            alto += l.codigoBarras != null ? 80 : (l.grande ? fm.getHeight() * 2 + 4 : fm.getHeight());
        }
        return alto;
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, getWidth(), getHeight());
        dibujar((Graphics2D) g, getWidth());
    }

    private void dibujar(Graphics2D g, int anchoTotal) {
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.BLACK);
        int ancho = anchoTotal - MARGEN * 2;
        int y = MARGEN;
        for (DocumentoTicket.Linea l : doc.getLineas()) {
            if (l.codigoBarras != null) {
                y = dibujarBarras(g, l.codigoBarras, MARGEN, y, ancho);
                continue;
            }
            Font f = fuente.deriveFont(l.negrita ? Font.BOLD : Font.PLAIN, l.grande ? 26f : 13f);
            g.setFont(f);
            FontMetrics fm = g.getFontMetrics();
            int w = fm.stringWidth(l.texto);
            int x;
            switch (l.alineacion) {
                case CENTRO:  x = MARGEN + (ancho - w) / 2; break;
                case DERECHA: x = MARGEN + ancho - w; break;
                default:      x = MARGEN; break;
            }
            y += fm.getAscent();
            g.drawString(l.texto, x, y);
            y += fm.getDescent() + (l.grande ? 4 : 0);
        }
    }

    private int dibujarBarras(Graphics2D g, String codigo, int x0, int y, int ancho) {
        boolean[] m = Code39.modulos(codigo);
        int modulo = Math.max(1, ancho / m.length);
        int x = x0 + (ancho - modulo * m.length) / 2;
        int alto = 55;
        for (boolean negro : m) {
            if (negro) {
                g.fillRect(x, y + 4, modulo, alto);
            }
            x += modulo;
        }
        g.setFont(fuente);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(codigo, x0 + (ancho - fm.stringWidth(codigo)) / 2, y + alto + 4 + fm.getAscent());
        return y + 80;
    }

    /** Impresion por el sistema (impresora normal, PDF, etc.). */
    @Override
    public int print(Graphics g, PageFormat pf, int pagina) {
        if (pagina > 0) {
            return NO_SUCH_PAGE;
        }
        Graphics2D g2 = (Graphics2D) g;
        g2.translate(pf.getImageableX(), pf.getImageableY());
        Dimension d = getPreferredSize();
        double escala = Math.min(1.0, pf.getImageableWidth() / d.width);
        g2.scale(escala, escala);
        dibujar(g2, d.width);
        return PAGE_EXISTS;
    }
}
