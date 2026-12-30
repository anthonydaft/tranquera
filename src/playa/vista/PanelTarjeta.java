// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.vista;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * "Tarjeta" blanca con esquinas redondeadas, borde azul suave y un titulo opcional.
 * En NetBeans se usa como un JPanel; la propiedad "titulo" aparece en la hoja de propiedades.
 */
public class PanelTarjeta extends JPanel {

    private static final int RADIO = 16;
    private static final Font FUENTE_TITULO = new Font(Ui.FUENTE, Font.BOLD, 14);

    private String titulo = "";
    private int relleno = 14;

    public PanelTarjeta() {
        setOpaque(false);
        setBackground(Color.WHITE);
    }

    public String getTitulo() { return titulo; }

    public void setTitulo(String titulo) {
        this.titulo = titulo == null ? "" : titulo;
        revalidate();
        repaint();
    }

    public int getRelleno() { return relleno; }

    public void setRelleno(int relleno) {
        this.relleno = relleno;
        revalidate();
    }

    @Override
    public Insets getInsets() {
        int arriba = relleno + (titulo.isEmpty() ? 0 : 26);
        return new Insets(arriba, relleno + 2, relleno + 2, relleno + 2);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g.setColor(new Color(0x0B, 0x25, 0x45, 18));
        g.fillRoundRect(1, 3, w - 2, h - 3, RADIO, RADIO);
        g.setColor(getBackground());
        g.fillRoundRect(0, 0, w - 1, h - 3, RADIO, RADIO);
        g.setColor(Ui.BORDE);
        g.drawRoundRect(0, 0, w - 1, h - 3, RADIO, RADIO);
        if (!titulo.isEmpty()) {
            g.setColor(Ui.AZUL);
            g.fillRoundRect(relleno, relleno + 2, 4, 16, 4, 4);
            g.setFont(FUENTE_TITULO);
            FontMetrics fm = g.getFontMetrics();
            g.setColor(Ui.AZUL_NOCHE);
            g.drawString(titulo, relleno + 12, relleno + 2 + (16 - fm.getHeight()) / 2 + fm.getAscent());
        }
        g.dispose();
    }
}
