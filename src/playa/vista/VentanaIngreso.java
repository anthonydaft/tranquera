// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.vista;

import java.awt.Window;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import playa.datos.DatosException;
import playa.impresion.Plantillas;
import playa.modelo.Ingreso;
import playa.modelo.TipoVehiculo;
import playa.negocio.Formato;
import playa.negocio.NegocioException;
import playa.negocio.ServicioPlaya;

/**
 * Pantalla de INGRESO.
 * Flujo rapido con teclado: escribir placa -> Enter -> elegir tipo -> Enter = Guardar e imprimir.
 *
 * Formulario de NetBeans: el diseno se edita en VentanaIngreso.form.
 */
public class VentanaIngreso extends javax.swing.JDialog {

    private final ServicioPlaya servicio;
    private Timer reloj;

    public VentanaIngreso(Window padre, ServicioPlaya servicio) {
        super(padre, ModalityType.APPLICATION_MODAL);
        this.servicio = servicio;
        initComponents();
        personalizar();
    }

    private void personalizar() {
        Ui.prepararVentana(this);
        Ui.estilizarCampo(txtPlaca);
        Ui.cerrarConEscape(this);
        cargarTipos();

        // Enter en el tipo guarda; numeros 1..9 eligen el tipo rapido (1=MOTO, 2=AUTO, ...)
        cboTipo.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && !cboTipo.isPopupVisible()) {
                    guardar();
                }
                char ch = e.getKeyChar();
                if (ch >= '1' && ch <= '9' && ch - '1' < cboTipo.getItemCount()) {
                    cboTipo.setSelectedIndex(ch - '1');
                }
            }
        });

        actualizarReloj();
        reloj = new Timer(1000, e -> actualizarReloj());
        reloj.start();
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                reloj.stop();
            }
        });
        pack();
        setSize(Math.max(getWidth(), 560), getHeight());
        setLocationRelativeTo(getOwner());
        SwingUtilities.invokeLater(txtPlaca::requestFocusInWindow);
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
        lblIdT = new javax.swing.JLabel();
        lblId = new javax.swing.JLabel();
        lblFechaT = new javax.swing.JLabel();
        lblFecha = new javax.swing.JLabel();
        lblHoraT = new javax.swing.JLabel();
        lblHora = new javax.swing.JLabel();
        lblPlacaT = new javax.swing.JLabel();
        txtPlaca = new javax.swing.JTextField();
        lblTipoT = new javax.swing.JLabel();
        cboTipo = new javax.swing.JComboBox<>();
        btnGuardar = new playa.vista.BotonPlaya();
        pnlPie = new javax.swing.JPanel();
        lblUltimo = new javax.swing.JLabel();
        lblAyuda = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Ingreso de vehículo");

        pnlEncabezado.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 22, 14, 22));
        pnlEncabezado.setLayout(new java.awt.GridLayout(2, 1));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setText("INGRESO DE VEHÍCULO");
        pnlEncabezado.add(lblTitulo);

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtitulo.setForeground(new java.awt.Color(191, 217, 247));
        lblSubtitulo.setText("Escriba la placa, elija el tipo y se imprime el ticket");
        pnlEncabezado.add(lblSubtitulo);

        getContentPane().add(pnlEncabezado, java.awt.BorderLayout.PAGE_START);

        pnlCuerpo.setBackground(new java.awt.Color(242, 246, 251));
        pnlCuerpo.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 22, 8, 22));
        pnlCuerpo.setLayout(new java.awt.BorderLayout());

        pnlForm.setTitulo("Datos del vehículo");
        pnlForm.setLayout(new java.awt.GridBagLayout());

        lblIdT.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        lblIdT.setForeground(new java.awt.Color(91, 107, 130));
        lblIdT.setText("N° de ticket");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 6, 6, 16);
        pnlForm.add(lblIdT, gridBagConstraints);

        lblId.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblId.setForeground(new java.awt.Color(21, 101, 192));
        lblId.setText("(automático)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(6, 6, 6, 6);
        pnlForm.add(lblId, gridBagConstraints);

        lblFechaT.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        lblFechaT.setForeground(new java.awt.Color(91, 107, 130));
        lblFechaT.setText("Fecha");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 6, 6, 16);
        pnlForm.add(lblFechaT, gridBagConstraints);

        lblFecha.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblFecha.setForeground(new java.awt.Color(27, 42, 65));
        lblFecha.setText("dd/mm/aaaa");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(6, 6, 6, 6);
        pnlForm.add(lblFecha, gridBagConstraints);

        lblHoraT.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        lblHoraT.setForeground(new java.awt.Color(91, 107, 130));
        lblHoraT.setText("Hora");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 6, 6, 16);
        pnlForm.add(lblHoraT, gridBagConstraints);

        lblHora.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblHora.setForeground(new java.awt.Color(27, 42, 65));
        lblHora.setText("00:00");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(6, 6, 6, 6);
        pnlForm.add(lblHora, gridBagConstraints);

        lblPlacaT.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblPlacaT.setForeground(new java.awt.Color(11, 37, 69));
        lblPlacaT.setText("Placa");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(10, 6, 6, 16);
        pnlForm.add(lblPlacaT, gridBagConstraints);

        txtPlaca.setColumns(10);
        txtPlaca.setFont(new java.awt.Font("Consolas", 1, 26)); // NOI18N
        txtPlaca.setToolTipText("Ejemplo: ALM-625 (el guión se pone solo)");
        txtPlaca.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtPlacaActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 6, 6, 6);
        pnlForm.add(txtPlaca, gridBagConstraints);

        lblTipoT.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTipoT.setForeground(new java.awt.Color(11, 37, 69));
        lblTipoT.setText("Tipo de vehículo");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 6, 6, 16);
        pnlForm.add(lblTipoT, gridBagConstraints);

        cboTipo.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipady = 6;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(6, 6, 6, 6);
        pnlForm.add(cboTipo, gridBagConstraints);

        btnGuardar.setText("Guardar e imprimir ticket");
        btnGuardar.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnGuardar.setEstilo("PRIMARIO");
        btnGuardar.setSubtitulo("Enter");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(18, 6, 4, 6);
        pnlForm.add(btnGuardar, gridBagConstraints);

        pnlCuerpo.add(pnlForm, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlCuerpo, java.awt.BorderLayout.CENTER);

        pnlPie.setBackground(new java.awt.Color(242, 246, 251));
        pnlPie.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 26, 14, 26));
        pnlPie.setLayout(new java.awt.GridLayout(2, 1, 0, 4));

        lblUltimo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblUltimo.setForeground(new java.awt.Color(46, 125, 50));
        lblUltimo.setText(" ");
        pnlPie.add(lblUltimo);

        lblAyuda.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblAyuda.setForeground(new java.awt.Color(91, 107, 130));
        lblAyuda.setText("Placa + Enter  ·  Tipo (flechas o número 1, 2, 3...) + Enter  ·  Esc = cerrar");
        pnlPie.add(lblAyuda);

        getContentPane().add(pnlPie, java.awt.BorderLayout.PAGE_END);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtPlacaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPlacaActionPerformed
        // Enter en la placa pasa al tipo
        String p = ServicioPlaya.normalizarPlaca(txtPlaca.getText());
        if (p != null) {
            txtPlaca.setText(p);
        }
        cboTipo.requestFocusInWindow();
    }//GEN-LAST:event_txtPlacaActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        guardar();
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void cargarTipos() {
        try {
            List<TipoVehiculo> tipos = servicio.listarTipos();
            for (TipoVehiculo t : tipos) {
                cboTipo.addItem(t);
            }
            // AUTO por defecto si existe (es el mas comun)
            for (int k = 0; k < tipos.size(); k++) {
                if (tipos.get(k).getNombre().equals("AUTO")) {
                    cboTipo.setSelectedIndex(k);
                }
            }
        } catch (DatosException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarReloj() {
        LocalDateTime ahora = LocalDateTime.now();
        lblFecha.setText(Formato.fecha(ahora));
        lblHora.setText(Formato.hora(ahora));
    }

    private void guardar() {
        try {
            Ingreso i = servicio.registrarIngreso(txtPlaca.getText(), (TipoVehiculo) cboTipo.getSelectedItem());
            lblId.setText(i.getCodigoTicket());
            lblUltimo.setText("Registrado: " + i.getPlaca() + " (" + i.getTipo() + ") a las "
                    + Formato.hora(i.getFechaIngreso()) + "  ·  ticket " + i.getCodigoTicket());
            Impresion.imprimir(this, Plantillas.ticketIngreso(i), "Ticket de ingreso");
            // Listo para el siguiente vehiculo
            txtPlaca.setText("");
            txtPlaca.requestFocusInWindow();
        } catch (NegocioException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Revise", JOptionPane.WARNING_MESSAGE);
            txtPlaca.requestFocusInWindow();
            txtPlaca.selectAll();
        } catch (DatosException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error al guardar", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private playa.vista.BotonPlaya btnGuardar;
    private javax.swing.JComboBox<playa.modelo.TipoVehiculo> cboTipo;
    private javax.swing.JLabel lblAyuda;
    private javax.swing.JLabel lblFecha;
    private javax.swing.JLabel lblFechaT;
    private javax.swing.JLabel lblHora;
    private javax.swing.JLabel lblHoraT;
    private javax.swing.JLabel lblId;
    private javax.swing.JLabel lblIdT;
    private javax.swing.JLabel lblPlacaT;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTipoT;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUltimo;
    private javax.swing.JPanel pnlCuerpo;
    private playa.vista.PanelEncabezado pnlEncabezado;
    private playa.vista.PanelTarjeta pnlForm;
    private javax.swing.JPanel pnlPie;
    private javax.swing.JTextField txtPlaca;
    // End of variables declaration//GEN-END:variables
}
