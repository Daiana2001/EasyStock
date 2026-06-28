package easystock.service;

import easystock.archivo.GestorArchivos;
import easystock.dao.impl.MovimientoDAO;
import easystock.dao.impl.ProductoDAO;
import easystock.exception.EasyStockException;
import easystock.exception.StockInsuficienteException;
import easystock.model.MovimientoStock;
import easystock.model.MovimientoStock.TipoMovimiento;
import easystock.model.Producto;

import java.util.ArrayList;

/**
 * InventarioServicio — Capa de lógica de negocio.
 * Coordina ProductoDAO y MovimientoDAO. Valida datos antes de persistir.
 */
public class InventarioServicio {

    private final ProductoDAO   productoDAO   = new ProductoDAO();
    private final MovimientoDAO movimientoDAO = new MovimientoDAO();
    private static final int ID_USUARIO_SESION = 1;

    // ── Productos ────────────────────────────────────────────────────────────

    public Producto registrarProducto(String nombre, String desc, String cat,
                                       double precio, int min, int actual)
            throws EasyStockException {
        validarCampoTexto(nombre, "nombre");
        validarPositivo(precio,  "precio");
        validarNoNegativo(min,    "stock minimo");
        validarNoNegativo(actual, "stock actual");

        Producto p = new Producto(nombre.trim(), desc, cat, precio, min, actual);
        productoDAO.guardar(p);

        if (actual > 0) {
            movimientoDAO.guardar(new MovimientoStock(
                    TipoMovimiento.ENTRADA, actual,
                    "Stock inicial", ID_USUARIO_SESION, p.getId(), p.getNombre()));
        }
        GestorArchivos.registrarLog("ALTA_PRODUCTO",
                "ID:" + p.getId() + " - " + p.getNombre());
        return p;
    }

    public void actualizarProducto(int id, String nombre, String cat,
                                    double precio, int min) throws EasyStockException {
        Producto p = productoDAO.buscarPorId(id);
        if (nombre != null && !nombre.isBlank()) p.setNombre(nombre.trim());
        if (cat    != null && !cat.isBlank())    p.setCategoria(cat.trim());
        if (precio >= 0)  p.setPrecio(precio);
        if (min    >= 0)  p.setStockMinimo(min);
        productoDAO.actualizar(p);
        GestorArchivos.registrarLog("MODIF_PRODUCTO", "ID:" + id);
    }

    public void eliminarProducto(int id) throws EasyStockException {
        if (movimientoDAO.tieneMovimientos(id))
            throw new EasyStockException(
                "No se puede eliminar: el producto tiene movimientos registrados.",
                "TIENE_MOVIMIENTOS");
        productoDAO.eliminar(id);
        GestorArchivos.registrarLog("BAJA_PRODUCTO", "ID:" + id);
    }

    public Producto buscarPorId(int id) throws EasyStockException {
        return productoDAO.buscarPorId(id);
    }

    // ── Movimientos ──────────────────────────────────────────────────────────

    public void registrarEntrada(int idProducto, int cantidad, String obs)
            throws EasyStockException {
        validarPositivo(cantidad, "cantidad");
        Producto p = productoDAO.buscarPorId(idProducto);
        p.setStockActual(p.getStockActual() + cantidad);
        productoDAO.actualizar(p);
        movimientoDAO.guardar(new MovimientoStock(
                TipoMovimiento.ENTRADA, cantidad, obs,
                ID_USUARIO_SESION, idProducto, p.getNombre()));
        GestorArchivos.registrarLog("ENTRADA",
                "ID:" + idProducto + " cant:" + cantidad);
    }

    public void registrarSalida(int idProducto, int cantidad, String obs)
            throws EasyStockException, StockInsuficienteException {
        validarPositivo(cantidad, "cantidad");
        Producto p = productoDAO.buscarPorId(idProducto);
        if (p.getStockActual() < cantidad)
            throw new StockInsuficienteException(p.getStockActual(), cantidad);
        p.setStockActual(p.getStockActual() - cantidad);
        productoDAO.actualizar(p);
        movimientoDAO.guardar(new MovimientoStock(
                TipoMovimiento.SALIDA, cantidad, obs,
                ID_USUARIO_SESION, idProducto, p.getNombre()));
        GestorArchivos.registrarLog("SALIDA",
                "ID:" + idProducto + " cant:" + cantidad);
    }

    // ── Consultas ────────────────────────────────────────────────────────────

    public ArrayList<Producto> listarTodos()             throws EasyStockException { return productoDAO.listarTodos(); }
    public ArrayList<Producto> listarPorNombre()         throws EasyStockException { return productoDAO.listarOrdenadosPorNombre(); }
    public ArrayList<Producto> listarPorStock()          throws EasyStockException { return productoDAO.listarOrdenadosPorStock(); }
    public ArrayList<Producto> listarCriticos()          throws EasyStockException { return productoDAO.listarStockCritico(); }
    public ArrayList<Producto> buscarPorNombre(String t) throws EasyStockException { return productoDAO.buscarPorNombre(t); }

    public ArrayList<MovimientoStock> listarMovimientos()              throws EasyStockException { return movimientoDAO.listarTodos(); }
    public ArrayList<MovimientoStock> listarMovPorProducto(int id)     throws EasyStockException { return movimientoDAO.listarPorProducto(id); }
    public ArrayList<MovimientoStock> listarRecientes(int n)                                     { return movimientoDAO.obtenerRecientes(n); }

    public String exportarInventario() throws EasyStockException {
        return GestorArchivos.exportarInventario(listarTodos());
    }

    public ArrayList<String> leerLog() {
        return GestorArchivos.leerLog(20);
    }

    public String[] getCategorias() { return ProductoDAO.CATEGORIAS; }

    // ── Validaciones ─────────────────────────────────────────────────────────
    private void validarCampoTexto(String v, String campo) throws EasyStockException {
        if (v == null || v.isBlank())
            throw new EasyStockException("El campo '" + campo + "' no puede estar vacío.", "CAMPO_VACIO");
    }
    private void validarPositivo(double v, String campo) throws EasyStockException {
        if (v <= 0)
            throw new EasyStockException("El campo '" + campo + "' debe ser mayor a cero.", "VALOR_INVALIDO");
    }
    private void validarNoNegativo(int v, String campo) throws EasyStockException {
        if (v < 0)
            throw new EasyStockException("El campo '" + campo + "' no puede ser negativo.", "VALOR_INVALIDO");
    }
}
