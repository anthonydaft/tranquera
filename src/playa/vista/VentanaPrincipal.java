// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.vista;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import playa.Config;
import playa.datos.DatosException;
import playa.negocio.Formato;
import playa.negocio.ServicioPlaya;
import playa.reportes.EditorExcel;

/**
 * Menu principal con los botones INGRESO y SALIDA.
 * Tiene un campo listo para el escaner: al pasar un ticket se abre la Salida.
 *
 * Formulario de NetBeans: el diseno se edita en VentanaPrincipal.form (pestana "Design").
 */
public class VentanaPrincipal extends javax.swing.JFrame {

    private static final DateTimeFormatter FECHA_LARGA =
            DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", new Locale("es", "PE"));

    private final ServicioPlaya servicio;

    public VentanaPrincipal(ServicioPlaya servicio) {
        this.servicio = servicio;
        initComponents();
        personalizar();
    }

    /** Ajustes que no se hacen en el editor visual (textos de config, atajos, temporizadores). */
    private void personalizar() {
        Ui.prepararVentana(this);
        setTitle("Tranquera - " + Config.get("playa.nombre"));
        lblTitulo.setText(Config.get("playa.nombre"));
        pnlEstado.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Ui.BORDE));
        Ui.estilizarCampo(txtEscaner);

        Ui.atajo(getRootPane(), "F1", this::abrirIngreso);
        Ui.atajo(getRootPane(), "F2", () -> abrirSalida(null));
        Ui.atajo(getRootPane(), "F3", () -> abrirListado(false));
        Ui.atajo(getRootPane(), "F4", () -> abrirListado(true));
        Ui.atajo(getRootPane(), "F5", this::abrirReportes);
        Ui.atajo(getRootPane(), "F6", this::abrirEditorExcel);

        actualizarReloj();
        actualizarEstado();
        new Timer(1_000, e -> actualizarReloj()).start();
        new Timer(30_000, e -> actualizarEstado()).start();
        setSize(1060, 640);
        setLocationRelativeTo(null);
        SwingUtilities.invokeLater(txtEscaner::requestFocusInWindow);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlEncabezado = new playa.vista.PanelEncabezado();
        pnlTitulos = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        pnlReloj = new javax.swing.JPanel();
        lblHora = new javax.swing.JLabel();
        lblFecha = new javax.swing.JLabel();
        pnlCuerpo = new javax.swing.JPanel();
        pnlAcciones = new javax.swing.JPanel();
        btnIngreso = new playa.vista.BotonPlaya();
        btnSalida = new playa.vista.BotonPlaya();
        pnlInferior = new javax.swing.JPanel();
        pnlEscaner = new playa.vista.PanelTarjeta();
        lblEscaner = new javax.swing.JLabel();
        txtEscaner = new javax.swing.JTextField();
        lblEscanerAyuda = new javax.swing.JLabel();
        pnlBotones = new javax.swing.JPanel();
        btnEnPlaya = new playa.vista.BotonPlaya();
        btnCaja = new playa.vista.BotonPlaya();
        btnReportes = new playa.vista.BotonPlaya();
        btnEditorExcel = new playa.vista.BotonPlaya();
        btnBaseDatos = new playa.vista.BotonPlaya();
        btnConfig = new playa.vista.BotonPlaya();
        pnlEstado = new javax.swing.JPanel();
        lblEnPlaya = new javax.swing.JLabel();
        lblCaja = new javax.swing.JLabel();
        lblAlmacen = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Tranquera");
        setMinimumSize(new java.awt.Dimension(900, 560));

        pnlEncabezado.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 26, 18, 26));
        pnlEncabezado.setLayout(new java.awt.BorderLayout());

        pnlTitulos.setOpaque(false);
        pnlTitulos.setLayout(new java.awt.GridLayout(2, 1));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setText("TRANQUERA");
        pnlTitulos.add(lblTitulo);

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblSubtitulo.setForeground(new java.awt.Color(191, 217, 247));
        lblSubtitulo.setText("Sistema de playa de estacionamiento");
        pnlTitulos.add(lblSubtitulo);

        pnlEncabezado.add(pnlTitulos, java.awt.BorderLayout.LINE_START);

        pnlReloj.setOpaque(false);
        pnlReloj.setLayout(new java.awt.GridLayout(2, 1));

        lblHora.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblHora.setForeground(new java.awt.Color(255, 255, 255));
        lblHora.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblHora.setText("00:00");
        pnlReloj.add(lblHora);

        lblFecha.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblFecha.setForeground(new java.awt.Color(191, 217, 247));
        lblFecha.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblFecha.setText("fecha");
        pnlReloj.add(lblFecha);

        pnlEncabezado.add(pnlReloj, java.awt.BorderLayout.LINE_END);

        getContentPane().add(pnlEncabezado, java.awt.BorderLayout.PAGE_START);

        pnlCuerpo.setBackground(new java.awt.Color(242, 246, 251));
        pnlCuerpo.setBorder(javax.swing.BorderFactory.createEmptyBorder(22, 26, 16, 26));
        pnlCuerpo.setLayout(new java.awt.BorderLayout(0, 16));

        pnlAcciones.setOpaque(false);
        pnlAcciones.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        btnIngreso.setText("INGRESO");
        btnIngreso.setFont(new java.awt.Font("Segoe UI", 1, 34)); // NOI18N
        btnIngreso.setEstilo("PRIMARIO");
        btnIngreso.setRadio(22);
        btnIngreso.setSubtitulo("F1  ·  Registrar vehículo");
        btnIngreso.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIngresoActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnIngreso);

        btnSalida.setText("SALIDA");
        btnSalida.setFont(new java.awt.Font("Segoe UI", 1, 34)); // NOI18N
        btnSalida.setEstilo("OSCURO");
        btnSalida.setRadio(22);
        btnSalida.setSubtitulo("F2  ·  Cobrar y emitir comprobante");
        btnSalida.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSalidaActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnSalida);

        pnlCuerpo.add(pnlAcciones, java.awt.BorderLayout.CENTER);

        pnlInferior.setOpaque(false);
        pnlInferior.setLayout(new java.awt.BorderLayout(0, 14));

        pnlEscaner.setRelleno(10);
        pnlEscaner.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 12, 2));

        lblEscaner.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblEscaner.setForeground(new java.awt.Color(11, 37, 69));
        lblEscaner.setText("Escanear ticket para salida:");
        pnlEscaner.add(lblEscaner);

        txtEscaner.setColumns(12);
        txtEscaner.setFont(new java.awt.Font("Consolas", 1, 22)); // NOI18N
        txtEscaner.setToolTipText("Pase el lector por el código de barras del ticket (o escriba la placa) y pulse Enter");
        txtEscaner.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtEscanerActionPerformed(evt);
            }
        });
        pnlEscaner.add(txtEscaner);

        lblEscanerAyuda.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblEscanerAyuda.setForeground(new java.awt.Color(91, 107, 130));
        lblEscanerAyuda.setText("El lector abre la salida solo");
        pnlEscaner.add(lblEscanerAyuda);

        pnlInferior.add(pnlEscaner, java.awt.BorderLayout.PAGE_START);

        pnlBotones.setOpaque(false);
        pnlBotones.setLayout(new java.awt.GridLayout(1, 6, 10, 0));

        btnEnPlaya.setText("Vehículos en playa");
        btnEnPlaya.setEstilo("SECUNDARIO");
        btnEnPlaya.setSubtitulo("F3");
        btnEnPlaya.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEnPlayaActionPerformed(evt);
            }
        });
        pnlBotones.add(btnEnPlaya);

        btnCaja.setText("Caja del día");
        btnCaja.setEstilo("SECUNDARIO");
        btnCaja.setSubtitulo("F4");
        btnCaja.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCajaActionPerformed(evt);
            }
        });
        pnlBotones.add(btnCaja);

        btnReportes.setText("Reportes Excel");
        btnReportes.setEstilo("SECUNDARIO");
        btnReportes.setSubtitulo("F5");
        btnReportes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReportesActionPerformed(evt);
            }
        });
        pnlBotones.add(btnReportes);

        btnEditorExcel.setText("Editor Excel (VBA)");
        btnEditorExcel.setEstilo("SECUNDARIO");
        btnEditorExcel.setSubtitulo("F6");
        btnEditorExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditorExcelActionPerformed(evt);
            }
        });
        pnlBotones.add(btnEditorExcel);

        btnBaseDatos.setText("Base de datos");
        btnBaseDatos.setEstilo("SECUNDARIO");
        btnBaseDatos.setSubtitulo("SQL Server");
        btnBaseDatos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBaseDatosActionPerformed(evt);
            }
        });
        pnlBotones.add(btnBaseDatos);

        btnConfig.setText("Configuración");
        btnConfig.setEstilo("SECUNDARIO");
        btnConfig.setSubtitulo("Impresora y ticket");
        btnConfig.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConfigActionPerformed(evt);
            }
        });
        pnlBotones.add(btnConfig);

        pnlInferior.add(pnlBotones, java.awt.BorderLayout.CENTER);

        pnlCuerpo.add(pnlInferior, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(pnlCuerpo, java.awt.BorderLayout.CENTER);

        pnlEstado.setBackground(new java.awt.Color(227, 240, 252));
        pnlEstado.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 22, 7));

        lblEnPlaya.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblEnPlaya.setForeground(new java.awt.Color(11, 37, 69));
        lblEnPlaya.setText("En playa: 0");
        pnlEstado.add(lblEnPlaya);

        lblCaja.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblCaja.setForeground(new java.awt.Color(46, 125, 50));
        lblCaja.setText("Caja de hoy: S/ 0.00");
        pnlEstado.add(lblCaja);

        lblAlmacen.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblAlmacen.setForeground(new java.awt.Color(91, 107, 130));
        lblAlmacen.setText("Datos:");
        pnlEstado.add(lblAlmacen);

        getContentPane().add(pnlEstado, java.awt.BorderLayout.PAGE_END);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnIngresoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIngresoActionPerformed
        abrirIngreso();
    }//GEN-LAST:event_btnIngresoActionPerformed

    private void btnSalidaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalidaActionPerformed
        abrirSalida(null);
    }//GEN-LAST:event_btnSalidaActionPerformed

    private void txtEscanerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEscanerActionPerformed
        String codigo = txtEscaner.getText();
        txtEscaner.setText("");
        if (!codigo.trim().isEmpty()) {
            abrirSalida(codigo);
        }
    }//GEN-LAST:event_txtEscanerActionPerformed

    private void btnEnPlayaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEnPlayaActionPerformed
        abrirListado(false);
    }//GEN-LAST:event_btnEnPlayaActionPerformed

    private void btnCajaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCajaActionPerformed
        abrirListado(true);
    }//GEN-LAST:event_btnCajaActionPerformed

    private void btnReportesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReportesActionPerformed
        abrirReportes();
    }//GEN-LAST:event_btnReportesActionPerformed

    private void btnEditorExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditorExcelActionPerformed
        abrirEditorExcel();
    }//GEN-LAST:event_btnEditorExcelActionPerformed

    private void btnBaseDatosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBaseDatosActionPerformed
        new DialogoBaseDatos(this).setVisible(true);
        enfocarEscaner();
    }//GEN-LAST:event_btnBaseDatosActionPerformed

    private void btnConfigActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfigActionPerformed
        new DialogoConfiguracion(this).setVisible(true);
        lblTitulo.setText(Config.get("playa.nombre"));
        enfocarEscaner();
    }//GEN-LAST:event_btnConfigActionPerformed

    // ------------------------------------------------------------------ acciones

    private void abrirIngreso() {
        new VentanaIngreso(this, servicio).setVisible(true);
        enfocarEscaner();
    }

    private void abrirSalida(String codigo) {
        new VentanaSalida(this, servicio, codigo).setVisible(true);
        enfocarEscaner();
    }

    private void abrirListado(boolean caja) {
        new VentanaListados(this, servicio, caja).setVisible(true);
        enfocarEscaner();
    }

    private void abrirReportes() {
        new VentanaReportes(this, servicio).setVisible(true);
        enfocarEscaner();
    }

    /** Abre el libro de Excel con el formulario VBA, cargando un reporte de hoy. */
    private void abrirEditorExcel() {
        try {
            LocalDate hoy = LocalDate.now();
            EditorExcel.exportarYAbrir(servicio, hoy, hoy);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Editor Excel", JOptionPane.WARNING_MESSAGE);
        }
        enfocarEscaner();
    }

    private void enfocarEscaner() {
        actualizarEstado();
        txtEscaner.requestFocusInWindow();
    }

    private void actualizarReloj() {
        LocalDateTime ahora = LocalDateTime.now();
        lblHora.setText(Formato.hora(ahora));
        String f = FECHA_LARGA.format(ahora);
        lblFecha.setText(Character.toUpperCase(f.charAt(0)) + f.substring(1));
    }

    private void actualizarEstado() {
        try {
            int dentro = servicio.listarEnPlaya().size();
            String caja = Formato.soles(ServicioPlaya.sumarTotales(servicio.listarSalidasDelDia(LocalDate.now())));
            lblEnPlaya.setText("En playa: " + dentro + " vehículo(s)");
            lblCaja.setText("Caja de hoy: " + caja);
            lblAlmacen.setText("Datos: " + servicio.descripcionAlmacen());
        } catch (DatosException e) {
            lblEnPlaya.setText("Error de datos: " + e.getMessage());
        }
    }

    public static void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(null, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private playa.vista.BotonPlaya btnBaseDatos;
    private playa.vista.BotonPlaya btnCaja;
    private playa.vista.BotonPlaya btnConfig;
    private playa.vista.BotonPlaya btnEditorExcel;
    private playa.vista.BotonPlaya btnEnPlaya;
    private playa.vista.BotonPlaya btnIngreso;
    private playa.vista.BotonPlaya btnReportes;
    private playa.vista.BotonPlaya btnSalida;
    private javax.swing.JLabel lblAlmacen;
    private javax.swing.JLabel lblCaja;
    private javax.swing.JLabel lblEnPlaya;
    private javax.swing.JLabel lblEscaner;
    private javax.swing.JLabel lblEscanerAyuda;
    private javax.swing.JLabel lblFecha;
    private javax.swing.JLabel lblHora;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlBotones;
    private javax.swing.JPanel pnlCuerpo;
    private playa.vista.PanelEncabezado pnlEncabezado;
    private playa.vista.PanelTarjeta pnlEscaner;
    private javax.swing.JPanel pnlEstado;
    private javax.swing.JPanel pnlInferior;
    private javax.swing.JPanel pnlReloj;
    private javax.swing.JPanel pnlTitulos;
    private javax.swing.JTextField txtEscaner;
    // End of variables declaration//GEN-END:variables
}
