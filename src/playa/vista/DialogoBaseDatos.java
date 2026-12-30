// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.vista;

import java.awt.Cursor;
import java.awt.Window;
import java.util.concurrent.Callable;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import playa.Config;
import playa.ConfigSqlServer;
import playa.datos.RepositorioSQLServer;

/**
 * Elige donde se guardan los datos (archivo, SQL Server o MySQL) y configura SQL Server.
 * Los datos de SQL Server se guardan en sqlserver.properties.
 *
 * Formulario de NetBeans: el diseno se edita en DialogoBaseDatos.form.
 */
public class DialogoBaseDatos extends javax.swing.JDialog {

    private static final String[] MODOS = {"ARCHIVO", "SQLSERVER", "MYSQL"};
    private final String modoInicial;

    public DialogoBaseDatos(Window padre) {
        super(padre, ModalityType.APPLICATION_MODAL);
        initComponents();
        modoInicial = Config.get("almacenamiento").toUpperCase();
        personalizar();
    }

    private void personalizar() {
        Ui.prepararVentana(this);
        Ui.cerrarConEscape(this);
        for (JTextField t : new JTextField[]{txtServidor, txtInstancia, txtPuerto, txtBase, txtUsuario, txtClave}) {
            Ui.estilizarCampo(t);
        }
        int modo = 0;
        for (int k = 0; k < MODOS.length; k++) {
            if (MODOS[k].equals(modoInicial)) {
                modo = k;
            }
        }
        cboAlmacen.setSelectedIndex(modo);
        txtServidor.setText(ConfigSqlServer.get("servidor"));
        txtInstancia.setText(ConfigSqlServer.get("instancia"));
        txtPuerto.setText(ConfigSqlServer.get("puerto"));
        txtBase.setText(ConfigSqlServer.get("baseDatos"));
        txtUsuario.setText(ConfigSqlServer.get("usuario"));
        txtClave.setText(ConfigSqlServer.get("clave"));
        chkEncrypt.setSelected(!"false".equalsIgnoreCase(ConfigSqlServer.get("encrypt")));
        chkConfiar.setSelected(!"false".equalsIgnoreCase(ConfigSqlServer.get("trustServerCertificate")));
        if (!ConfigSqlServer.get("url").isEmpty()) {
            mostrar("Atención: sqlserver.properties tiene una URL manual (url=); se usa esa en lugar de estos datos.", false);
        }
        habilitarCampos();
        pack();
        setSize(Math.max(getWidth(), 640), getHeight());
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
        lblAlmacen = new javax.swing.JLabel();
        cboAlmacen = new javax.swing.JComboBox<>();
        lblServidor = new javax.swing.JLabel();
        txtServidor = new javax.swing.JTextField();
        lblInstancia = new javax.swing.JLabel();
        txtInstancia = new javax.swing.JTextField();
        lblPuerto = new javax.swing.JLabel();
        txtPuerto = new javax.swing.JTextField();
        lblBase = new javax.swing.JLabel();
        txtBase = new javax.swing.JTextField();
        lblUsuario = new javax.swing.JLabel();
        txtUsuario = new javax.swing.JTextField();
        lblClave = new javax.swing.JLabel();
        txtClave = new javax.swing.JPasswordField();
        chkEncrypt = new javax.swing.JCheckBox();
        chkConfiar = new javax.swing.JCheckBox();
        lblEstado = new javax.swing.JLabel();
        pnlPie = new javax.swing.JPanel();
        btnProbar = new playa.vista.BotonPlaya();
        btnCrear = new playa.vista.BotonPlaya();
        btnGuardar = new playa.vista.BotonPlaya();
        btnCancelar = new playa.vista.BotonPlaya();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Base de datos");

        pnlEncabezado.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 22, 14, 22));
        pnlEncabezado.setLayout(new java.awt.GridLayout(2, 1));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setText("BASE DE DATOS");
        pnlEncabezado.add(lblTitulo);

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtitulo.setForeground(new java.awt.Color(191, 217, 247));
        lblSubtitulo.setText("Dónde se guardan los datos  ·  conexión a SQL Server (sqlserver.properties)");
        pnlEncabezado.add(lblSubtitulo);

        getContentPane().add(pnlEncabezado, java.awt.BorderLayout.PAGE_START);

        pnlCuerpo.setBackground(new java.awt.Color(242, 246, 251));
        pnlCuerpo.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 22, 8, 22));
        pnlCuerpo.setLayout(new java.awt.BorderLayout());

        pnlForm.setLayout(new java.awt.GridBagLayout());

        lblAlmacen.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblAlmacen.setText("Guardar los datos en");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 12, 14);
        pnlForm.add(lblAlmacen, gridBagConstraints);

        cboAlmacen.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboAlmacen.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Archivo local (carpeta data)", "SQL Server", "MySQL (config.properties)" }));
        cboAlmacen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboAlmacenActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 12, 5);
        pnlForm.add(cboAlmacen, gridBagConstraints);

        lblServidor.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblServidor.setText("Servidor");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 14);
        pnlForm.add(lblServidor, gridBagConstraints);

        txtServidor.setColumns(22);
        txtServidor.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtServidor.setToolTipText("localhost = esta PC. También puede ser el nombre o la IP de otra PC de la red");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(txtServidor, gridBagConstraints);

        lblInstancia.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblInstancia.setText("Instancia");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 14);
        pnlForm.add(lblInstancia, gridBagConstraints);

        txtInstancia.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtInstancia.setToolTipText("SQL Server Express: SQLEXPRESS. Vacío = instancia por defecto");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(txtInstancia, gridBagConstraints);

        lblPuerto.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblPuerto.setText("Puerto");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 14);
        pnlForm.add(lblPuerto, gridBagConstraints);

        txtPuerto.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtPuerto.setToolTipText("Vacío = automático (servicio SQL Server Browser). Normalmente 1433");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(txtPuerto, gridBagConstraints);

        lblBase.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblBase.setText("Base de datos");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 14);
        pnlForm.add(lblBase, gridBagConstraints);

        txtBase.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(txtBase, gridBagConstraints);

        lblUsuario.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblUsuario.setText("Usuario");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 14);
        pnlForm.add(lblUsuario, gridBagConstraints);

        txtUsuario.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(txtUsuario, gridBagConstraints);

        lblClave.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblClave.setText("Contraseña");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 14);
        pnlForm.add(lblClave, gridBagConstraints);

        txtClave.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(txtClave, gridBagConstraints);

        chkEncrypt.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        chkEncrypt.setText("Cifrar la conexión (encrypt)");
        chkEncrypt.setOpaque(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(2, 5, 2, 5);
        pnlForm.add(chkEncrypt, gridBagConstraints);

        chkConfiar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        chkConfiar.setText("Confiar en el certificado del servidor");
        chkConfiar.setOpaque(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(2, 5, 2, 5);
        pnlForm.add(chkConfiar, gridBagConstraints);

        lblEstado.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblEstado.setForeground(new java.awt.Color(91, 107, 130));
        lblEstado.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 5, 5, 5);
        pnlForm.add(lblEstado, gridBagConstraints);

        pnlCuerpo.add(pnlForm, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlCuerpo, java.awt.BorderLayout.CENTER);

        pnlPie.setBackground(new java.awt.Color(242, 246, 251));
        pnlPie.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 22, 16, 22));
        pnlPie.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));

        btnProbar.setText("Probar conexión");
        btnProbar.setEstilo("SECUNDARIO");
        btnProbar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProbarActionPerformed(evt);
            }
        });
        pnlPie.add(btnProbar);

        btnCrear.setText("Crear base y tablas");
        btnCrear.setEstilo("SECUNDARIO");
        btnCrear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCrearActionPerformed(evt);
            }
        });
        pnlPie.add(btnCrear);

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

    private void cboAlmacenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboAlmacenActionPerformed
        habilitarCampos();
    }//GEN-LAST:event_cboAlmacenActionPerformed

    private void btnProbarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProbarActionPerformed
        aplicarSqlServer();
        ejecutar("Conectando a SQL Server...", () -> "Conexión correcta: " + RepositorioSQLServer.probar());
    }//GEN-LAST:event_btnProbarActionPerformed

    private void btnCrearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCrearActionPerformed
        aplicarSqlServer();
        ejecutar("Creando la base " + ConfigSqlServer.get("baseDatos") + "...", () -> {
            RepositorioSQLServer.crearEsquema();
            return "Base \"" + ConfigSqlServer.get("baseDatos") + "\" y tablas listas (con tarifas iniciales).";
        });
    }//GEN-LAST:event_btnCrearActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        aplicarSqlServer();
        ConfigSqlServer.guardar();
        String modo = MODOS[cboAlmacen.getSelectedIndex()];
        Config.set("almacenamiento", modo);
        Config.guardar();
        if (!modo.equals(modoInicial) && getOwner() != null) {
            JOptionPane.showMessageDialog(this,
                    "Guardado. Cierre y vuelva a abrir el programa para empezar a usar: " + cboAlmacen.getSelectedItem(),
                    "Base de datos", JOptionPane.INFORMATION_MESSAGE);
        }
        dispose();
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void habilitarCampos() {
        boolean sql = cboAlmacen.getSelectedIndex() == 1;
        for (javax.swing.JComponent c : new javax.swing.JComponent[]{txtServidor, txtInstancia, txtPuerto, txtBase,
            txtUsuario, txtClave, chkEncrypt, chkConfiar, btnProbar, btnCrear}) {
            c.setEnabled(sql);
        }
    }

    /** Pasa lo escrito en pantalla a la configuracion en memoria (todavia no se guarda el archivo). */
    private void aplicarSqlServer() {
        ConfigSqlServer.set("servidor", txtServidor.getText());
        ConfigSqlServer.set("instancia", txtInstancia.getText());
        ConfigSqlServer.set("puerto", txtPuerto.getText());
        ConfigSqlServer.set("baseDatos", txtBase.getText());
        ConfigSqlServer.set("usuario", txtUsuario.getText());
        ConfigSqlServer.set("clave", new String(txtClave.getPassword()));
        ConfigSqlServer.set("encrypt", String.valueOf(chkEncrypt.isSelected()));
        ConfigSqlServer.set("trustServerCertificate", String.valueOf(chkConfiar.isSelected()));
    }

    /** Ejecuta la tarea sin congelar la ventana y muestra el resultado abajo. */
    private void ejecutar(String mensaje, Callable<String> tarea) {
        mostrar(mensaje, false);
        btnProbar.setEnabled(false);
        btnCrear.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return tarea.call();
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                habilitarCampos();
                try {
                    mostrar(get(), true);
                } catch (Exception e) {
                    Throwable causa = e.getCause() == null ? e : e.getCause();
                    mostrar("Error: " + causa.getMessage(), false);
                    lblEstado.setForeground(Ui.ROJO);
                }
            }
        }.execute();
    }

    private void mostrar(String texto, boolean ok) {
        lblEstado.setForeground(ok ? Ui.VERDE : Ui.TEXTO_SUAVE);
        lblEstado.setText("<html><body style='width:520px'>" + texto
                .replace("&", "&amp;").replace("<", "&lt;").replace("\n", "<br>") + "</body></html>");
        pack();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private playa.vista.BotonPlaya btnCancelar;
    private playa.vista.BotonPlaya btnCrear;
    private playa.vista.BotonPlaya btnGuardar;
    private playa.vista.BotonPlaya btnProbar;
    private javax.swing.JComboBox<String> cboAlmacen;
    private javax.swing.JCheckBox chkConfiar;
    private javax.swing.JCheckBox chkEncrypt;
    private javax.swing.JLabel lblAlmacen;
    private javax.swing.JLabel lblBase;
    private javax.swing.JLabel lblClave;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblInstancia;
    private javax.swing.JLabel lblPuerto;
    private javax.swing.JLabel lblServidor;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JPanel pnlCuerpo;
    private playa.vista.PanelEncabezado pnlEncabezado;
    private playa.vista.PanelTarjeta pnlForm;
    private javax.swing.JPanel pnlPie;
    private javax.swing.JTextField txtBase;
    private javax.swing.JPasswordField txtClave;
    private javax.swing.JTextField txtInstancia;
    private javax.swing.JTextField txtPuerto;
    private javax.swing.JTextField txtServidor;
    private javax.swing.JTextField txtUsuario;
    // End of variables declaration//GEN-END:variables
}
