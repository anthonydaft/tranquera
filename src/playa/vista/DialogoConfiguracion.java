// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.vista;

import java.awt.Window;
import java.time.LocalDateTime;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import playa.Config;
import playa.impresion.DocumentoTicket;
import playa.impresion.ImpresionException;
import playa.impresion.ImpresoraTermica;
import playa.negocio.Formato;

/**
 * Datos de la playa (salen en el ticket), impresora termica, papel y tolerancia de cobro.
 *
 * Formulario de NetBeans: el diseno se edita en DialogoConfiguracion.form.
 */
public class DialogoConfiguracion extends javax.swing.JDialog {

    public DialogoConfiguracion(Window padre) {
        super(padre, ModalityType.APPLICATION_MODAL);
        initComponents();
        personalizar();
    }

    private void personalizar() {
        Ui.prepararVentana(this);
        Ui.cerrarConEscape(this);
        for (JTextField t : new JTextField[]{txtNombre, txtDireccion, txtRuc, txtTelefono}) {
            Ui.estilizarCampo(t);
        }
        txtNombre.setText(Config.get("playa.nombre"));
        txtDireccion.setText(Config.get("playa.direccion"));
        txtRuc.setText(Config.get("playa.ruc"));
        txtTelefono.setText(Config.get("playa.telefono"));
        for (String n : ImpresoraTermica.impresorasInstaladas()) {
            cboImpresora.addItem(n);
        }
        cboImpresora.setSelectedItem(Config.get("impresora.nombre"));
        cboPapel.setSelectedIndex(Config.getInt("impresora.columnas", 32) >= 48 ? 1 : 0);
        chkHabilitada.setSelected(Config.getBool("impresora.habilitada"));
        chkCortar.setSelected(Config.getBool("impresora.cortar"));
        chkVista.setSelected(Config.getBool("impresora.mostrarVistaPrevia"));
        spnTolerancia.setValue(Config.getInt("cobro.toleranciaMinutos", 0));
        pack();
        setSize(Math.max(getWidth(), 620), getHeight());
        setLocationRelativeTo(getOwner());
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        pnlEncabezado = new playa.vista.PanelEncabezado();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        pnlCuerpo = new javax.swing.JPanel();
        pnlForm = new playa.vista.PanelTarjeta();
        lblNombre = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        lblDireccion = new javax.swing.JLabel();
        txtDireccion = new javax.swing.JTextField();
        lblRuc = new javax.swing.JLabel();
        txtRuc = new javax.swing.JTextField();
        lblTelefono = new javax.swing.JLabel();
        txtTelefono = new javax.swing.JTextField();
        lblImpresora = new javax.swing.JLabel();
        cboImpresora = new javax.swing.JComboBox<>();
        lblPapel = new javax.swing.JLabel();
        cboPapel = new javax.swing.JComboBox<>();
        chkHabilitada = new javax.swing.JCheckBox();
        chkCortar = new javax.swing.JCheckBox();
        chkVista = new javax.swing.JCheckBox();
        lblTolerancia = new javax.swing.JLabel();
        spnTolerancia = new javax.swing.JSpinner();
        pnlPie = new javax.swing.JPanel();
        btnProbar = new playa.vista.BotonPlaya();
        btnGuardar = new playa.vista.BotonPlaya();
        btnCancelar = new playa.vista.BotonPlaya();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Configuración");

        pnlEncabezado.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 22, 14, 22));
        pnlEncabezado.setLayout(new java.awt.GridLayout(2, 1));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setText("CONFIGURACIÓN");
        pnlEncabezado.add(lblTitulo);

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtitulo.setForeground(new java.awt.Color(191, 217, 247));
        lblSubtitulo.setText("Datos del ticket, impresora térmica y cobro");
        pnlEncabezado.add(lblSubtitulo);

        getContentPane().add(pnlEncabezado, java.awt.BorderLayout.PAGE_START);

        pnlCuerpo.setBackground(new java.awt.Color(242, 246, 251));
        pnlCuerpo.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 22, 8, 22));
        pnlCuerpo.setLayout(new java.awt.BorderLayout());

        pnlForm.setLayout(new java.awt.GridBagLayout());

        lblNombre.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblNombre.setText("Nombre de la playa");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 14);
        pnlForm.add(lblNombre, gridBagConstraints);

        txtNombre.setColumns(24);
        txtNombre.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(txtNombre, gridBagConstraints);

        lblDireccion.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblDireccion.setText("Dirección");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 14);
        pnlForm.add(lblDireccion, gridBagConstraints);

        txtDireccion.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(txtDireccion, gridBagConstraints);

        lblRuc.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblRuc.setText("RUC");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 14);
        pnlForm.add(lblRuc, gridBagConstraints);

        txtRuc.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(txtRuc, gridBagConstraints);

        lblTelefono.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblTelefono.setText("Teléfono");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 14);
        pnlForm.add(lblTelefono, gridBagConstraints);

        txtTelefono.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(txtTelefono, gridBagConstraints);

        lblImpresora.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblImpresora.setText("Impresora de tickets");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(14, 5, 5, 14);
        pnlForm.add(lblImpresora, gridBagConstraints);

        cboImpresora.setEditable(true);
        cboImpresora.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(14, 5, 5, 5);
        pnlForm.add(cboImpresora, gridBagConstraints);

        lblPapel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblPapel.setText("Papel");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 14);
        pnlForm.add(lblPapel, gridBagConstraints);

        cboPapel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboPapel.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "58 mm (32 columnas)", "80 mm (48 columnas)" }));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(cboPapel, gridBagConstraints);

        chkHabilitada.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        chkHabilitada.setText("Imprimir en ticketera");
        chkHabilitada.setOpaque(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(2, 5, 2, 5);
        pnlForm.add(chkHabilitada, gridBagConstraints);

        chkCortar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        chkCortar.setText("Cortar papel al terminar");
        chkCortar.setOpaque(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(2, 5, 2, 5);
        pnlForm.add(chkCortar, gridBagConstraints);

        chkVista.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        chkVista.setText("Mostrar vista previa en pantalla");
        chkVista.setOpaque(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(2, 5, 2, 5);
        pnlForm.add(chkVista, gridBagConstraints);

        lblTolerancia.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblTolerancia.setText("Tolerancia (min sin cobrar)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(14, 5, 5, 14);
        pnlForm.add(lblTolerancia, gridBagConstraints);

        spnTolerancia.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spnTolerancia.setModel(new javax.swing.SpinnerNumberModel(0, 0, 59, 1));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.ipadx = 30;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(14, 5, 5, 5);
        pnlForm.add(spnTolerancia, gridBagConstraints);

        pnlCuerpo.add(pnlForm, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlCuerpo, java.awt.BorderLayout.CENTER);

        pnlPie.setBackground(new java.awt.Color(242, 246, 251));
        pnlPie.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 22, 16, 22));
        pnlPie.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));

        btnProbar.setText("Imprimir prueba");
        btnProbar.setEstilo("SECUNDARIO");
        btnProbar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProbarActionPerformed(evt);
            }
        });
        pnlPie.add(btnProbar);

        btnGuardar.setText("Guardar");
        btnGuardar.setEstilo("PRIMARIO");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });
        pnlPie.add(btnGuardar);

        btnCancelar.setText("Cancelar");
        btnCancelar.setEstilo("SECUNDARIO");
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });
        pnlPie.add(btnCancelar);

        getContentPane().add(pnlPie, java.awt.BorderLayout.PAGE_END);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnProbarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProbarActionPerformed
        aplicar();
        DocumentoTicket d = new DocumentoTicket(Config.getInt("impresora.columnas", 32));
        d.titulo(Config.get("playa.nombre"));
        d.centro("PRUEBA DE IMPRESION");
        d.centro(Formato.fechaHora(LocalDateTime.now()));
        d.separador();
        d.par("Impresora:", "OK");
        d.par("Columnas:", String.valueOf(d.getColumnas()));
        d.codigoBarras("000123");
        d.centro("Escanee este codigo en Salida");
        try {
            ImpresoraTermica.imprimir(d);
            JOptionPane.showMessageDialog(this, "Prueba enviada a la impresora.");
        } catch (ImpresionException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Impresora", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnProbarActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        aplicar();
        Config.guardar();
        dispose();
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void aplicar() {
        String nombre = txtNombre.getText().trim();
        Config.set("playa.nombre", nombre.isEmpty() ? "MI PLAYA" : nombre);
        Config.set("playa.direccion", txtDireccion.getText().trim());
        Config.set("playa.ruc", txtRuc.getText().trim());
        Config.set("playa.telefono", txtTelefono.getText().trim());
        Object imp = cboImpresora.getSelectedItem();
        Config.set("impresora.nombre", imp == null ? "" : imp.toString());
        Config.set("impresora.columnas", cboPapel.getSelectedIndex() == 1 ? "48" : "32");
        Config.set("impresora.habilitada", String.valueOf(chkHabilitada.isSelected()));
        Config.set("impresora.cortar", String.valueOf(chkCortar.isSelected()));
        Config.set("impresora.mostrarVistaPrevia", String.valueOf(chkVista.isSelected()));
        Config.set("cobro.toleranciaMinutos", spnTolerancia.getValue().toString());
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private playa.vista.BotonPlaya btnCancelar;
    private playa.vista.BotonPlaya btnGuardar;
    private playa.vista.BotonPlaya btnProbar;
    private javax.swing.JComboBox<String> cboImpresora;
    private javax.swing.JComboBox<String> cboPapel;
    private javax.swing.JCheckBox chkCortar;
    private javax.swing.JCheckBox chkHabilitada;
    private javax.swing.JCheckBox chkVista;
    private javax.swing.JLabel lblDireccion;
    private javax.swing.JLabel lblImpresora;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblPapel;
    private javax.swing.JLabel lblRuc;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTelefono;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTolerancia;
    private javax.swing.JPanel pnlCuerpo;
    private playa.vista.PanelEncabezado pnlEncabezado;
    private playa.vista.PanelTarjeta pnlForm;
    private javax.swing.JPanel pnlPie;
    private javax.swing.JSpinner spnTolerancia;
    private javax.swing.JTextField txtDireccion;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtRuc;
    private javax.swing.JTextField txtTelefono;
    // End of variables declaration//GEN-END:variables
}
