// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.negocio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Formatos de fecha, hora y dinero usados en pantallas y tickets. */
public final class Formato {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Formato() { }

    public static String fecha(LocalDateTime f) { return f == null ? "" : FECHA.format(f); }

    public static String hora(LocalDateTime f) { return f == null ? "" : HORA.format(f); }

    public static String fechaHora(LocalDateTime f) { return f == null ? "" : FECHA_HORA.format(f); }

    public static String soles(BigDecimal monto) {
        return monto == null ? "" : "S/ " + monto.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }
}
