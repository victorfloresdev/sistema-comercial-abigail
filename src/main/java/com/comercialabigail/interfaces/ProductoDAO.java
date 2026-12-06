package com.comercialabigail.interfaces;

import com.comercialabigail.dto.ProductoDTO;
import java.sql.SQLException;
import java.util.List;

/**
 * Interfaz específica DAO para la entidad Producto.
 * Extiende DataAccessObject e incorpora métodos de consulta requeridos por el negocio.
 */
public interface ProductoDAO extends DataAccessObject<ProductoDTO, String> {

    /**
     * Recupera todos los productos registrados en el catálogo.
     * @return Lista de ProductoDTO.
     * @throws SQLException si ocurre un error en la base de datos.
     */
    List<ProductoDTO> findAll() throws SQLException;

    /**
     * Filtra productos pertenecientes a una categoría específica.
     * @param categoria Nombre de la categoría.
     * @return Lista de productos filtrados.
     * @throws SQLException si ocurre un error en la base de datos.
     */
    List<ProductoDTO> buscarPorCategoria(String categoria) throws SQLException;
}
