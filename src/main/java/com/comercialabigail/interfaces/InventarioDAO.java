package com.comercialabigail.interfaces;

import com.comercialabigail.dto.InventarioDTO;
import java.util.List;

public interface InventarioDAO extends DataAccessObject<InventarioDTO, Integer> {

    InventarioDTO buscarPorCodigoProducto(String codigoProducto);

    List<InventarioDTO> findAll();

    List<InventarioDTO> buscarPorCriterio(String criterio);

    List<InventarioDTO> listarStockBajo();

    void actualizarStockYAuditoria(String codigoProducto, int nuevaCantidad, Integer idUsuario, String motivo);
}
