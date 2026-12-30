// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.vista;

import java.awt.Component;
import java.awt.Cursor;
import java.awt.Window;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;
import playa.modelo.Ingreso;
import playa.negocio.Formato;
import playa.negocio.ServicioPlaya;
import playa.reportes.DatosReporte;
import playa.reportes.EditorExcel;
import playa.reportes.ReporteExcel;

/**
 * Reportes por periodo: resumen por tipo, caja por dia y detalle.
 * Exporta a Excel (.xlsx) y abre el editor VBA (excel/EditorReportes.xlsm).
 *
 * Formulario de NetBeans: el diseno se edita en VentanaReportes.form.
 */
public class VentanaReportes extends javax.swing.JDialog {

    private final ServicioPlaya servicio;
    private boolean ajustando;

    public VentanaReportes(Window padre, ServicioPlaya servicio) {
        super(padre, ModalityType.APPLICATION_MODAL);
        this.servicio = servicio;
        initComponents();
        personalizar();
    }

    private void personalizar() {
        Ui.prepararVentana(this);
        Ui.cerrarConEscape(this);
        for (JSpinner s : new JSpinner[]{spnDesde, spnHasta}) {
            s.setModel(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
            s.setEditor(new JSpinner.DateEditor(s, "dd/MM/yyyy"));
            s.addChangeListener(e -> {
                if (!ajustando) {
                    cboPeriodo.setSelectedIndex(5);   // Personalizado
                }
            });
        }
        for (javax.swing.JTable t : new javax.swing.JTable[]{tblTipo, tblDia, tblDetalle}) {
            Ui.estilizarTabla(t);
        }
        aplicarPeriodo();
        consultar();
        setSize(1100, 640);
        setLocationRelativeTo(getOwner());
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlEncabezado = new playa.vista.PanelEncabezado();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        pnlCuerpo = new javax.swing.JPanel();
        pnlFiltros = new playa.vista.PanelTarjeta();
        lblPeriodo = new javax.swing.JLabel();
        cboPeriodo = new javax.swing.JComboBox<>();
        lblDesde = new javax.swing.JLabel();
        spnDesde = new javax.swing.JSpinner();
        lblHasta = new javax.swing.JLabel();
        spnHasta = new javax.swing.JSpinner();
        btnConsultar = new playa.vista.BotonPlaya();
        tabs = new javax.swing.JTabbedPane();
        scrTipo = new javax.swing.JScrollPane();
        tblTipo = new javax.swing.JTable();
        scrDia = new javax.swing.JScrollPane();
        tblDia = new javax.swing.JTable();
        scrDetalle = new javax.swing.JScrollPane();
        tblDetalle = new javax.swing.JTable();
        pnlAbajo = new javax.swing.JPanel();
        lblTotales = new javax.swing.JLabel();
        pnlBotones = new javax.swing.JPanel();
        btnExportar = new playa.vista.BotonPlaya();
        btnEditor = new playa.vista.BotonPlaya();
        btnCarpeta = new playa.vista.BotonPlaya();
        btnCerrar = new playa.vista.BotonPlaya();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Reportes en Excel");

        pnlEncabezado.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 22, 14, 22));
        pnlEncabezado.setLayout(new java.awt.GridLayout(2, 1));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setText("REPORTES EN EXCEL");
        pnlEncabezado.add(lblTitulo);

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtitulo.setForeground(new java.awt.Color(191, 217, 247));
        lblSubtitulo.setText("Elija el periodo, revise el resumen y expórtelo a Excel o edítelo con el formulario VBA");
        pnlEncabezado.add(lblSubtitulo);

        getContentPane().add(pnlEncabezado, java.awt.BorderLayout.PAGE_START);

        pnlCuerpo.setBackground(new java.awt.Color(242, 246, 251));
        pnlCuerpo.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 22, 16, 22));
        pnlCuerpo.setLayout(new java.awt.BorderLayout(0, 12));

        pnlFiltros.setRelleno(10);
        pnlFiltros.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 2));

        lblPeriodo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblPeriodo.setText("Periodo");
        pnlFiltros.add(lblPeriodo);

        cboPeriodo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboPeriodo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Hoy", "Ayer", "Últimos 7 días", "Este mes", "Mes anterior", "Personalizado" }));
        cboPeriodo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboPeriodoActionPerformed(evt);
            }
        });
        pnlFiltros.add(cboPeriodo);

        lblDesde.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblDesde.setText("Desde");
        pnlFiltros.add(lblDesde);

        spnDesde.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        pnlFiltros.add(spnDesde);

        lblHasta.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblHasta.setText("Hasta");
        pnlFiltros.add(lblHasta);

        spnHasta.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        pnlFiltros.add(spnHasta);

        btnConsultar.setText("Consultar");
        btnConsultar.setEstilo("PRIMARIO");
        btnConsultar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConsultarActionPerformed(evt);
            }
        });
        pnlFiltros.add(btnConsultar);

        pnlCuerpo.add(pnlFiltros, java.awt.BorderLayout.PAGE_START);

        tabs.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        scrTipo.setViewportView(tblTipo);

        tabs.addTab("Resumen por tipo", scrTipo);

        scrDia.setViewportView(tblDia);

        tabs.addTab("Por día", scrDia);

        tblDetalle.setAutoCreateRowSorter(true);
        scrDetalle.setViewportView(tblDetalle);

        tabs.addTab("Detalle", scrDetalle);

        pnlCuerpo.add(tabs, java.awt.BorderLayout.CENTER);

        pnlAbajo.setOpaque(false);
        pnlAbajo.setLayout(new java.awt.BorderLayout(16, 0));

        lblTotales.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTotales.setForeground(new java.awt.Color(11, 37, 69));
        lblTotales.setText(" ");
        pnlAbajo.add(lblTotales, java.awt.BorderLayout.CENTER);

        pnlBotones.setOpaque(false);
        pnlBotones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));

        btnExportar.setText("Exportar a Excel");
        btnExportar.setEstilo("EXITO");
        btnExportar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportarActionPerformed(evt);
            }
        });
        pnlBotones.add(btnExportar);

        btnEditor.setText("Editar en Excel (VBA)");
        btnEditor.setEstilo("PRIMARIO");
        btnEditor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditorActionPerformed(evt);
            }
        });
        pnlBotones.add(btnEditor);

        btnCarpeta.setText("Abrir carpeta");
        btnCarpeta.setEstilo("SECUNDARIO");
        btnCarpeta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCarpetaActionPerformed(evt);
            }
        });
        pnlBotones.add(btnCarpeta);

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

    private void cboPeriodoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboPeriodoActionPerformed
        if (!ajustando && cboPeriodo.getSelectedIndex() < 5) {
            aplicarPeriodo();
            consultar();
        }
    }//GEN-LAST:event_cboPeriodoActionPerformed

    private void btnConsultarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConsultarActionPerformed
        consultar();
    }//GEN-LAST:event_btnConsultarActionPerformed

    private void btnExportarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarActionPerformed
        exportarConMensaje(this, servicio, fecha(spnDesde), fecha(spnHasta));
    }//GEN-LAST:event_btnExportarActionPerformed

    private void btnEditorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditorActionPerformed
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            EditorExcel.exportarYAbrir(servicio, fecha(spnDesde), fecha(spnHasta));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Editor Excel", JOptionPane.WARNING_MESSAGE);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }//GEN-LAST:event_btnEditorActionPerformed

    private void btnCarpetaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCarpetaActionPerformed
        try {
            Files.createDirectories(ReporteExcel.CARPETA);
            EditorExcel.abrir(ReporteExcel.CARPETA);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Carpeta", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnCarpetaActionPerformed

    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        dispose();
    }//GEN-LAST:event_btnCerrarActionPerformed

    // ------------------------------------------------------------------ logica

    private void aplicarPeriodo() {
        LocalDate hoy = LocalDate.now();
        LocalDate desde;
        LocalDate hasta = hoy;
        switch (cboPeriodo.getSelectedIndex()) {
            case 1:
                desde = hoy.minusDays(1);
                hasta = desde;
                break;
            case 2:
                desde = hoy.minusDays(6);
                break;
            case 3:
                desde = hoy.withDayOfMonth(1);
                break;
            case 4:
                desde = hoy.withDayOfMonth(1).minusMonths(1);
                hasta = hoy.withDayOfMonth(1).minusDays(1);
                break;
            default:
                desde = hoy;
        }
        ajustando = true;
        spnDesde.setValue(aDate(desde));
        spnHasta.setValue(aDate(hasta));
        ajustando = false;
    }

    private void consultar() {
        try {
            DatosReporte d = DatosReporte.generar(servicio, fecha(spnDesde), fecha(spnHasta));
            DefaultTableModel tipo = modelo("Tipo", "Ingresos", "Salidas cobradas", "Horas cobradas", "Total");
            for (DatosReporte.Fila f : d.porTipo) {
                tipo.addRow(new Object[]{f.nombre, f.ingresos, f.salidas, f.horas, Formato.soles(f.monto)});
            }
            tipo.addRow(new Object[]{"TOTAL", d.total.ingresos, d.total.salidas, d.total.horas, Formato.soles(d.total.monto)});
            tblTipo.setModel(tipo);

            DefaultTableModel dia = modelo("Fecha", "Ingresos", "Salidas cobradas", "Total");
            for (DatosReporte.Fila f : d.porDia) {
                dia.addRow(new Object[]{Formato.fecha(f.dia.atStartOfDay()), f.ingresos, f.salidas, Formato.soles(f.monto)});
            }
            tblDia.setModel(dia);

            DefaultTableModel det = modelo("Ticket", "Placa", "Tipo", "Ingreso", "Salida", "Horas", "Total", "Estado", "Comprobante");
            for (Ingreso i : d.detalle) {
                det.addRow(new Object[]{i.getCodigoTicket(), i.getPlaca(), i.getTipo(),
                    Formato.fechaHora(i.getFechaIngreso()), Formato.fechaHora(i.getFechaSalida()),
                    i.estaEnPlaya() ? "" : String.valueOf(i.getHoras()), i.estaEnPlaya() ? "" : Formato.soles(i.getTotal()),
                    i.estaEnPlaya() ? ReporteExcel.EN_PLAYA : ReporteExcel.COBRADO,
                    i.getNroBoleta() == null ? "" : i.getNroBoleta()});
            }
            tblDetalle.setModel(det);

            lblTotales.setText(d.total.ingresos + " ingresos  ·  " + d.total.salidas + " cobrados  ·  Caja "
                    + Formato.soles(d.total.monto) + (d.enPlaya > 0 ? "  ·  " + d.enPlaya + " aún en playa" : ""));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Reportes", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }

            @Override
            public Class<?> getColumnClass(int c) {
                return getRowCount() > 0 && getValueAt(0, c) instanceof Integer ? Integer.class : Object.class;
            }
        };
    }

    private static LocalDate fecha(JSpinner s) {
        return ((Date) s.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private static Date aDate(LocalDate d) {
        return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    /** Genera el Excel y pregunta si abrirlo. Se usa tambien desde "Caja del dia". */
    public static void exportarConMensaje(Component padre, ServicioPlaya servicio, LocalDate desde, LocalDate hasta) {
        try {
            Path archivo = ReporteExcel.generar(servicio, desde, hasta);
            Object[] opciones = {"Abrir en Excel", "Editar con formulario VBA", "Cerrar"};
            int r = JOptionPane.showOptionDialog(padre, "Reporte guardado en:\n" + archivo,
                    "Reporte en Excel", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opciones, opciones[0]);
            if (r == 0) {
                EditorExcel.abrirConExcel(archivo);
            } else if (r == 1) {
                EditorExcel.abrirEditor(archivo);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(padre, e.getMessage(), "Reporte en Excel", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private playa.vista.BotonPlaya btnCarpeta;
    private playa.vista.BotonPlaya btnCerrar;
    private playa.vista.BotonPlaya btnConsultar;
    private playa.vista.BotonPlaya btnEditor;
    private playa.vista.BotonPlaya btnExportar;
    private javax.swing.JComboBox<String> cboPeriodo;
    private javax.swing.JLabel lblDesde;
    private javax.swing.JLabel lblHasta;
    private javax.swing.JLabel lblPeriodo;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTotales;
    private javax.swing.JPanel pnlAbajo;
    private javax.swing.JPanel pnlBotones;
    private javax.swing.JPanel pnlCuerpo;
    private playa.vista.PanelEncabezado pnlEncabezado;
    private playa.vista.PanelTarjeta pnlFiltros;
    private javax.swing.JScrollPane scrDetalle;
    private javax.swing.JScrollPane scrDia;
    private javax.swing.JScrollPane scrTipo;
    private javax.swing.JSpinner spnDesde;
    private javax.swing.JSpinner spnHasta;
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JTable tblDetalle;
    private javax.swing.JTable tblDia;
    private javax.swing.JTable tblTipo;
    // End of variables declaration//GEN-END:variables
}
