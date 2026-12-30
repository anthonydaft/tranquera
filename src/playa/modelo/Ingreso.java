// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Un registro de estacionamiento: se crea en el INGRESO
 * y se completa en la SALIDA (horas, total y numero de boleta).
 */
public class Ingreso {

    public static final String EN_PLAYA = "EN_PLAYA";
    public static final String RETIRADO = "RETIRADO";

    private int id;
    private String placa;
    private String tipo;
    private BigDecimal tarifaHora;      // tarifa vigente al momento del ingreso
    private LocalDateTime fechaIngreso;
    private LocalDateTime fechaSalida;
    private int horas;
    private BigDecimal total;
    private String estado = EN_PLAYA;
    private String nroBoleta;

    /** Codigo que va en el codigo de barras del ticket (6 digitos). */
    public String getCodigoTicket() {
        return String.format("%06d", id);
    }

    public boolean estaEnPlaya() { return EN_PLAYA.equals(estado); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public BigDecimal getTarifaHora() { return tarifaHora; }
    public void setTarifaHora(BigDecimal tarifaHora) { this.tarifaHora = tarifaHora; }

    public LocalDateTime getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDateTime fechaIngreso) { this.fechaIngreso = fechaIngreso; }

    public LocalDateTime getFechaSalida() { return fechaSalida; }
    public void setFechaSalida(LocalDateTime fechaSalida) { this.fechaSalida = fechaSalida; }

    public int getHoras() { return horas; }
    public void setHoras(int horas) { this.horas = horas; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getNroBoleta() { return nroBoleta; }
    public void setNroBoleta(String nroBoleta) { this.nroBoleta = nroBoleta; }
}
