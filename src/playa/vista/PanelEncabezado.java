// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.vista;

import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;

/**
 * Banda superior con degradado azul (azul noche -> azul).
 * Se usa como un JPanel normal en el editor de formularios de NetBeans.
 */
public class PanelEncabezado extends JPanel {

    public PanelEncabezado() {
        setOpaque(true);
        setBackground(Ui.AZUL_NOCHE);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setPaint(new GradientPaint(0, 0, Ui.AZUL_NOCHE, getWidth(), getHeight(), Ui.AZUL));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(Ui.AZUL_MEDIO);
        g.fillRect(0, getHeight() - 3, getWidth(), 3);
        g.dispose();
    }
}
