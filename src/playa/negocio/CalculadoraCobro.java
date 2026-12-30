// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.negocio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Regla de cobro:
 *  - Toda fraccion de hora se cobra como hora completa.
 *  - Minimo se cobra 1 hora.
 *  - Tolerancia (opcional): si los minutos sobrantes son <= tolerancia, no se cobran.
 *
 * Ejemplo de la pizarra: AUTO (S/ 4.50) por 6 horas = S/ 27.00
 */
public final class CalculadoraCobro {

    private CalculadoraCobro() { }

    public static int calcularHoras(LocalDateTime ingreso, LocalDateTime salida, int toleranciaMinutos) {
        long minutos = Duration.between(ingreso, salida).toMinutes();
        if (minutos < 0) {
            minutos = 0;
        }
        long horas = minutos / 60;
        long resto = minutos % 60;
        if (resto > Math.max(0, toleranciaMinutos)) {
            horas++;
        }
        return (int) Math.max(1, horas);
    }

    public static BigDecimal calcularTotal(BigDecimal tarifaHora, int horas) {
        return tarifaHora.multiply(BigDecimal.valueOf(horas)).setScale(2, RoundingMode.HALF_UP);
    }

    /** Texto del tiempo real: "6 h 05 min" */
    public static String tiempoTexto(LocalDateTime ingreso, LocalDateTime salida) {
        long minutos = Math.max(0, Duration.between(ingreso, salida).toMinutes());
        return String.format("%d h %02d min", minutos / 60, minutos % 60);
    }
}
