package com.comercialabigail.servicio;

import com.comercialabigail.dto.InventarioDTO;
import com.comercialabigail.interfaces.InventarioDAO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio de control de stock en tiempo real, ajustes auditados y alertas (CU04, RF08, RF14, RF16).
 */
@Service
public class StockService {

    private final InventarioDAO inventarioDAO;

    public StockService(InventarioDAO inventarioDAO) {
        this.inventarioDAO = inventarioDAO;
    }

    public List<InventarioDTO> consultarInventario(String criterio) {
        if (criterio == null || criterio.isBlank()) {
            return inventarioDAO.findAll();
        }
        return inventarioDAO.buscarPorCriterio(criterio);
    }

    public InventarioDTO obtenerPorCodigoProducto(String codigoProducto) {
        return inventarioDAO.buscarPorCodigoProducto(codigoProducto);
    }

    public List<InventarioDTO> obtenerAlertasStockBajo() {
        return inventarioDAO.listarStockBajo();
    }

    @Transactional
    public void ajustarStockAuditado(String codigoProducto, int nuevaCantidad, Integer idUsuarioResponsable, String motivo) {
        if (nuevaCantidad < 0) {
            throw new IllegalArgumentException("La cantidad de stock no puede ser negativa.");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar el motivo del ajuste manual de inventario.");
        }
        inventarioDAO.actualizarStockYAuditoria(codigoProducto, nuevaCantidad, idUsuarioResponsable, motivo.trim());
    }

    @Transactional
    public void descontarPorVenta(String codigoProducto, int cantidadVendida, Integer idUsuarioCajero) {
        InventarioDTO inv = inventarioDAO.buscarPorCodigoProducto(codigoProducto);
        if (inv == null) {
            throw new IllegalArgumentException("Producto sin registro de inventario: " + codigoProducto);
        }
        if (inv.getCantidadActual() < cantidadVendida) {
            throw new IllegalArgumentException("Stock insuficiente para realizar la venta de "
                    + inv.getNombreProducto() + " (disponible: " + inv.getCantidadActual() + ").");
        }
        int nuevoSaldo = inv.getCantidadActual() - cantidadVendida;
        inventarioDAO.actualizarStockYAuditoria(codigoProducto, nuevoSaldo, idUsuarioCajero, "Descuento automático por venta");
    }
}
