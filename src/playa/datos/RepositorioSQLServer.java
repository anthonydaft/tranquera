// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.datos;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import playa.ConfigSqlServer;

/**
 * Version con Microsoft SQL Server (Express, Developer o Standard).
 * La conexion se configura en sqlserver.properties (o desde el boton "Base de datos").
 * Driver: lib/mssql-jdbc.jar
 */
public class RepositorioSQLServer extends RepositorioJdbc {

    public RepositorioSQLServer() throws DatosException {
        probarConexion("Revise sqlserver.properties (servidor, instancia, usuario y clave)\n"
                + "o use el boton \"Base de datos\" para crear la base y las tablas.");
    }

    @Override
    protected Connection conectar() throws SQLException {
        return abrir(true);
    }

    @Override
    protected String motor() {
        return "SQL Server";
    }

    private static Connection abrir(boolean conBase) throws SQLException {
        Drivers.cargar();
        return DriverManager.getConnection(ConfigSqlServer.url(conBase),
                ConfigSqlServer.get("usuario"), ConfigSqlServer.get("clave"));
    }

    /** Prueba la conexion al servidor (sin exigir que exista la base). Devuelve la version. */
    public static String probar() throws SQLException {
        try (Connection cn = abrir(false)) {
            DatabaseMetaData md = cn.getMetaData();
            return md.getDatabaseProductName() + " " + md.getDatabaseProductVersion();
        }
    }

    /**
     * Crea la base de datos (si no existe), las tablas y los tipos de vehiculo con sus tarifas.
     * Es seguro ejecutarlo varias veces. Es lo mismo que sql/playa_sqlserver.sql.
     */
    public static void crearEsquema() throws SQLException {
        String base = ConfigSqlServer.get("baseDatos").replace("]", "]]");
        try (Connection cn = abrir(false); Statement st = cn.createStatement()) {
            st.execute("IF DB_ID(N'" + base.replace("'", "''") + "') IS NULL CREATE DATABASE [" + base + "]");
        }
        try (Connection cn = abrir(true); Statement st = cn.createStatement()) {
            st.execute("IF OBJECT_ID(N'dbo.tipo_vehiculo', N'U') IS NULL "
                    + "CREATE TABLE dbo.tipo_vehiculo ("
                    + " id INT IDENTITY(1,1) PRIMARY KEY,"
                    + " nombre VARCHAR(20) NOT NULL UNIQUE,"
                    + " tarifa_hora DECIMAL(8,2) NOT NULL,"
                    + " activo BIT NOT NULL DEFAULT 1)");
            st.execute("IF OBJECT_ID(N'dbo.ingreso', N'U') IS NULL "
                    + "CREATE TABLE dbo.ingreso ("
                    + " id INT IDENTITY(1,1) PRIMARY KEY,"
                    + " placa VARCHAR(10) NOT NULL,"
                    + " tipo VARCHAR(20) NOT NULL,"
                    + " tarifa_hora DECIMAL(8,2) NOT NULL,"
                    + " fecha_ingreso DATETIME2(0) NOT NULL,"
                    + " fecha_salida DATETIME2(0) NULL,"
                    + " horas INT NULL,"
                    + " total DECIMAL(10,2) NULL,"
                    + " estado VARCHAR(10) NOT NULL DEFAULT 'EN_PLAYA',"
                    + " nro_boleta VARCHAR(15) NULL)");
            st.execute("IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'ix_ingreso_placa_estado') "
                    + "CREATE INDEX ix_ingreso_placa_estado ON dbo.ingreso (placa, estado)");
            st.execute("IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'ux_ingreso_boleta') "
                    + "CREATE UNIQUE INDEX ux_ingreso_boleta ON dbo.ingreso (nro_boleta) WHERE nro_boleta IS NOT NULL");
            String[][] tipos = {{"MOTO", "2.50"}, {"AUTO", "4.50"}, {"CAMIONETA", "7.50"}, {"COMBI", "9.50"}, {"BUS", "12.00"}};
            for (String[] t : tipos) {
                st.execute("IF NOT EXISTS (SELECT 1 FROM dbo.tipo_vehiculo WHERE nombre = '" + t[0] + "') "
                        + "INSERT INTO dbo.tipo_vehiculo (nombre, tarifa_hora) VALUES ('" + t[0] + "', " + t[1] + ")");
            }
        }
    }
}
