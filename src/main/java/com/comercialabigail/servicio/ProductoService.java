package com.comercialabigail.servicio;

import com.comercialabigail.dao.ProductoDAOImpl;
import com.comercialabigail.dto.ProductoDTO;
import com.comercialabigail.interfaces.ProductoDAO;
import com.comercialabigail.modelo.Producto;

import java.sql.SQLException;
import java.util.List;

/**
 * Capa de Lógica de Negocio (Servicio).
 * Aplica reglas de validación de catálogo, margen comercial del 25% y
 * coordina la persistencia a través de la interfaz ProductoDAO.
 */
public class ProductoService {

    private final ProductoDAO productoDAO;

    public ProductoService() {
        this.productoDAO = new ProductoDAOImpl();
    }

    public ProductoService(ProductoDAO productoDAO) {
        this.productoDAO = productoDAO;
    }

    /**
     * Registra un nuevo producto validando reglas de consistencia de negocio.
     * @param dto Datos del producto.
     * @throws SQLException si falla la base de datos.
     * @throws IllegalArgumentException si los datos incumplen reglas de negocio.
     */
    public void registrarProducto(ProductoDTO dto) throws SQLException, IllegalArgumentException {
        if (dto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo.");
        }
        if (dto.getCodigoProducto() == null || dto.getCodigoProducto().trim().isEmpty()) {
            throw new IllegalArgumentException("El código del producto es obligatorio.");
        }
        if (dto.getNombre() == null || dto.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }
        if (dto.getCostoBase() <= 0) {
            throw new IllegalArgumentException("El costo base debe ser mayor a cero.");
        }
        if (dto.getPrecioMayor() <= dto.getCostoBase()) {
            throw new IllegalArgumentException("El precio mayorista debe ser superior al costo base.");
        }
        if (dto.getPrecioMenor() < dto.getPrecioMayor()) {
            throw new IllegalArgumentException("El precio minorista debe ser mayor o igual al precio mayorista.");
        }

        productoDAO.create(dto);
    }

    /**
     * Consulta un producto y lo retorna como modelo de dominio.
     * @param codigo Código del producto.
     * @return Instancia de Producto del modelo de dominio.
     * @throws SQLException si falla la consulta.
     */
    public Producto consultarProducto(String codigo) throws SQLException {
        ProductoDTO dto = productoDAO.read(codigo);
        if (dto == null) {
            return null;
        }
        return new Producto(dto);
    }

    /**
     * Evalúa y calcula la cotización aplicando regla de volumen de Comercial Abigail.
     *
     * @param codigo Código del producto a cotizar.
     * @param cantidad Unidades solicitadas.
     * @return Subtotal calculado.
     * @throws SQLException si ocurre un error de datos.
     */
    public double cotizarSubtotal(String codigo, int cantidad) throws SQLException {
        Producto producto = consultarProducto(codigo);
        if (producto == null) {
            throw new IllegalArgumentException("Producto no encontrado con código: " + codigo);
        }
        return producto.calcularSubtotal(cantidad);
    }

    /**
     * Lista todos los productos disponibles en catálogo.
     * @return Lista de ProductoDTO.
     * @throws SQLException si falla la consulta.
     */
    public List<ProductoDTO> listarCatalogo() throws SQLException {
        return productoDAO.findAll();
    }

    /**
     * Actualiza tarifas de un producto existente.
     * @param dto Datos actualizados.
     * @throws SQLException si falla la actualización.
     */
    public void actualizarProducto(ProductoDTO dto) throws SQLException {
        productoDAO.update(dto);
    }

    /**
     * Elimina un producto por su código.
     * @param codigo Código del producto.
     * @throws SQLException si falla la eliminación.
     */
    public void eliminarProducto(String codigo) throws SQLException {
        productoDAO.delete(codigo);
    }
}
