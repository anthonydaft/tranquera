// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.vista;

import java.awt.Window;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import playa.datos.DatosException;
import playa.impresion.Plantillas;
import playa.modelo.Ingreso;
import playa.negocio.CalculadoraCobro;
import playa.negocio.Formato;
import playa.negocio.NegocioException;
import playa.negocio.ServicioPlaya;

/**
 * Pantalla de SALIDA: buscar ticket/placa -> fecha, hora de ingreso, costo, HORAS, TOTAL -> Comprobante.
 *
 * Con el ESCANER: el cursor siempre esta en "Buscar". El escaner escribe el
 * codigo del ticket y manda Enter -> se busca solo. Enter con el campo
 * vacio (o el boton) emite el comprobante.
 *
 * Formulario de NetBeans: el diseno se edita en VentanaSalida.form.
 */
public class VentanaSalida extends javax.swing.JDialog {

    private final ServicioPlaya servicio;
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Placa", "Tipo", "Fecha", "H. ingreso", "H. salida", "Tiempo", "Costo x hora"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private Ingreso actual;

    public VentanaSalida(Window padre, ServicioPlaya servicio, String codigoInicial) {
        super(padre, ModalityType.APPLICATION_MODAL);
        this.servicio = servicio;
        initComponents();
        personalizar();
        if (codigoInicial != null && !codigoInicial.trim().isEmpty()) {
            txtBuscar.setText(codigoInicial.trim());
            SwingUtilities.invokeLater(this::buscar);
        } else {
            SwingUtilities.invokeLater(txtBuscar::requestFocusInWindow);
        }
    }

    private void personalizar() {
        Ui.prepararVentana(this);
        Ui.estilizarCampo(txtBuscar);
        tblDetalle.setModel(modelo);
        Ui.estilizarTabla(tblDetalle);
        tblDetalle.setRowHeight(32);
        Ui.cerrarConEscape(this);
        setSize(900, 470);
        setLocationRelativeTo(getOwner());
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlEncabezado = new playa.vista.PanelEncabezado();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        pnlCuerpo = new javax.swing.JPanel();
        pnlBuscar = new playa.vista.PanelTarjeta();
        lblBuscar = new javax.swing.JLabel();
        txtBuscar = new javax.swing.JTextField();
        btnBuscar = new playa.vista.BotonPlaya();
        pnlDetalle = new javax.swing.JPanel();
        scrDetalle = new javax.swing.JScrollPane();
        tblDetalle = new javax.swing.JTable();
        pnlCajas = new javax.swing.JPanel();
        pnlHoras = new playa.vista.PanelTarjeta();
        lblHoras = new javax.swing.JLabel();
        pnlTotal = new playa.vista.PanelTarjeta();
        lblTotal = new javax.swing.JLabel();
        pnlAbajo = new javax.swing.JPanel();
        lblAyuda = new javax.swing.JLabel();
        btnComprobante = new playa.vista.BotonPlaya();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Salida de vehículo");

        pnlEncabezado.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 22, 14, 22));
        pnlEncabezado.setLayout(new java.awt.GridLayout(2, 1));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setText("SALIDA DE VEHÍCULO");
        pnlEncabezado.add(lblTitulo);

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtitulo.setForeground(new java.awt.Color(191, 217, 247));
        lblSubtitulo.setText("Escanee el ticket o escriba la placa, revise el total y emita el comprobante");
        pnlEncabezado.add(lblSubtitulo);

        getContentPane().add(pnlEncabezado, java.awt.BorderLayout.PAGE_START);

        pnlCuerpo.setBackground(new java.awt.Color(242, 246, 251));
        pnlCuerpo.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 22, 16, 22));
        pnlCuerpo.setLayout(new java.awt.BorderLayout(0, 12));

        pnlBuscar.setRelleno(10);
        pnlBuscar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 12, 2));

        lblBuscar.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblBuscar.setForeground(new java.awt.Color(11, 37, 69));
        lblBuscar.setText("Ticket o placa:");
        pnlBuscar.add(lblBuscar);

        txtBuscar.setColumns(12);
        txtBuscar.setFont(new java.awt.Font("Consolas", 1, 22)); // NOI18N
        txtBuscar.setToolTipText("Escanee el ticket o escriba la placa");
        txtBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBuscarActionPerformed(evt);
            }
        });
        pnlBuscar.add(txtBuscar);

        btnBuscar.setText("Buscar");
        btnBuscar.setEstilo("SECUNDARIO");
        btnBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarActionPerformed(evt);
            }
        });
        pnlBuscar.add(btnBuscar);

        pnlCuerpo.add(pnlBuscar, java.awt.BorderLayout.PAGE_START);

        pnlDetalle.setOpaque(false);
        pnlDetalle.setLayout(new java.awt.BorderLayout(0, 12));

        scrDetalle.setPreferredSize(new java.awt.Dimension(760, 66));

        tblDetalle.setFocusable(false);
        scrDetalle.setViewportView(tblDetalle);

        pnlDetalle.add(scrDetalle, java.awt.BorderLayout.PAGE_START);

        pnlCajas.setOpaque(false);
        pnlCajas.setLayout(new java.awt.GridLayout(1, 2, 16, 0));

        pnlHoras.setTitulo("HORAS A COBRAR");
        pnlHoras.setLayout(new java.awt.BorderLayout());

        lblHoras.setFont(new java.awt.Font("Segoe UI", 1, 44)); // NOI18N
        lblHoras.setForeground(new java.awt.Color(11, 37, 69));
        lblHoras.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHoras.setText("-");
        pnlHoras.add(lblHoras, java.awt.BorderLayout.CENTER);

        pnlCajas.add(pnlHoras);

        pnlTotal.setTitulo("TOTAL A PAGAR");
        pnlTotal.setLayout(new java.awt.BorderLayout());

        lblTotal.setFont(new java.awt.Font("Segoe UI", 1, 44)); // NOI18N
        lblTotal.setForeground(new java.awt.Color(21, 101, 192));
        lblTotal.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTotal.setText("-");
        pnlTotal.add(lblTotal, java.awt.BorderLayout.CENTER);

        pnlCajas.add(pnlTotal);

        pnlDetalle.add(pnlCajas, java.awt.BorderLayout.CENTER);

        pnlCuerpo.add(pnlDetalle, java.awt.BorderLayout.CENTER);

        pnlAbajo.setOpaque(false);
        pnlAbajo.setLayout(new java.awt.BorderLayout(16, 0));

        lblAyuda.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblAyuda.setForeground(new java.awt.Color(91, 107, 130));
        lblAyuda.setText("Ticket o placa + Enter  ·  Enter otra vez = comprobante  ·  Esc = cerrar");
        pnlAbajo.add(lblAyuda, java.awt.BorderLayout.CENTER);

        btnComprobante.setText("Emitir comprobante");
        btnComprobante.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnComprobante.setEnabled(false);
        btnComprobante.setEstilo("PRIMARIO");
        btnComprobante.setSubtitulo("Enter");
        btnComprobante.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnComprobanteActionPerformed(evt);
            }
        });
        pnlAbajo.add(btnComprobante, java.awt.BorderLayout.LINE_END);

        pnlCuerpo.add(pnlAbajo, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(pnlCuerpo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarActionPerformed
        // Enter con texto = buscar ; Enter con el campo vacio = emitir comprobante.
        // Asi el cursor nunca sale de "Buscar" y el escaner siempre escribe ahi.
        if (txtBuscar.getText().trim().isEmpty() && actual != null) {
            emitirComprobante();
        } else {
            buscar();
        }
    }//GEN-LAST:event_txtBuscarActionPerformed

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        buscar();
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void btnComprobanteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnComprobanteActionPerformed
        emitirComprobante();
    }//GEN-LAST:event_btnComprobanteActionPerformed

    private void limpiar() {
        actual = null;
        modelo.setRowCount(0);
        lblHoras.setText("-");
        lblTotal.setText("-");
        btnComprobante.setEnabled(false);
    }

    private void buscar() {
        limpiar();
        try {
            Ingreso i = servicio.buscarParaSalida(txtBuscar.getText());
            servicio.calcularCobro(i);
            actual = i;
            modelo.addRow(new Object[]{
                i.getPlaca(), i.getTipo(), Formato.fecha(i.getFechaIngreso()),
                Formato.hora(i.getFechaIngreso()), Formato.hora(i.getFechaSalida()),
                CalculadoraCobro.tiempoTexto(i.getFechaIngreso(), i.getFechaSalida()),
                Formato.soles(i.getTarifaHora())
            });
            lblHoras.setText(String.valueOf(i.getHoras()));
            lblTotal.setText(Formato.soles(i.getTotal()));
            btnComprobante.setEnabled(true);
            volverABuscar();   // el siguiente Enter (campo vacio) emite el comprobante
        } catch (NegocioException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Buscar", JOptionPane.WARNING_MESSAGE);
            volverABuscar();
        } catch (DatosException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void emitirComprobante() {
        if (actual == null) {
            return;
        }
        try {
            Ingreso cerrado = servicio.confirmarSalida(actual);
            lblHoras.setText(String.valueOf(cerrado.getHoras()));
            lblTotal.setText(Formato.soles(cerrado.getTotal()));
            Impresion.imprimir(this, Plantillas.boleta(cerrado), "Comprobante " + cerrado.getNroBoleta());
            limpiar();
            volverABuscar();
        } catch (NegocioException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Comprobante", JOptionPane.WARNING_MESSAGE);
        } catch (DatosException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error al guardar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void volverABuscar() {
        txtBuscar.setText("");
        txtBuscar.requestFocusInWindow();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private playa.vista.BotonPlaya btnBuscar;
    private playa.vista.BotonPlaya btnComprobante;
    private javax.swing.JLabel lblAyuda;
    private javax.swing.JLabel lblBuscar;
    private javax.swing.JLabel lblHoras;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel pnlAbajo;
    private playa.vista.PanelTarjeta pnlBuscar;
    private javax.swing.JPanel pnlCajas;
    private javax.swing.JPanel pnlCuerpo;
    private javax.swing.JPanel pnlDetalle;
    private playa.vista.PanelEncabezado pnlEncabezado;
    private playa.vista.PanelTarjeta pnlHoras;
    private playa.vista.PanelTarjeta pnlTotal;
    private javax.swing.JScrollPane scrDetalle;
    private javax.swing.JTable tblDetalle;
    private javax.swing.JTextField txtBuscar;
    // End of variables declaration//GEN-END:variables
}
