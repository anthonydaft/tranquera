// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.datos;

import java.time.LocalDate;
import java.util.List;
import playa.modelo.Ingreso;
import playa.modelo.TipoVehiculo;

/** Operaciones de datos. Implementaciones: archivo CSV, SQL Server y MySQL. */
public interface Repositorio {

    List<TipoVehiculo> listarTipos() throws DatosException;

    /** Guarda un ingreso nuevo y le asigna su id. */
    void insertarIngreso(Ingreso ingreso) throws DatosException;

    /** Actualiza un ingreso existente (al dar salida). */
    void actualizarIngreso(Ingreso ingreso) throws DatosException;

    Ingreso buscarPorId(int id) throws DatosException;

    /** Devuelve el vehiculo con esa placa que sigue EN_PLAYA, o null. */
    Ingreso buscarEnPlayaPorPlaca(String placa) throws DatosException;

    List<Ingreso> listarEnPlaya() throws DatosException;

    List<Ingreso> listarSalidasDelDia(LocalDate dia) throws DatosException;

    /** Registros que ingresaron o salieron entre esas fechas (inclusive). Para los reportes. */
    List<Ingreso> listarEntre(LocalDate desde, LocalDate hasta) throws DatosException;

    /** Siguiente correlativo de boleta (1, 2, 3...). */
    int siguienteNumeroBoleta() throws DatosException;
}
