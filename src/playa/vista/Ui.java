// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Tema visual (tonos azules), fuentes y utilidades comunes de las pantallas.
 * Para cambiar los colores de todo el programa basta con editar las constantes de aqui.
 */
public final class Ui {

    // ------------------------------------------------------------- colores
    public static final Color AZUL_NOCHE = new Color(0x0B, 0x25, 0x45);   // encabezados
    public static final Color AZUL = new Color(0x15, 0x65, 0xC0);         // color principal
    public static final Color AZUL_MEDIO = new Color(0x1E, 0x88, 0xE5);   // degradados / hover
    public static final Color AZUL_CLARO = new Color(0xE3, 0xF0, 0xFC);   // fondos suaves
    public static final Color FONDO = new Color(0xF2, 0xF6, 0xFB);        // fondo de ventanas
    public static final Color BORDE = new Color(0xC9, 0xD8, 0xEC);
    public static final Color TEXTO = new Color(0x1B, 0x2A, 0x41);
    public static final Color TEXTO_SUAVE = new Color(0x5B, 0x6B, 0x82);
    public static final Color TEXTO_ENCABEZADO = new Color(0xBF, 0xD9, 0xF7);
    public static final Color VERDE = new Color(0x2E, 0x7D, 0x32);
    public static final Color ROJO = new Color(0xC6, 0x28, 0x28);

    /** Compatibilidad con el codigo anterior. */
    public static final Color PRIMARIO = AZUL;

    // ------------------------------------------------------------- fuentes
    public static final String FUENTE = "Segoe UI";
    public static final Font TITULO = new Font(FUENTE, Font.BOLD, 26);
    public static final Font NORMAL = new Font(FUENTE, Font.PLAIN, 15);
    public static final Font NEGRITA = new Font(FUENTE, Font.BOLD, 15);
    public static final Font CAMPO = new Font("Consolas", Font.BOLD, 22);
    public static final Font GRANDE = new Font(FUENTE, Font.BOLD, 40);

    private static Image icono;

    private Ui() { }

    /** Aspecto general: el de Windows, con algunos ajustes de color. */
    public static void aplicarAspecto() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignorar) {
            // se usa el aspecto por defecto
        }
        UIManager.put("Table.selectionBackground", AZUL_MEDIO);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("ToolTip.background", AZUL_NOCHE);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("OptionPane.messageFont", NORMAL);
        UIManager.put("OptionPane.buttonFont", NEGRITA);
    }

    /** Pone el icono del programa y el color de fondo a una ventana. */
    public static void prepararVentana(Window w) {
        w.setIconImages(iconos());
        w.setBackground(FONDO);
    }

    /** Icono del programa (una "P" blanca sobre azul), dibujado en codigo. */
    public static Image icono() {
        if (icono == null) {
            icono = dibujarIcono(64);
        }
        return icono;
    }

    private static List<Image> iconos() {
        List<Image> lista = new ArrayList<>();
        for (int t : new int[]{16, 24, 32, 48, 64}) {
            lista.add(dibujarIcono(t));
        }
        return lista;
    }

    private static BufferedImage dibujarIcono(int t) {
        BufferedImage img = new BufferedImage(t, t, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, AZUL_MEDIO, 0, t, AZUL_NOCHE));
        int arco = Math.max(4, t / 4);
        g.fillRoundRect(0, 0, t, t, arco, arco);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(Math.max(1f, t / 32f)));
        g.drawRoundRect(t / 16, t / 16, t - t / 8 - 1, t - t / 8 - 1, arco, arco);
        g.setFont(new Font(FUENTE, Font.BOLD, (int) (t * 0.72)));
        java.awt.FontMetrics fm = g.getFontMetrics();
        String p = "P";
        g.drawString(p, (t - fm.stringWidth(p)) / 2, (t - fm.getHeight()) / 2 + fm.getAscent());
        g.dispose();
        return img;
    }

    // ------------------------------------------------------------- componentes

    /** Campo de texto con borde azul y algo de aire. */
    public static void estilizarCampo(JTextField campo) {
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE, 1, true),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        campo.setSelectionColor(AZUL_MEDIO);
        campo.setSelectedTextColor(Color.WHITE);
    }

    /** Tabla con cabecera azul, filas alternadas y alto comodo. */
    public static void estilizarTabla(JTable tabla) {
        tabla.setFont(NORMAL);
        tabla.setRowHeight(28);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(BORDE);
        tabla.setFillsViewportHeight(true);
        tabla.setBackground(Color.WHITE);
        tabla.setSelectionBackground(AZUL_MEDIO);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setDefaultRenderer(Object.class, new RendererFilas());
        tabla.setDefaultRenderer(Number.class, new RendererFilas());
        JTableHeader cab = tabla.getTableHeader();
        cab.setReorderingAllowed(false);
        cab.setDefaultRenderer(new RendererCabecera());
        cab.setPreferredSize(new java.awt.Dimension(cab.getPreferredSize().width, 32));
        if (tabla.getParent() != null && tabla.getParent().getParent() instanceof javax.swing.JScrollPane) {
            javax.swing.JScrollPane sp = (javax.swing.JScrollPane) tabla.getParent().getParent();
            sp.setBorder(BorderFactory.createLineBorder(BORDE));
            sp.getViewport().setBackground(Color.WHITE);
        }
    }

    private static final class RendererCabecera extends DefaultTableCellRenderer {
        RendererCabecera() {
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, false, false, f, c);
            l.setOpaque(true);
            l.setBackground(AZUL);
            l.setForeground(Color.WHITE);
            l.setFont(NEGRITA);
            l.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 0, 1, AZUL_MEDIO),
                    BorderFactory.createEmptyBorder(0, 6, 0, 6)));
            return l;
        }
    }

    private static final class RendererFilas extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, false, f, c);
            l.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            l.setHorizontalAlignment(v instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);
            if (!sel) {
                l.setBackground(f % 2 == 0 ? Color.WHITE : AZUL_CLARO);
                l.setForeground(TEXTO);
            }
            return l;
        }
    }

    // ------------------------------------------------------------- teclado

    /** Escape cierra el dialogo. */
    public static void cerrarConEscape(JDialog d) {
        atajo(d.getRootPane(), "ESCAPE", d::dispose);
    }

    /** Registra una tecla (ej. "F1") que ejecuta una accion en toda la ventana. */
    public static void atajo(JComponent c, String tecla, Runnable accion) {
        c.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tecla), tecla);
        c.getActionMap().put(tecla, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accion.run();
            }
        });
    }
}
