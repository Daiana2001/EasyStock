package easystock.dao.impl;

import easystock.dao.IRepositorio;
import easystock.exception.EasyStockException;
import easystock.model.MovimientoStock;
import easystock.model.MovimientoStock.TipoMovimiento;
import easystock.pattern.ConexionDB;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Stack;

/**
 * MovimientoDAO — Patrón DAO con persistencia MySQL / fallback en memoria.
 *
 * ESTRUCTURAS DE DATOS:
 *   - ArrayList<MovimientoStock> : retorno de consultas
 *   - Stack<MovimientoStock>     : pila para historial reciente (LIFO)
 */
public class MovimientoDAO implements IRepositorio<MovimientoStock> {

    private final ArrayList<MovimientoStock> cacheMemoria = new ArrayList<>();
    private final Stack<MovimientoStock>     pila         = new Stack<>();
    private int contadorId = 1;

    // ── GUARDAR ─────────────────────────────────────────────────────────────
    @Override
    public MovimientoStock guardar(MovimientoStock m) throws EasyStockException {
        if (!ConexionDB.getInstance().isDisponible()) {
            m.setId(contadorId++);
            cacheMemoria.add(m);
            pila.push(m);
            return m;
        }
        String sql = "INSERT INTO movimiento_stock "
                   + "(fecha, tipo, cantidad, observacion, id_usuario, id_producto) "
                   + "VALUES (NOW(), ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = ConexionDB.getInstance().getConexion()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getTipo().name());
            ps.setInt   (2, m.getCantidad());
            ps.setString(3, m.getObservacion());
            ps.setInt   (4, m.getIdUsuario());
            ps.setInt   (5, m.getIdProducto());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) m.setId(rs.getInt(1));
            }
            pila.push(m);
            return m;
        } catch (SQLException e) {
            throw new EasyStockException("Error al guardar movimiento: " + e.getMessage(), "DB_ERROR");
        }
    }

    // ── BUSCAR POR ID ────────────────────────────────────────────────────────
    @Override
    public MovimientoStock buscarPorId(int id) throws EasyStockException {
        if (!ConexionDB.getInstance().isDisponible()) {
            for (MovimientoStock m : cacheMemoria)
                if (m.getId() == id) return m;
            throw new EasyStockException("Movimiento ID " + id + " no encontrado.", "NO_ENCONTRADO");
        }
        String sql = "SELECT ms.*, p.nombre AS nombre_producto "
                   + "FROM movimiento_stock ms "
                   + "JOIN producto p ON ms.id_producto = p.id_producto "
                   + "WHERE ms.id_movimiento = ?";
        try (PreparedStatement ps = ConexionDB.getInstance().getConexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            throw new EasyStockException("Error al buscar movimiento: " + e.getMessage(), "DB_ERROR");
        }
        throw new EasyStockException("Movimiento ID " + id + " no encontrado.", "NO_ENCONTRADO");
    }

    @Override
    public boolean actualizar(MovimientoStock m) throws EasyStockException {
        throw new EasyStockException("Los movimientos no se pueden modificar.", "OPERACION_NO_PERMITIDA");
    }

    @Override
    public boolean eliminar(int id) throws EasyStockException {
        throw new EasyStockException("Los movimientos no se pueden eliminar.", "OPERACION_NO_PERMITIDA");
    }

    // ── LISTAR TODOS ─────────────────────────────────────────────────────────
    @Override
    public ArrayList<MovimientoStock> listarTodos() throws EasyStockException {
        if (!ConexionDB.getInstance().isDisponible()) return new ArrayList<>(cacheMemoria);
        ArrayList<MovimientoStock> lista = new ArrayList<>();
        String sql = "SELECT ms.*, p.nombre AS nombre_producto "
                   + "FROM movimiento_stock ms "
                   + "JOIN producto p ON ms.id_producto = p.id_producto "
                   + "ORDER BY ms.fecha DESC";
        try (PreparedStatement ps = ConexionDB.getInstance().getConexion().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new EasyStockException("Error al listar movimientos: " + e.getMessage(), "DB_ERROR");
        }
        return lista;
    }

    public ArrayList<MovimientoStock> listarPorProducto(int idProducto) throws EasyStockException {
        ArrayList<MovimientoStock> resultado = new ArrayList<>();
        if (!ConexionDB.getInstance().isDisponible()) {
            for (MovimientoStock m : cacheMemoria)
                if (m.getIdProducto() == idProducto) resultado.add(m);
            return resultado;
        }
        String sql = "SELECT ms.*, p.nombre AS nombre_producto "
                   + "FROM movimiento_stock ms "
                   + "JOIN producto p ON ms.id_producto = p.id_producto "
                   + "WHERE ms.id_producto = ? ORDER BY ms.fecha DESC";
        try (PreparedStatement ps = ConexionDB.getInstance().getConexion().prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) resultado.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new EasyStockException("Error al listar movimientos: " + e.getMessage(), "DB_ERROR");
        }
        return resultado;
    }

    /** Últimos N movimientos usando la pila (LIFO) */
    public ArrayList<MovimientoStock> obtenerRecientes(int n) {
        ArrayList<MovimientoStock> recientes = new ArrayList<>();
        Stack<MovimientoStock> copia = new Stack<>();
        copia.addAll(pila);
        int count = 0;
        while (!copia.isEmpty() && count < n) {
            recientes.add(copia.pop());
            count++;
        }
        return recientes;
    }

    public boolean tieneMovimientos(int idProducto) throws EasyStockException {
        if (!ConexionDB.getInstance().isDisponible()) {
            for (MovimientoStock m : cacheMemoria)
                if (m.getIdProducto() == idProducto) return true;
            return false;
        }
        String sql = "SELECT COUNT(*) FROM movimiento_stock WHERE id_producto = ?";
        try (PreparedStatement ps = ConexionDB.getInstance().getConexion().prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new EasyStockException("Error al verificar movimientos: " + e.getMessage(), "DB_ERROR");
        }
        return false;
    }

    private MovimientoStock mapear(ResultSet rs) throws SQLException {
        return new MovimientoStock(
            rs.getInt("id_movimiento"),
            rs.getTimestamp("fecha").toLocalDateTime(),
            TipoMovimiento.valueOf(rs.getString("tipo")),
            rs.getInt("cantidad"),
            rs.getString("observacion"),
            rs.getInt("id_usuario"),
            rs.getInt("id_producto"),
            rs.getString("nombre_producto")
        );
    }
}
