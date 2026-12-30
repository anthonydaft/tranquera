// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.impresion;

import playa.Config;
import playa.modelo.Ingreso;
import playa.negocio.CalculadoraCobro;
import playa.negocio.Formato;

/** Arma el contenido del TICKET de ingreso y de la BOLETA de salida. */
public final class Plantillas {

    private Plantillas() { }

    private static void encabezado(DocumentoTicket d) {
        d.titulo(Config.get("playa.nombre"));
        if (!Config.get("playa.ruc").isEmpty()) {
            d.centro("RUC " + Config.get("playa.ruc"));
        }
        if (!Config.get("playa.direccion").isEmpty()) {
            d.centro(Config.get("playa.direccion"));
        }
        if (!Config.get("playa.telefono").isEmpty()) {
            d.centro("Tel. " + Config.get("playa.telefono"));
        }
    }

    /** Ticket que se entrega al cliente al ingresar (con codigo de barras). */
    public static DocumentoTicket ticketIngreso(Ingreso i) {
        DocumentoTicket d = new DocumentoTicket(Config.getInt("impresora.columnas", 32));
        encabezado(d);
        d.separador();
        d.negrita("TICKET DE INGRESO", DocumentoTicket.Alineacion.CENTRO);
        d.centro("N. " + i.getCodigoTicket());
        d.separador();
        d.grande(i.getPlaca(), DocumentoTicket.Alineacion.CENTRO);
        d.par("Tipo:", i.getTipo());
        d.par("Fecha:", Formato.fecha(i.getFechaIngreso()));
        d.par("Hora ingreso:", Formato.hora(i.getFechaIngreso()));
        d.par("Tarifa x hora:", Formato.soles(i.getTarifaHora()));
        d.separador();
        d.codigoBarras(i.getCodigoTicket());
        d.vacia();
        d.centro("Conserve este ticket.");
        d.centro("Fraccion de hora = hora completa");
        return d;
    }

    /** Boleta / comprobante que se entrega al salir. */
    public static DocumentoTicket boleta(Ingreso i) {
        DocumentoTicket d = new DocumentoTicket(Config.getInt("impresora.columnas", 32));
        encabezado(d);
        d.separador();
        // Nota: no es boleta electronica SUNAT; es el comprobante interno de la playa.
        d.negrita("COMPROBANTE DE SALIDA", DocumentoTicket.Alineacion.CENTRO);
        d.centro(i.getNroBoleta());
        d.centro("Emision: " + Formato.fechaHora(i.getFechaSalida()));
        d.separador();
        d.par("Placa:", i.getPlaca());
        d.par("Tipo:", i.getTipo());
        d.par("Ticket:", i.getCodigoTicket());
        d.par("Ingreso:", Formato.fechaHora(i.getFechaIngreso()));
        d.par("Salida:", Formato.fechaHora(i.getFechaSalida()));
        d.par("Tiempo:", CalculadoraCobro.tiempoTexto(i.getFechaIngreso(), i.getFechaSalida()));
        d.separador();
        d.par("Horas cobradas:", String.valueOf(i.getHoras()));
        d.par("Tarifa x hora:", Formato.soles(i.getTarifaHora()));
        d.separador();
        d.grande("TOTAL " + Formato.soles(i.getTotal()), DocumentoTicket.Alineacion.CENTRO);
        d.separador();
        d.centro("Gracias por su preferencia");
        return d;
    }
}
