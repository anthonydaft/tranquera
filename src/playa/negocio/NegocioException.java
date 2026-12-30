// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.negocio;

/** Error de regla de negocio (placa invalida, ya esta en playa, etc.). Se muestra al usuario. */
public class NegocioException extends Exception {
    public NegocioException(String mensaje) {
        super(mensaje);
    }
}
