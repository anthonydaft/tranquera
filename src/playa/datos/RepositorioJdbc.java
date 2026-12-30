// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import playa.modelo.Ingreso;
import playa.modelo.TipoVehiculo;

/**
 * Parte comun de las bases de datos (SQL Server y MySQL).
 * Usa SQL estandar para que las mismas consultas sirvan en ambos motores.
 */
public abstract class RepositorioJdbc implements Repositorio {

    /** Abre una conexion nueva (se cierra al terminar cada operacion). */
    protected abstract Connection conectar() throws SQLException;

    /** Nombre para los mensajes de error: "SQL Server", "MySQL". */
    protected abstract String motor();

    /** Prueba la conexion al crear el repositorio. */
    protected void probarConexion(String ayuda) throws DatosException {
        Drivers.cargar();
        try (Connection cn = conectar()) {
            // solo prueba la conexion
        } catch (SQLException e) {
            throw new DatosException("No se pudo conectar a " + motor() + ":\n" + e.getMessage()
                    + (ayuda == null ? "" : "\n\n" + ayuda), e);
        }
    }

    @Override
    public List<TipoVehiculo> listarTipos() throws DatosException {
        List<TipoVehiculo> tipos = new ArrayList<>();
        String sql = "SELECT nombre, tarifa_hora FROM tipo_vehiculo WHERE activo = 1 ORDER BY tarifa_hora";
        try (Connection cn = conectar();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                tipos.add(new TipoVehiculo(rs.getString(1), rs.getBigDecimal(2)));
            }
        } catch (SQLException e) {
            throw new DatosException("Error al listar tipos de vehiculo (" + motor() + "): " + e.getMessage(), e);
        }
        if (tipos.isEmpty()) {
            throw new DatosException("La tabla tipo_vehiculo esta vacia. Ejecute el script de la carpeta sql/.");
        }
        return tipos;
    }

    @Override
    public void insertarIngreso(Ingreso i) throws DatosException {
        String sql = "INSERT INTO ingreso (placa, tipo, tarifa_hora, fecha_ingreso, estado) VALUES (?,?,?,?,?)";
        try (Connection cn = conectar();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, i.getPlaca());
            ps.setString(2, i.getTipo());
            ps.setBigDecimal(3, i.getTarifaHora());
            ps.setTimestamp(4, Timestamp.valueOf(i.getFechaIngreso()));
            ps.setString(5, i.getEstado());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    i.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DatosException("Error al registrar el ingreso: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizarIngreso(Ingreso i) throws DatosException {
        String sql = "UPDATE ingreso SET fecha_salida=?, horas=?, total=?, estado=?, nro_boleta=? WHERE id=?";
        try (Connection cn = conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setTimestamp(1, i.getFechaSalida() == null ? null : Timestamp.valueOf(i.getFechaSalida()));
            ps.setInt(2, i.getHoras());
            ps.setBigDecimal(3, i.getTotal());
            ps.setString(4, i.getEstado());
            ps.setString(5, i.getNroBoleta());
            ps.setInt(6, i.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatosException("Error al registrar la salida: " + e.getMessage(), e);
        }
    }

    @Override
    public Ingreso buscarPorId(int id) throws DatosException {
        List<Ingreso> r = consultar("SELECT * FROM ingreso WHERE id = ?", id);
        return r.isEmpty() ? null : r.get(0);
    }

    @Override
    public Ingreso buscarEnPlayaPorPlaca(String placa) throws DatosException {
        List<Ingreso> r = consultar(
                "SELECT * FROM ingreso WHERE placa = ? AND estado = 'EN_PLAYA' ORDER BY id DESC", placa);
        return r.isEmpty() ? null : r.get(0);
    }

    @Override
    public List<Ingreso> listarEnPlaya() throws DatosException {
        return consultar("SELECT * FROM ingreso WHERE estado = 'EN_PLAYA' ORDER BY fecha_ingreso");
    }

    @Override
    public List<Ingreso> listarSalidasDelDia(LocalDate dia) throws DatosException {
        return consultar("SELECT * FROM ingreso WHERE estado = 'RETIRADO' AND fecha_salida >= ? AND fecha_salida < ? "
                + "ORDER BY fecha_salida", inicio(dia), inicio(dia.plusDays(1)));
    }

    @Override
    public List<Ingreso> listarEntre(LocalDate desde, LocalDate hasta) throws DatosException {
        Timestamp a = inicio(desde);
        Timestamp b = inicio(hasta.plusDays(1));
        return consultar("SELECT * FROM ingreso WHERE (fecha_ingreso >= ? AND fecha_ingreso < ?) "
                + "OR (fecha_salida >= ? AND fecha_salida < ?) ORDER BY id", a, b, a, b);
    }

    /** Las boletas tienen formato fijo B001-000123, asi que el MAX de texto es el ultimo numero. */
    @Override
    public int siguienteNumeroBoleta() throws DatosException {
        String sql = "SELECT MAX(nro_boleta) FROM ingreso WHERE nro_boleta IS NOT NULL";
        try (Connection cn = conectar();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            String ultima = rs.next() ? rs.getString(1) : null;
            if (ultima == null || !ultima.contains("-")) {
                return 1;
            }
            return Integer.parseInt(ultima.substring(ultima.indexOf('-') + 1).trim()) + 1;
        } catch (SQLException | NumberFormatException e) {
            throw new DatosException("Error al obtener numero de boleta: " + e.getMessage(), e);
        }
    }

    private static Timestamp inicio(LocalDate dia) {
        return Timestamp.valueOf(dia.atStartOfDay());
    }

    protected List<Ingreso> consultar(String sql, Object... parametros) throws DatosException {
        List<Ingreso> lista = new ArrayList<>();
        try (Connection cn = conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            for (int k = 0; k < parametros.length; k++) {
                ps.setObject(k + 1, parametros[k]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Ingreso i = new Ingreso();
                    i.setId(rs.getInt("id"));
                    i.setPlaca(rs.getString("placa"));
                    i.setTipo(rs.getString("tipo"));
                    i.setTarifaHora(rs.getBigDecimal("tarifa_hora"));
                    i.setFechaIngreso(rs.getTimestamp("fecha_ingreso").toLocalDateTime());
                    Timestamp salida = rs.getTimestamp("fecha_salida");
                    i.setFechaSalida(salida == null ? null : salida.toLocalDateTime());
                    i.setHoras(rs.getInt("horas"));
                    i.setTotal(rs.getBigDecimal("total"));
                    i.setEstado(rs.getString("estado"));
                    i.setNroBoleta(rs.getString("nro_boleta"));
                    lista.add(i);
                }
            }
        } catch (SQLException e) {
            throw new DatosException("Error al consultar " + motor() + ": " + e.getMessage(), e);
        }
        return lista;
    }
}
