package com.comercialabigail.interfaces;

import com.comercialabigail.dto.ProductoDTO;
import java.util.List;

/**
 * Interfaz específica DAO para la entidad Producto (migrada a Spring Boot + Hibernate).
 */
public interface ProductoDAO extends DataAccessObject<ProductoDTO, String> {

    List<ProductoDTO> findAll();

    List<ProductoDTO> buscarPorCategoria(String categoria);

    List<ProductoDTO> buscarPorNombreOCodigo(String criterio);
}
