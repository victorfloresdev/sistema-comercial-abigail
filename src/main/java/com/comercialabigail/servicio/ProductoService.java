package com.comercialabigail.servicio;

import com.comercialabigail.dto.InventarioDTO;
import com.comercialabigail.dto.ProductoDTO;
import com.comercialabigail.interfaces.InventarioDAO;
import com.comercialabigail.interfaces.ProductoDAO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Capa de Lógica de Negocio para catálogo y alta de mercadería (CU03, RF02, RF03).
 */
@Service
public class ProductoService {

    private final ProductoDAO productoDAO;
    private final InventarioDAO inventarioDAO;

    public ProductoService(ProductoDAO productoDAO, InventarioDAO inventarioDAO) {
        this.productoDAO = productoDAO;
        this.inventarioDAO = inventarioDAO;
    }

    @Transactional
    public void registrarMercaderia(ProductoDTO dto, int stockInicial, int stockMinimo,
                                    String ubicacionAlmacen, Integer idUsuarioResponsable) {
        validarProducto(dto);
        if (stockInicial < 0) {
            throw new IllegalArgumentException("El stock inicial no puede ser negativo.");
        }
        if (stockMinimo <= 0) {
            stockMinimo = 30;
        }
        if (productoDAO.read(dto.getCodigoProducto().trim()) != null) {
            throw new IllegalArgumentException("El código de producto ya existe en el catálogo: " + dto.getCodigoProducto());
        }

        dto.setCodigoProducto(dto.getCodigoProducto().trim().toUpperCase());
        if (dto.getImagenUrl() == null || dto.getImagenUrl().isBlank()) {
            dto.setImagenUrl("/img/default-toy.png");
        }
        productoDAO.create(dto);

        InventarioDTO inv = new InventarioDTO();
        inv.setCodigoProducto(dto.getCodigoProducto());
        inv.setIdUsuario(idUsuarioResponsable);
        inv.setCantidadActual(stockInicial);
        inv.setStockMinimo(stockMinimo);
        inv.setUbicacionAlmacen(ubicacionAlmacen == null || ubicacionAlmacen.isBlank() ? "Almacén General" : ubicacionAlmacen.trim());
        inv.setFechaActualizacion(LocalDateTime.now());
        inv.setMotivoUltimoAjuste("Ingreso inicial de mercadería");
        inventarioDAO.create(inv);
    }

    public List<ProductoDTO> listarCatalogo() {
        return productoDAO.findAll();
    }

    public ProductoDTO buscarPorCodigo(String codigo) {
        return productoDAO.read(codigo);
    }

    public void actualizarProducto(ProductoDTO dto) {
        validarProducto(dto);
        productoDAO.update(dto);
    }

    private void validarProducto(ProductoDTO dto) {
        if (dto == null || dto.getCodigoProducto() == null || dto.getCodigoProducto().isBlank()) {
            throw new IllegalArgumentException("El código del producto es obligatorio.");
        }
        if (dto.getRucProveedor() == null || dto.getRucProveedor().isBlank()) {
            throw new IllegalArgumentException("Debe seleccionar un proveedor válido.");
        }
        if (dto.getNombre() == null || dto.getNombre().isBlank() || dto.getCategoria() == null || dto.getCategoria().isBlank()) {
            throw new IllegalArgumentException("El nombre y la categoría del producto son obligatorios.");
        }
        if (dto.getCostoBase() <= 0 || dto.getPrecioMayor() <= 0 || dto.getPrecioMenor() <= 0) {
            throw new IllegalArgumentException("Los costos y precios deben ser mayores a cero.");
        }
        if (dto.getPrecioMayor() <= dto.getCostoBase()) {
            throw new IllegalArgumentException("El precio mayorista debe ser superior al costo base.");
        }
        if (dto.getPrecioMenor() < dto.getPrecioMayor()) {
            throw new IllegalArgumentException("El precio minorista debe ser mayor o igual al precio mayorista.");
        }
    }
}
