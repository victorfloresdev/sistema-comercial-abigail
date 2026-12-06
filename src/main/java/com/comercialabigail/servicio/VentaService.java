package com.comercialabigail.servicio;

import com.comercialabigail.dto.InventarioDTO;
import com.comercialabigail.dto.ItemPedidoDTO;
import com.comercialabigail.dto.VentaDTO;
import com.comercialabigail.interfaces.ClienteDAO;
import com.comercialabigail.interfaces.VentaDAO;
import com.comercialabigail.modelo.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.List;

/**
 * Servicio de Punto de Venta (POS): armado dinámico de pedidos, tarifa automática,
 * ajuste «bajar pedido» (< 2s) y confirmación de orden para caja (CU06, RF04, RF05, RF06, RNF04).
 */
@Service
public class VentaService {

    private final StockService stockService;
    private final ReglaPreciosService reglaPreciosService;
    private final VentaDAO ventaDAO;
    private final ClienteDAO clienteDAO;

    @PersistenceContext
    private EntityManager em;

    public VentaService(StockService stockService, ReglaPreciosService reglaPreciosService,
                        VentaDAO ventaDAO, ClienteDAO clienteDAO) {
        this.stockService = stockService;
        this.reglaPreciosService = reglaPreciosService;
        this.ventaDAO = ventaDAO;
        this.clienteDAO = clienteDAO;
    }

    public void agregarOActualizarItem(VentaDTO carrito, String codigoProducto, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad solicitada debe ser mayor a cero.");
        }
        InventarioDTO inv = stockService.obtenerPorCodigoProducto(codigoProducto);
        if (inv == null) {
            throw new IllegalArgumentException("No se encontró el producto en inventario: " + codigoProducto);
        }

        ItemPedidoDTO existente = carrito.getItems().stream()
                .filter(i -> i.getCodigoProducto().equals(codigoProducto))
                .findFirst()
                .orElse(null);

        int cantidadFinal = (existente != null ? existente.getCantidad() : 0) + cantidad;
        if (cantidadFinal > inv.getCantidadActual()) {
            throw new IllegalArgumentException("Stock insuficiente para realizar la venta: solo quedan "
                    + inv.getCantidadActual() + " unidades disponibles de " + inv.getNombreProducto() + ".");
        }

        if (existente == null) {
            existente = new ItemPedidoDTO();
            existente.setCodigoProducto(inv.getCodigoProducto());
            existente.setNombreProducto(inv.getNombreProducto());
            existente.setPrecioMenor(BigDecimal.valueOf(inv.getPrecioMenor()));
            existente.setPrecioMayor(BigDecimal.valueOf(inv.getPrecioMayor()));
            carrito.getItems().add(existente);
        }
        existente.setStockDisponible(inv.getCantidadActual());
        aplicarTarifaYRecalcularItem(existente, cantidadFinal);
        recalcularTotalCarrito(carrito);
    }

    /**
     * Funcionalidad crítica «Bajar pedido» (RF06, RNF04):
     * Permite reducir cantidades o eliminar ítems recalculando tarifas y monto total al instante.
     */
    public void ajustarCantidadBajarPedido(VentaDTO carrito, String codigoProducto, int nuevaCantidad) {
        if (nuevaCantidad <= 0) {
            eliminarItem(carrito, codigoProducto);
            return;
        }
        InventarioDTO inv = stockService.obtenerPorCodigoProducto(codigoProducto);
        if (inv != null && nuevaCantidad > inv.getCantidadActual()) {
            throw new IllegalArgumentException("Stock insuficiente: solo quedan "
                    + inv.getCantidadActual() + " unidades disponibles.");
        }
        for (ItemPedidoDTO item : carrito.getItems()) {
            if (item.getCodigoProducto().equals(codigoProducto)) {
                aplicarTarifaYRecalcularItem(item, nuevaCantidad);
                break;
            }
        }
        recalcularTotalCarrito(carrito);
    }

    public void eliminarItem(VentaDTO carrito, String codigoProducto) {
        Iterator<ItemPedidoDTO> it = carrito.getItems().iterator();
        while (it.hasNext()) {
            if (it.next().getCodigoProducto().equals(codigoProducto)) {
                it.remove();
                break;
            }
        }
        recalcularTotalCarrito(carrito);
    }

    private void aplicarTarifaYRecalcularItem(ItemPedidoDTO item, int cantidad) {
        item.setCantidad(cantidad);
        item.setTipoTarifaAplicada(reglaPreciosService.determinarTipoTarifa(cantidad));
        item.setPrecioAplicado(reglaPreciosService.obtenerPrecioAplicable(cantidad, item.getPrecioMenor(), item.getPrecioMayor()));
        item.setSubtotal(reglaPreciosService.calcularSubtotal(cantidad, item.getPrecioMenor(), item.getPrecioMayor()));
    }

    public void recalcularTotalCarrito(VentaDTO carrito) {
        BigDecimal total = carrito.getItems().stream()
                .map(ItemPedidoDTO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        carrito.setMontoTotal(total);
    }

    @Transactional
    public Venta confirmarPedidoParaCaja(VentaDTO carrito, Integer idUsuarioVendedor) {
        if (carrito == null || carrito.getItems().isEmpty()) {
            throw new IllegalArgumentException("Debe agregar al menos un producto antes de confirmar el pedido.");
        }
        recalcularTotalCarrito(carrito);

        Venta venta = new Venta();
        if (carrito.getDocumentoCliente() != null && !carrito.getDocumentoCliente().isBlank()
                && clienteDAO.read(carrito.getDocumentoCliente()) != null) {
            venta.setCliente(em.getReference(Cliente.class, carrito.getDocumentoCliente()));
        }
        venta.setUsuario(em.getReference(Usuario.class, idUsuarioVendedor));
        venta.setFechaHora(LocalDateTime.now());
        boolean tieneMayorista = carrito.getItems().stream().anyMatch(i -> "MAYORISTA".equals(i.getTipoTarifaAplicada()));
        boolean tieneMinorista = carrito.getItems().stream().anyMatch(i -> "MINORISTA".equals(i.getTipoTarifaAplicada()));
        venta.setTipoVenta(tieneMayorista && tieneMinorista ? "MIXTA" : (tieneMayorista ? "MAYORISTA" : "MINORISTA"));
        venta.setMontoTotal(carrito.getMontoTotal());
        venta.setMetodoPago("PENDIENTE");
        venta.setEstadoVenta("PENDIENTE_COBRO");

        for (ItemPedidoDTO item : carrito.getItems()) {
            InventarioDTO inv = stockService.obtenerPorCodigoProducto(item.getCodigoProducto());
            if (inv == null || inv.getCantidadActual() < item.getCantidad()) {
                throw new IllegalArgumentException("Stock insuficiente para " + item.getNombreProducto());
            }
            DetalleVenta det = new DetalleVenta();
            det.setProducto(em.getReference(Producto.class, item.getCodigoProducto()));
            det.setCantidadVendida(item.getCantidad());
            det.setTipoTarifaAplicada(item.getTipoTarifaAplicada());
            det.setPrecioAplicado(item.getPrecioAplicado());
            det.setSubtotal(item.getSubtotal());
            venta.agregarDetalle(det);
        }

        ventaDAO.create(venta);
        return venta;
    }

    public List<Venta> listarPendientesCobro() {
        return ventaDAO.listarPendientesCobro();
    }

    public Venta obtenerVenta(Integer codigoVenta) {
        return ventaDAO.read(codigoVenta);
    }
}
