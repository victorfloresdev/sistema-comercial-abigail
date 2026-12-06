package com.comercialabigail.interfaces;

import com.comercialabigail.dto.ProductoRotacionDTO;
import com.comercialabigail.modelo.Venta;
import java.time.LocalDateTime;
import java.util.List;

public interface VentaDAO extends DataAccessObject<Venta, Integer> {

    List<Venta> findAll();

    List<Venta> listarPendientesCobro();

    List<Venta> listarPorCliente(String documentoIdentidad);

    List<Venta> listarPagadasPorRango(LocalDateTime inicio, LocalDateTime fin);

    List<ProductoRotacionDTO> obtenerRankingRotacion(LocalDateTime inicio, LocalDateTime fin);
}
