-- Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
-- SPDX-License-Identifier: AGPL-3.0-only
-- =====================================================================
--  Tranquera, sistema para playas de estacionamiento - Microsoft SQL Server
--  (Express, Developer o Standard; 2016 o superior)
--
--  Opcion 1: desde el programa, boton "Base de datos" > "Crear base y tablas".
--  Opcion 2: abrir este archivo en SQL Server Management Studio y ejecutarlo (F5).
--  Se puede ejecutar varias veces: no borra datos.
-- =====================================================================

IF DB_ID(N'Tranquera') IS NULL
    CREATE DATABASE Tranquera;
GO

USE Tranquera;
GO

IF OBJECT_ID(N'dbo.tipo_vehiculo', N'U') IS NULL
CREATE TABLE dbo.tipo_vehiculo (
    id           INT IDENTITY(1,1) PRIMARY KEY,
    nombre       VARCHAR(20)   NOT NULL UNIQUE,
    tarifa_hora  DECIMAL(8,2)  NOT NULL,
    activo       BIT           NOT NULL DEFAULT 1
);
GO

IF OBJECT_ID(N'dbo.ingreso', N'U') IS NULL
CREATE TABLE dbo.ingreso (
    id             INT IDENTITY(1,1) PRIMARY KEY,
    placa          VARCHAR(10)    NOT NULL,
    tipo           VARCHAR(20)    NOT NULL,
    tarifa_hora    DECIMAL(8,2)   NOT NULL,     -- tarifa vigente al ingresar
    fecha_ingreso  DATETIME2(0)   NOT NULL,
    fecha_salida   DATETIME2(0)   NULL,
    horas          INT            NULL,
    total          DECIMAL(10,2)  NULL,
    estado         VARCHAR(10)    NOT NULL DEFAULT 'EN_PLAYA',   -- EN_PLAYA / RETIRADO
    nro_boleta     VARCHAR(15)    NULL
);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'ix_ingreso_placa_estado')
    CREATE INDEX ix_ingreso_placa_estado ON dbo.ingreso (placa, estado);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'ux_ingreso_boleta')
    CREATE UNIQUE INDEX ux_ingreso_boleta ON dbo.ingreso (nro_boleta) WHERE nro_boleta IS NOT NULL;
GO

-- Tarifas iniciales (S/ por hora). Para cambiarlas: UPDATE dbo.tipo_vehiculo SET tarifa_hora = ... WHERE nombre = '...'
MERGE dbo.tipo_vehiculo AS t
USING (VALUES ('MOTO', 2.50), ('AUTO', 4.50), ('CAMIONETA', 7.50), ('COMBI', 9.50), ('BUS', 12.00))
      AS v (nombre, tarifa_hora)
ON t.nombre = v.nombre
WHEN NOT MATCHED THEN INSERT (nombre, tarifa_hora) VALUES (v.nombre, v.tarifa_hora);
GO

-- Usuario propio para el programa (opcional; cambie la clave):
-- CREATE LOGIN playa WITH PASSWORD = 'CambieEstaClave#2026';
-- CREATE USER playa FOR LOGIN playa;
-- ALTER ROLE db_datareader ADD MEMBER playa;
-- ALTER ROLE db_datawriter ADD MEMBER playa;
