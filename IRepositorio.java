package easystock.dao;

import easystock.exception.EasyStockException;
import java.util.ArrayList;

/**
 * INTERFAZ IRepositorio — Patrón DAO
 *
 * Define el contrato genérico de operaciones CRUD que todo repositorio
 * del sistema debe implementar. Permite desacoplar la lógica de negocio
 * del mecanismo de persistencia concreto (memoria o MySQL).
 *
 * @param <T> Tipo de entidad gestionada
 */
public interface IRepositorio<T> {

    T       guardar(T entidad)           throws EasyStockException;
    T       buscarPorId(int id)          throws EasyStockException;
    boolean actualizar(T entidad)        throws EasyStockException;
    boolean eliminar(int id)             throws EasyStockException;
    ArrayList<T> listarTodos()           throws EasyStockException;
}
