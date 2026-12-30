// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.ButtonModel;
import javax.swing.JButton;

/**
 * Boton redondeado en tonos azules. Se puede arrastrar desde la paleta de NetBeans
 * (clic derecho en la paleta > "Add from project") y se configura con:
 *  - text      : texto principal
 *  - subtitulo : texto chico debajo (ej. el atajo "F1")
 *  - estilo    : PRIMARIO (azul), OSCURO (azul noche), SECUNDARIO (blanco con borde), EXITO (verde)
 */
public class BotonPlaya extends JButton {

    private String subtitulo = "";
    private String estilo = "PRIMARIO";
    private int radio = 14;

    public BotonPlaya() {
        this("");
    }

    public BotonPlaya(String texto) {
        super(texto);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(new Font(Ui.FUENTE, Font.BOLD, 15));
    }

    public String getSubtitulo() { return subtitulo; }

    public void setSubtitulo(String subtitulo) {
        this.subtitulo = subtitulo == null ? "" : subtitulo;
        revalidate();
        repaint();
    }

    public String getEstilo() { return estilo; }

    public void setEstilo(String estilo) {
        this.estilo = estilo == null ? "PRIMARIO" : estilo.toUpperCase();
        repaint();
    }

    public int getRadio() { return radio; }

    public void setRadio(int radio) {
        this.radio = radio;
        repaint();
    }

    private Font fuenteSubtitulo() {
        Font f = getFont();
        return f.deriveFont(Font.PLAIN, Math.max(11f, f.getSize2D() * 0.5f));
    }

    @Override
    public Dimension getPreferredSize() {
        if (isPreferredSizeSet()) {
            return super.getPreferredSize();
        }
        FontMetrics fm = getFontMetrics(getFont());
        int ancho = fm.stringWidth(getText());
        int alto = fm.getHeight();
        if (!subtitulo.isEmpty()) {
            FontMetrics fs = getFontMetrics(fuenteSubtitulo());
            ancho = Math.max(ancho, fs.stringWidth(subtitulo));
            alto += fs.getHeight();
        }
        return new Dimension(ancho + 36, alto + 18);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        ButtonModel m = getModel();
        boolean activo = isEnabled();
        boolean encima = activo && m.isRollover();
        boolean presionado = activo && m.isArmed() && m.isPressed();

        Color arriba;
        Color abajo;
        Color texto;
        Color borde = null;
        switch (estilo) {
            case "SECUNDARIO":
                arriba = encima ? Ui.AZUL_CLARO : Color.WHITE;
                abajo = arriba;
                texto = Ui.AZUL;
                borde = Ui.AZUL;
                break;
            case "OSCURO":
                arriba = encima ? new Color(0x1A, 0x3A, 0x66) : new Color(0x12, 0x30, 0x58);
                abajo = Ui.AZUL_NOCHE;
                texto = Color.WHITE;
                break;
            case "EXITO":
                arriba = encima ? new Color(0x43, 0xA0, 0x47) : new Color(0x38, 0x8E, 0x3C);
                abajo = Ui.VERDE;
                texto = Color.WHITE;
                break;
            default: // PRIMARIO
                arriba = encima ? new Color(0x42, 0xA5, 0xF5) : Ui.AZUL_MEDIO;
                abajo = Ui.AZUL;
                texto = Color.WHITE;
        }
        if (presionado) {
            Color t = arriba;
            arriba = abajo;
            abajo = t;
        }
        if (!activo) {
            arriba = new Color(0xE1, 0xE7, 0xEF);
            abajo = arriba;
            texto = new Color(0x9A, 0xA7, 0xB8);
            borde = borde == null ? null : Ui.BORDE;
        }

        // sombra suave
        g.setColor(new Color(0, 0, 0, activo ? 28 : 0));
        g.fillRoundRect(1, 3, w - 2, h - 3, radio, radio);
        // fondo
        g.setPaint(new GradientPaint(0, 0, arriba, 0, h, abajo));
        g.fillRoundRect(0, 0, w - 1, h - 3, radio, radio);
        if (borde != null) {
            g.setColor(borde);
            g.setStroke(new BasicStroke(2f));
            g.drawRoundRect(1, 1, w - 3, h - 5, radio, radio);
        }
        // foco con teclado
        if (isFocusOwner() && activo) {
            g.setColor(new Color(255, 255, 255, "SECUNDARIO".equals(estilo) ? 0 : 160));
            g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{4f, 3f}, 0f));
            g.drawRoundRect(4, 4, w - 9, h - 11, radio, radio);
            if ("SECUNDARIO".equals(estilo)) {
                g.setColor(Ui.AZUL_MEDIO);
                g.drawRoundRect(4, 4, w - 9, h - 11, radio, radio);
            }
        }

        // textos centrados
        g.setColor(texto);
        FontMetrics fm = g.getFontMetrics(getFont());
        String t = getText() == null ? "" : getText();
        int altoTotal = fm.getHeight();
        FontMetrics fs = null;
        if (!subtitulo.isEmpty()) {
            fs = g.getFontMetrics(fuenteSubtitulo());
            altoTotal += fs.getHeight();
        }
        int y = (h - 3 - altoTotal) / 2 + fm.getAscent();
        g.setFont(getFont());
        g.drawString(t, (w - fm.stringWidth(t)) / 2, y);
        if (fs != null) {
            g.setFont(fuenteSubtitulo());
            Color sub = new Color(texto.getRed(), texto.getGreen(), texto.getBlue(), 200);
            g.setColor(sub);
            g.drawString(subtitulo, (w - fs.stringWidth(subtitulo)) / 2, y + fm.getDescent() + fs.getAscent());
        }
        g.dispose();
    }
}
