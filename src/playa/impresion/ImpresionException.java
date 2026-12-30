// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.impresion;

/** Problema con la impresora (no encontrada, sin papel, desconectada...). */
public class ImpresionException extends Exception {
    public ImpresionException(String mensaje) {
        super(mensaje);
    }
}
