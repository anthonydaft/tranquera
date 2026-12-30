// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.vista;

import java.awt.Window;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import playa.datos.DatosException;
import playa.impresion.Plantillas;
import playa.modelo.Ingreso;
import playa.negocio.Formato;
import playa.negocio.ServicioPlaya;

/**
 * Dos listados en una sola ventana:
 *  - Vehiculos en playa (con opcion de reimprimir el ticket).
 *  - Caja del dia (salidas cobradas hoy, total y exportacion a Excel).
 *
 * Formulario de NetBeans: el diseno se edita en VentanaListados.form.
 */
public class VentanaListados extends javax.swing.JDialog {

    private final ServicioPlaya servicio;
    private final boolean modoCaja;
    private List<Ingreso> datos = new ArrayList<>();

    public VentanaListados(Window padre, ServicioPlaya servicio, boolean modoCaja) {
        super(padre, ModalityType.APPLICATION_MODAL);
        this.servicio = servicio;
        this.modoCaja = modoCaja;
        initComponents();
        personalizar();
    }

    private void personalizar() {
        Ui.prepararVentana(this);
        Ui.cerrarConEscape(this);
        setTitle(modoCaja ? "Caja del día" : "Vehículos en playa");
        lblTitulo.setText(modoCaja ? "CAJA DEL DÍA" : "VEHÍCULOS EN PLAYA");
        lblSubtitulo.setText(modoCaja
                ? "Salidas cobradas hoy, " + Formato.fecha(LocalDate.now().atStartOfDay())
                : "Vehículos que siguen dentro de la playa");
        btnReimprimir.setText(modoCaja ? "Reimprimir comprobante" : "Reimprimir ticket");
        btnExcel.setVisible(modoCaja);
        try {
            cargar();
        } catch (DatosException e) {
            JOptionPane.showMessageDialog(getOwner(), e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        Ui.estilizarTabla(tblDatos);
        setSize(900, 540);
        setLocationRelativeTo(getOwner());
    }

    private void cargar() throws DatosException {
        DefaultTableModel modelo;
        if (modoCaja) {
            datos = servicio.listarSalidasDelDia(LocalDate.now());
            modelo = modeloSoloLectura("Comprobante", "Placa", "Tipo", "Ingreso", "Salida", "Horas", "Total");
            for (Ingreso i : datos) {
                modelo.addRow(new Object[]{i.getNroBoleta(), i.getPlaca(), i.getTipo(),
                    Formato.fechaHora(i.getFechaIngreso()), Formato.hora(i.getFechaSalida()),
                    i.getHoras(), Formato.soles(i.getTotal())});
            }
            lblResumen.setText(datos.size() + " salida(s)   ·   TOTAL: " + Formato.soles(ServicioPlaya.sumarTotales(datos)));
        } else {
            datos = servicio.listarEnPlaya();
            modelo = modeloSoloLectura("Ticket", "Placa", "Tipo", "Fecha", "Hora ingreso", "Tarifa");
            for (Ingreso i : datos) {
                modelo.addRow(new Object[]{i.getCodigoTicket(), i.getPlaca(), i.getTipo(),
                    Formato.fecha(i.getFechaIngreso()), Formato.hora(i.getFechaIngreso()),
                    Formato.soles(i.getTarifaHora())});
            }
            lblResumen.setText(datos.size() + " vehículo(s) dentro");
        }
        tblDatos.setModel(modelo);
    }

    private static DefaultTableModel modeloSoloLectura(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlEncabezado = new playa.vista.PanelEncabezado();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        pnlCuerpo = new javax.swing.JPanel();
        scrTabla = new javax.swing.JScrollPane();
        tblDatos = new javax.swing.JTable();
        pnlAbajo = new javax.swing.JPanel();
        lblResumen = new javax.swing.JLabel();
        pnlBotones = new javax.swing.JPanel();
        btnExcel = new playa.vista.BotonPlaya();
        btnReimprimir = new playa.vista.BotonPlaya();
        btnCerrar = new playa.vista.BotonPlaya();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Listado");

        pnlEncabezado.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 22, 14, 22));
        pnlEncabezado.setLayout(new java.awt.GridLayout(2, 1));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setText("LISTADO");
        pnlEncabezado.add(lblTitulo);

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtitulo.setForeground(new java.awt.Color(191, 217, 247));
        lblSubtitulo.setText(" ");
        pnlEncabezado.add(lblSubtitulo);

        getContentPane().add(pnlEncabezado, java.awt.BorderLayout.PAGE_START);

        pnlCuerpo.setBackground(new java.awt.Color(242, 246, 251));
        pnlCuerpo.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 22, 16, 22));
        pnlCuerpo.setLayout(new java.awt.BorderLayout(0, 12));

        tblDatos.setAutoCreateRowSorter(true);
        scrTabla.setViewportView(tblDatos);

        pnlCuerpo.add(scrTabla, java.awt.BorderLayout.CENTER);

        pnlAbajo.setOpaque(false);
        pnlAbajo.setLayout(new java.awt.BorderLayout(16, 0));

        lblResumen.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblResumen.setForeground(new java.awt.Color(11, 37, 69));
        lblResumen.setText(" ");
        pnlAbajo.add(lblResumen, java.awt.BorderLayout.CENTER);

        pnlBotones.setOpaque(false);
        pnlBotones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));

        btnExcel.setText("Exportar a Excel");
        btnExcel.setEstilo("EXITO");
        btnExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExcelActionPerformed(evt);
            }
        });
        pnlBotones.add(btnExcel);

        btnReimprimir.setText("Reimprimir");
        btnReimprimir.setEstilo("PRIMARIO");
        btnReimprimir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReimprimirActionPerformed(evt);
            }
        });
        pnlBotones.add(btnReimprimir);

        btnCerrar.setText("Cerrar");
        btnCerrar.setEstilo("SECUNDARIO");
        btnCerrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCerrarActionPerformed(evt);
            }
        });
        pnlBotones.add(btnCerrar);

        pnlAbajo.add(pnlBotones, java.awt.BorderLayout.LINE_END);

        pnlCuerpo.add(pnlAbajo, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(pnlCuerpo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExcelActionPerformed
        LocalDate hoy = LocalDate.now();
        VentanaReportes.exportarConMensaje(this, servicio, hoy, hoy);
    }//GEN-LAST:event_btnExcelActionPerformed

    private void btnReimprimirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReimprimirActionPerformed
        int fila = tblDatos.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una fila.");
            return;
        }
        Ingreso i = datos.get(tblDatos.convertRowIndexToModel(fila));
        Impresion.imprimir(this, modoCaja ? Plantillas.boleta(i) : Plantillas.ticketIngreso(i),
                modoCaja ? "Comprobante" : "Ticket");
    }//GEN-LAST:event_btnReimprimirActionPerformed

    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        dispose();
    }//GEN-LAST:event_btnCerrarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private playa.vista.BotonPlaya btnCerrar;
    private playa.vista.BotonPlaya btnExcel;
    private playa.vista.BotonPlaya btnReimprimir;
    private javax.swing.JLabel lblResumen;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlAbajo;
    private javax.swing.JPanel pnlBotones;
    private javax.swing.JPanel pnlCuerpo;
    private playa.vista.PanelEncabezado pnlEncabezado;
    private javax.swing.JScrollPane scrTabla;
    private javax.swing.JTable tblDatos;
    // End of variables declaration//GEN-END:variables
}
