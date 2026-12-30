-- Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
-- SPDX-License-Identifier: AGPL-3.0-only
-- Tranquera, sistema para playas de estacionamiento - MySQL 8
CREATE DATABASE IF NOT EXISTS playa CHARACTER SET utf8mb4;
USE playa;

CREATE TABLE IF NOT EXISTS tipo_vehiculo (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(20)  NOT NULL UNIQUE,
    tarifa_hora  DECIMAL(8,2) NOT NULL,
    activo       TINYINT(1)   NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS ingreso (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    placa          VARCHAR(10)  NOT NULL,
    tipo           VARCHAR(20)  NOT NULL,
    tarifa_hora    DECIMAL(8,2) NOT NULL,      -- tarifa vigente al ingresar
    fecha_ingreso  DATETIME     NOT NULL,
    fecha_salida   DATETIME     NULL,
    horas          INT          NULL,
    total          DECIMAL(10,2) NULL,
    estado         VARCHAR(10)  NOT NULL DEFAULT 'EN_PLAYA',  -- EN_PLAYA / RETIRADO
    nro_boleta     VARCHAR(15)  NULL UNIQUE,
    INDEX idx_placa_estado (placa, estado)
);

INSERT INTO tipo_vehiculo (nombre, tarifa_hora) VALUES
    ('MOTO', 2.50),
    ('AUTO', 4.50),
    ('CAMIONETA', 7.50),
    ('COMBI', 9.50),
    ('BUS', 12.00)
ON DUPLICATE KEY UPDATE tarifa_hora = VALUES(tarifa_hora);
