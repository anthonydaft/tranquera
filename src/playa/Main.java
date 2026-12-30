// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import playa.datos.DatosException;
import playa.datos.Repositorio;
import playa.datos.RepositorioArchivo;
import playa.datos.RepositorioMySQL;
import playa.datos.RepositorioSQLServer;
import playa.negocio.ServicioPlaya;
import playa.vista.DialogoBaseDatos;
import playa.vista.Ui;
import playa.vista.VentanaPrincipal;

/** Tranquera: sistema para playas de estacionamiento. */
public class Main {

    public static void main(String[] args) {
        Ui.aplicarAspecto();
        SwingUtilities.invokeLater(Main::iniciar);
    }

    private static void iniciar() {
        Repositorio repo = abrirRepositorio();
        if (repo == null) {
            System.exit(1);
            return;
        }
        new VentanaPrincipal(new ServicioPlaya(repo)).setVisible(true);
    }

    /**
     * Abre el almacenamiento configurado (ARCHIVO, SQLSERVER o MYSQL).
     * Si la base de datos no responde, deja configurarla o seguir con el archivo local.
     */
    private static Repositorio abrirRepositorio() {
        while (true) {
            String modo = Config.get("almacenamiento").toUpperCase();
            try {
                switch (modo) {
                    case "SQLSERVER":
                        return new RepositorioSQLServer();
                    case "MYSQL":
                        return new RepositorioMySQL();
                    default:
                        return new RepositorioArchivo();
                }
            } catch (DatosException e) {
                if (!"SQLSERVER".equals(modo) && !"MYSQL".equals(modo)) {
                    VentanaPrincipal.mostrarError(e.getMessage());
                    return null;
                }
                Object[] opciones = {"Configurar base de datos", "Usar archivo local esta vez", "Salir"};
                int r = JOptionPane.showOptionDialog(null, e.getMessage(), "No se pudo abrir la base de datos",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, opciones, opciones[0]);
                if (r == 0) {
                    new DialogoBaseDatos(null).setVisible(true);
                } else if (r == 1) {
                    try {
                        return new RepositorioArchivo();
                    } catch (DatosException e2) {
                        VentanaPrincipal.mostrarError(e2.getMessage());
                        return null;
                    }
                } else {
                    return null;
                }
            }
        }
    }
}
