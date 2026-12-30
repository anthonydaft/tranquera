// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.modelo;

import java.math.BigDecimal;

/** Tipo de vehiculo con su tarifa por hora. */
public class TipoVehiculo {

    private final String nombre;
    private final BigDecimal tarifaHora;

    public TipoVehiculo(String nombre, BigDecimal tarifaHora) {
        this.nombre = nombre.trim().toUpperCase();
        this.tarifaHora = tarifaHora.setScale(2, java.math.RoundingMode.HALF_UP);
    }

    public String getNombre() { return nombre; }

    public BigDecimal getTarifaHora() { return tarifaHora; }

    /** Texto que aparece en el combo: "AUTO  - S/ 4.50 x hora" */
    @Override
    public String toString() {
        return nombre + "  -  S/ " + tarifaHora + " x hora";
    }
}
