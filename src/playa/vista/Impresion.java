// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.vista;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import playa.Config;
import playa.impresion.DocumentoTicket;
import playa.impresion.ImpresionException;
import playa.impresion.ImpresoraTermica;
import playa.impresion.PanelTicket;

/** Imprime en la termica y, si se configuro, muestra la vista previa. */
public final class Impresion {

    private Impresion() { }

    public static void imprimir(Component padre, DocumentoTicket doc, String titulo) {
        boolean impreso = false;
        if (Config.getBool("impresora.habilitada")) {
            impreso = enviarATermica(padre, doc);
        }
        if (!impreso || Config.getBool("impresora.mostrarVistaPrevia")) {
            mostrarVistaPrevia(padre, doc, titulo);
        }
    }

    private static boolean enviarATermica(Component padre, DocumentoTicket doc) {
        try {
            ImpresoraTermica.imprimir(doc);
            return true;
        } catch (ImpresionException e) {
            JOptionPane.showMessageDialog(padre, e.getMessage(), "Impresora", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }

    public static void mostrarVistaPrevia(Component padre, DocumentoTicket doc, String titulo) {
        Window ventana = padre == null ? null : SwingUtilities.getWindowAncestor(padre);
        JDialog d = new JDialog(ventana, titulo, JDialog.ModalityType.APPLICATION_MODAL);
        PanelTicket panel = new PanelTicket(doc);

        JScrollPane scroll = new JScrollPane(panel);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        BotonPlaya termica = new BotonPlaya("Imprimir en ticketera");
        termica.addActionListener(e -> enviarATermica(d, doc));

        BotonPlaya otra = new BotonPlaya("Otra impresora / PDF...");
        otra.setEstilo("SECUNDARIO");
        otra.addActionListener(e -> {
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setPrintable(panel);
            if (job.printDialog()) {
                try {
                    job.print();
                } catch (PrinterException ex) {
                    JOptionPane.showMessageDialog(d, ex.getMessage(), "Impresion", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        BotonPlaya cerrar = new BotonPlaya("Cerrar");
        cerrar.setEstilo("SECUNDARIO");
        cerrar.addActionListener(e -> d.dispose());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        botones.setBackground(Ui.FONDO);
        botones.add(termica);
        botones.add(otra);
        botones.add(cerrar);

        Ui.prepararVentana(d);
        scroll.getViewport().setBackground(Ui.FONDO);
        d.getContentPane().add(scroll, BorderLayout.CENTER);
        d.getContentPane().add(botones, BorderLayout.SOUTH);
        d.getRootPane().setDefaultButton(cerrar);
        Ui.cerrarConEscape(d);
        d.pack();
        d.setSize(Math.max(d.getWidth(), 460), Math.min(d.getHeight(), 760));
        d.setLocationRelativeTo(padre);
        SwingUtilities.invokeLater(cerrar::requestFocusInWindow);
        d.setVisible(true);
    }
}
