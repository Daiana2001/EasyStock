package easystock.dao.impl;

import easystock.dao.IRepositorio;
import easystock.exception.EasyStockException;
import easystock.model.Producto;
import easystock.pattern.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedList;

/**
 * ProductoDAO — Patrón DAO + Singleton (ConexionDB)
 *
 * Implementa IRepositorio<Producto> con persistencia en MySQL.
 * Si la BD no está disponible, opera con datos en memoria (LinkedList).
 *
 * ESTRUCTURAS DE DATOS:
 *   - ArrayList<Producto>  : retorno de consultas (interfaz pública)
 *   - String[]             : arreglo de categorías predefinidas
 *   - LinkedList<Producto> : caché interna en modo memoria
 */
public class ProductoDAO implements IRepositorio<Producto> {

    // Arreglo de categorías predefinidas — uso de array[]
    public static final String[] CATEGORIAS = {
        "Almacen", "Limpieza", "Bebidas", "Lacteos",
        "Panaderia", "Carniceria", "Verduleria", "Otros"
    };

    // Caché en memoria (modo sin BD)
    private final LinkedList<Producto> cache = new LinkedList<>();
    private int contadorId = 1;

    public ProductoDAO() {
        if (!ConexionDB.getInstance().isDisponible()) {
            cargarCacheInicial();
        }
    }

    private void cargarCacheInicial() {
        cache.add(new Producto(contadorId++, "Yerba Mate 1kg",      "Paquete yerba",  "Almacen",  2500.00, 5, 20));
        cache.add(new Producto(contadorId++, "Aceite Girasol 900ml","Aceite girasol", "Almacen",  1800.00, 3,  2));
        cache.add(new Producto(contadorId++, "Arroz Largo 1kg",     "Arroz blanco",   "Almacen",  1200.00,10, 35));
        cache.add(new Producto(contadorId++, "Detergente 500ml",    "Lavavajillas",   "Limpieza",  950.00, 5,  4));
        cache.add(new Producto(contadorId++, "Azucar 1kg",          "Azucar blanca",  "Almacen",   800.00, 8,  8));
    }

    // ── GUARDAR ─────────────────────────────────────────────────────────────
    @Override
    public Producto guardar(Producto p) throws EasyStockException {
        if (!ConexionDB.getInstance().isDisponible()) {
            return guardarEnMemoria(p);
        }
        String sql = "INSERT INTO producto (nombre, descripcion, categoria, precio, stock_minimo, estado) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = ConexionDB.getInstance().getConexion().prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDescripcion());
            ps.setString(3, p.getCategoria());
            ps.setDouble(4, p.getPrecio());
            ps.setInt   (5, p.getStockMinimo());
            ps.setBoolean(6, true);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) p.setId(rs.getInt(1));
            }
            // Insertar en inventario
            String sqlInv = "INSERT INTO inventario (stock_actual, stock_minimo, fecha_actualizacion, id_producto) "
                          + "VALUES (?, ?, NOW(), ?)";
            try (PreparedStatement psInv = ConexionDB.getInstance().getConexion()
                    .prepareStatement(sqlInv)) {
                psInv.setInt(1, p.getStockActual());
                psInv.setInt(2, p.getStockMinimo());
                psInv.setInt(3, p.getId());
                psInv.executeUpdate();
            }
            return p;
        } catch (SQLException e) {
            throw new EasyStockException("Error al guardar producto: " + e.getMessage(), "DB_ERROR");
        }
    }

    private Producto guardarEnMemoria(Producto p) {
        p.setId(contadorId++);
        cache.add(p);
        return p;
    }

    // ── BUSCAR POR ID ────────────────────────────────────────────────────────
    @Override
    public Producto buscarPorId(int id) throws EasyStockException {
        if (!ConexionDB.getInstance().isDisponible()) {
            return buscarEnMemoria(id);
        }
        String sql = "SELECT p.id_producto, p.nombre, p.descripcion, p.categoria, "
                   + "p.precio, p.stock_minimo, COALESCE(i.stock_actual,0) AS stock_actual "
                   + "FROM producto p LEFT JOIN inventario i ON p.id_producto = i.id_producto "
                   + "WHERE p.id_producto = ? AND p.estado = 1";
        try (PreparedStatement ps = ConexionDB.getInstance().getConexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapearProducto(rs);
            }
        } catch (SQLException e) {
            throw new EasyStockException("Error al buscar producto: " + e.getMessage(), "DB_ERROR");
        }
        throw new EasyStockException("Producto ID " + id + " no encontrado.", "NO_ENCONTRADO");
    }

    private Producto buscarEnMemoria(int id) throws EasyStockException {
        for (Producto p : cache) {
            if (p.getId() == id) return p;
        }
        throw new EasyStockException("Producto ID " + id + " no encontrado.", "NO_ENCONTRADO");
    }

    // ── ACTUALIZAR ───────────────────────────────────────────────────────────
    @Override
    public boolean actualizar(Producto p) throws EasyStockException {
        if (!ConexionDB.getInstance().isDisponible()) {
            return actualizarEnMemoria(p);
        }
        String sql = "UPDATE producto SET nombre=?, descripcion=?, categoria=?, "
                   + "precio=?, stock_minimo=? WHERE id_producto=?";
        try (PreparedStatement ps = ConexionDB.getInstance().getConexion().prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDescripcion());
            ps.setString(3, p.getCategoria());
            ps.setDouble(4, p.getPrecio());
            ps.setInt   (5, p.getStockMinimo());
            ps.setInt   (6, p.getId());
            int rows = ps.executeUpdate();
            // Actualizar inventario
            String sqlInv = "UPDATE inventario SET stock_actual=?, fecha_actualizacion=NOW() "
                          + "WHERE id_producto=?";
            try (PreparedStatement psInv = ConexionDB.getInstance().getConexion()
                    .prepareStatement(sqlInv)) {
                psInv.setInt(1, p.getStockActual());
                psInv.setInt(2, p.getId());
                psInv.executeUpdate();
            }
            return rows > 0;
        } catch (SQLException e) {
            throw new EasyStockException("Error al actualizar producto: " + e.getMessage(), "DB_ERROR");
        }
    }

    private boolean actualizarEnMemoria(Producto actualizado) throws EasyStockException {
        for (int i = 0; i < cache.size(); i++) {
            if (cache.get(i).getId() == actualizado.getId()) {
                cache.set(i, actualizado);
                return true;
            }
        }
        throw new EasyStockException("Producto ID " + actualizado.getId() + " no encontrado.", "NO_ENCONTRADO");
    }

    // ── ELIMINAR ─────────────────────────────────────────────────────────────
    @Override
    public boolean eliminar(int id) throws EasyStockException {
        if (!ConexionDB.getInstance().isDisponible()) {
            return eliminarDeMemoria(id);
        }
        // Soft delete — marca estado = 0
        String sql = "UPDATE producto SET estado = 0 WHERE id_producto = ?";
        try (PreparedStatement ps = ConexionDB.getInstance().getConexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new EasyStockException("Error al eliminar producto: " + e.getMessage(), "DB_ERROR");
        }
    }

    private boolean eliminarDeMemoria(int id) throws EasyStockException {
        for (Producto p : cache) {
            if (p.getId() == id) { cache.remove(p); return true; }
        }
        throw new EasyStockException("Producto ID " + id + " no encontrado.", "NO_ENCONTRADO");
    }

    // ── LISTAR TODOS ─────────────────────────────────────────────────────────
    @Override
    public ArrayList<Producto> listarTodos() throws EasyStockException {
        if (!ConexionDB.getInstance().isDisponible()) {
            return new ArrayList<>(cache);
        }
        ArrayList<Producto> lista = new ArrayList<>();
        String sql = "SELECT p.id_producto, p.nombre, p.descripcion, p.categoria, "
                   + "p.precio, p.stock_minimo, COALESCE(i.stock_actual,0) AS stock_actual "
                   + "FROM producto p LEFT JOIN inventario i ON p.id_producto = i.id_producto "
                   + "WHERE p.estado = 1 ORDER BY p.nombre";
        try (PreparedStatement ps = ConexionDB.getInstance().getConexion().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapearProducto(rs));
        } catch (SQLException e) {
            throw new EasyStockException("Error al listar productos: " + e.getMessage(), "DB_ERROR");
        }
        return lista;
    }

    // ── CONSULTAS ADICIONALES ────────────────────────────────────────────────

    /** Busca productos por nombre parcial — retorna ArrayList */
    public ArrayList<Producto> buscarPorNombre(String texto) throws EasyStockException {
        ArrayList<Producto> resultado = new ArrayList<>();
        if (!ConexionDB.getInstance().isDisponible()) {
            for (Producto p : cache)
                if (p.getNombre().toLowerCase().contains(texto.toLowerCase()))
                    resultado.add(p);
            return resultado;
        }
        String sql = "SELECT p.id_producto, p.nombre, p.descripcion, p.categoria, "
                   + "p.precio, p.stock_minimo, COALESCE(i.stock_actual,0) AS stock_actual "
                   + "FROM producto p LEFT JOIN inventario i ON p.id_producto = i.id_producto "
                   + "WHERE p.estado = 1 AND p.nombre LIKE ?";
        try (PreparedStatement ps = ConexionDB.getInstance().getConexion().prepareStatement(sql)) {
            ps.setString(1, "%" + texto + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) resultado.add(mapearProducto(rs));
            }
        } catch (SQLException e) {
            throw new EasyStockException("Error en búsqueda: " + e.getMessage(), "DB_ERROR");
        }
        return resultado;
    }

    /** Productos con stock crítico */
    public ArrayList<Producto> listarStockCritico() throws EasyStockException {
        ArrayList<Producto> todos = listarTodos();
        ArrayList<Producto> criticos = new ArrayList<>();
        for (Producto p : todos)
            if (p.tieneStockCritico()) criticos.add(p);
        return criticos;
    }

    /** Ordenamiento Bubble Sort por nombre — usa array[] internamente */
    public ArrayList<Producto> listarOrdenadosPorNombre() throws EasyStockException {
        ArrayList<Producto> lista = listarTodos();
        // Convertir a array[] para el algoritmo de ordenamiento
        Producto[] arr = lista.toArray(new Producto[0]);
        // Bubble Sort
        for (int i = 0; i < arr.length - 1; i++) {
            for (int j = 0; j < arr.length - i - 1; j++) {
                if (arr[j].getNombre().compareToIgnoreCase(arr[j+1].getNombre()) > 0) {
                    Producto tmp = arr[j];
                    arr[j]   = arr[j+1];
                    arr[j+1] = tmp;
                }
            }
        }
        // Volver a ArrayList
        ArrayList<Producto> ordenada = new ArrayList<>();
        for (Producto p : arr) ordenada.add(p);
        return ordenada;
    }

    /** Ordenamiento por stock ascendente — usa array[] internamente */
    public ArrayList<Producto> listarOrdenadosPorStock() throws EasyStockException {
        ArrayList<Producto> lista = listarTodos();
        Producto[] arr = lista.toArray(new Producto[0]);
        for (int i = 0; i < arr.length - 1; i++) {
            for (int j = 0; j < arr.length - i - 1; j++) {
                if (arr[j].getStockActual() > arr[j+1].getStockActual()) {
                    Producto tmp = arr[j];
                    arr[j]   = arr[j+1];
                    arr[j+1] = tmp;
                }
            }
        }
        ArrayList<Producto> ordenada = new ArrayList<>();
        for (Producto p : arr) ordenada.add(p);
        return ordenada;
    }

    // ── Mapeo ResultSet → Producto ───────────────────────────────────────────
    private Producto mapearProducto(ResultSet rs) throws SQLException {
        return new Producto(
            rs.getInt   ("id_producto"),
            rs.getString("nombre"),
            rs.getString("descripcion"),
            rs.getString("categoria"),
            rs.getDouble("precio"),
            rs.getInt   ("stock_minimo"),
            rs.getInt   ("stock_actual")
        );
    }
}
