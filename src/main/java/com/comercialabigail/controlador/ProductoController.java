package com.comercialabigail.controlador;

import com.comercialabigail.dao.ProductoDAOImpl;
import com.comercialabigail.dto.ProductoDTO;
import com.comercialabigail.interfaces.ProductoDAO;
import com.comercialabigail.modelo.Producto;
import com.comercialabigail.servicio.ProductoService;
import com.comercialabigail.vista.ProductoView;

import java.sql.SQLException;
import java.util.List;

/**
 * Controlador de la arquitectura MVC y Clase Cliente del Patrón DAO.
 * Recibe eventos y solicitudes del usuario, interactúa con la capa de
 * servicio/DAO sin exponer sentencias SQL, y prepara los datos para la Vista.
 */
public class ProductoController {

    // Dependencia hacia la interfaz DAO (Clase Cliente del patrón DAO)
    private final ProductoDAO productoDAO;

    // Dependencia hacia la capa de Servicio
    private final ProductoService productoService;

    // Dependencia hacia la Vista (Patrón MVC)
    private final ProductoView vista;

    public ProductoController() {
        this.productoDAO = new ProductoDAOImpl();
        this.productoService = new ProductoService(this.productoDAO);
        this.vista = new ProductoView();
    }

    public ProductoController(ProductoDAO productoDAO, ProductoService productoService, ProductoView vista) {
        this.productoDAO = productoDAO;
        this.productoService = productoService;
        this.vista = vista;
    }

    /**
     * Registra un nuevo producto en el catálogo persistido en PostgreSQL.
     * Demuestra el uso del DAO (método create).
     */
    public void registrarProducto(ProductoDTO dto) {
        try {
            productoService.registrarProducto(dto);
            vista.mostrarMensajeExito("Producto registrado correctamente en PostgreSQL: "
                    + dto.getCodigoProducto() + " - " + dto.getNombre());
        } catch (IllegalArgumentException e) {
            vista.mostrarMensajeError("Validación de negocio fallida: " + e.getMessage());
        } catch (SQLException e) {
            vista.mostrarMensajeError("Error de acceso a datos (DAO create): " + e.getMessage());
        }
    }

    /**
     * Consulta un producto y cotiza el subtotal aplicando la regla de volumen
     * de Comercial Abigail (tarifa minorista < 12 unidades; mayorista >= 12 unidades).
     */
    public void consultarYCotizar(String codigo, int cantidad) {
        try {
            // El cliente DAO consulta el objeto DTO mediante la interfaz
            ProductoDTO dto = productoDAO.read(codigo);
            if (dto == null) {
                vista.mostrarMensajeError("No se encontró el producto con código: " + codigo);
                return;
            }

            // Construcción del Modelo para aplicar lógica de dominio (MVC)
            Producto modelo = new Producto(dto);
            double precioAplicado = modelo.obtenerPrecioPorVolumen(cantidad);
            double subtotal = modelo.calcularSubtotal(cantidad);

            // Envío a la Vista para renderizado
            vista.mostrarFichaProducto(dto, cantidad, precioAplicado, subtotal);

        } catch (SQLException e) {
            vista.mostrarMensajeError("Error al consultar producto en DAO (read): " + e.getMessage());
        }
    }

    /**
     * Lista todos los productos disponibles en almacén.
     */
    public void listarCatalogo() {
        try {
            List<ProductoDTO> productos = productoDAO.findAll();
            vista.mostrarCatalogo(productos);
        } catch (SQLException e) {
            vista.mostrarMensajeError("Error al recuperar catálogo (DAO findAll): " + e.getMessage());
        }
    }

    /**
     * Actualiza los precios minorista y mayorista de un producto existente.
     */
    public void actualizarPrecios(String codigo, double nuevoMenor, double nuevoMayor) {
        try {
            ProductoDTO existente = productoDAO.read(codigo);
            if (existente == null) {
                vista.mostrarMensajeError("No existe el producto para actualizar: " + codigo);
                return;
            }

            existente.setPrecioMenor(nuevoMenor);
            existente.setPrecioMayor(nuevoMayor);
            productoDAO.update(existente);

            vista.mostrarMensajeExito("Precios actualizados en PostgreSQL para " + codigo);
        } catch (SQLException e) {
            vista.mostrarMensajeError("Error al actualizar producto en DAO (update): " + e.getMessage());
        }
    }

    /**
     * Elimina un producto por código.
     */
    public void eliminarProducto(String codigo) {
        try {
            productoDAO.delete(codigo);
            vista.mostrarMensajeExito("Producto eliminado de la base de datos: " + codigo);
        } catch (SQLException e) {
            vista.mostrarMensajeError("Error al eliminar producto en DAO (delete): " + e.getMessage());
        }
    }
}
