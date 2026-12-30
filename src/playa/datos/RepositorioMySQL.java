// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import playa.Config;

/**
 * Version con MySQL. Para usarla:
 *  1) Ejecutar sql/playa.sql en MySQL.
 *  2) Copiar el driver mysql-connector-j-X.jar en la carpeta lib/.
 *  3) En config.properties poner almacenamiento=MYSQL y los datos de conexion.
 */
public class RepositorioMySQL extends RepositorioJdbc {

    public RepositorioMySQL() throws DatosException {
        probarConexion("¿Esta el driver mysql-connector-j en la carpeta lib/?");
    }

    @Override
    protected Connection conectar() throws SQLException {
        return DriverManager.getConnection(
                Config.get("mysql.url"), Config.get("mysql.usuario"), Config.get("mysql.clave"));
    }

    @Override
    protected String motor() {
        return "MySQL";
    }
}
