package com.comercialabigail.servicio;

import com.comercialabigail.interfaces.ComprobantePagoDAO;
import com.comercialabigail.interfaces.VentaDAO;
import com.comercialabigail.modelo.ComprobantePago;
import com.comercialabigail.modelo.DetalleVenta;
import com.comercialabigail.modelo.Venta;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Servicio de Caja, Cobranza (Efectivo/Yape), Descuento Automático de Stock
 * y Emisión de Comprobantes en formato 80 mm (CU07, RF07, RF10, RF11).
 */
@Service
public class CajaService {

    private final VentaDAO ventaDAO;
    private final ComprobantePagoDAO comprobantePagoDAO;
    private final StockService stockService;

    public CajaService(VentaDAO ventaDAO, ComprobantePagoDAO comprobantePagoDAO, StockService stockService) {
        this.ventaDAO = ventaDAO;
        this.comprobantePagoDAO = comprobantePagoDAO;
        this.stockService = stockService;
    }

    @Transactional
    public ComprobantePago registrarCobroYDescontarStock(Integer codigoVenta, String metodoPago,
                                                        String tipoDocumento, BigDecimal montoRecibido,
                                                        Integer idUsuarioCajero) {
        Venta venta = ventaDAO.read(codigoVenta);
        if (venta == null) {
            throw new IllegalArgumentException("No se encontró la orden de venta #" + codigoVenta);
        }
        if ("PAGADA".equals(venta.getEstadoVenta())) {
            throw new IllegalArgumentException("La orden #" + codigoVenta + " ya fue cobrada anteriormente.");
        }
        if (!"EFECTIVO".equalsIgnoreCase(metodoPago) && !"YAPE".equalsIgnoreCase(metodoPago)) {
            throw new IllegalArgumentException("Método de pago inválido. Debe seleccionar EFECTIVO o YAPE.");
        }
        if ("EFECTIVO".equalsIgnoreCase(metodoPago) && (montoRecibido == null || montoRecibido.compareTo(venta.getMontoTotal()) < 0)) {
            throw new IllegalArgumentException("El monto recibido en efectivo es insuficiente para cubrir S/ " + venta.getMontoTotal());
        }

        // Descuento automático e inmediato de existencias (RF07)
        for (DetalleVenta det : venta.getDetalles()) {
            stockService.descontarPorVenta(det.getProducto().getCodigoProducto(), det.getCantidadVendida(), idUsuarioCajero);
        }

        venta.setMetodoPago(metodoPago.toUpperCase());
        venta.setEstadoVenta("PAGADA");
        ventaDAO.update(venta);

        long correlativo = comprobantePagoDAO.contarComprobantes() + 1;
        String serie = "BOLETA".equalsIgnoreCase(tipoDocumento) ? "B001" : "NV01";
        String numeroComprobante = String.format("%s-%06d", serie, correlativo);

        ComprobantePago comp = new ComprobantePago();
        comp.setNumeroComprobante(numeroComprobante);
        comp.setVenta(venta);
        comp.setTipoDocumento(tipoDocumento != null && !tipoDocumento.isBlank() ? tipoDocumento.toUpperCase() : "NOTA_VENTA");
        comp.setFechaEmision(LocalDateTime.now());
        comp.setMontoPagado(venta.getMontoTotal());
        comp.setFormatoImpresion("80MM");
        comp.setEstado("EMITIDO");
        comprobantePagoDAO.create(comp);

        return comp;
    }

    public ComprobantePago buscarComprobantePorVenta(Integer codigoVenta) {
        return comprobantePagoDAO.buscarPorCodigoVenta(codigoVenta);
    }

    public ComprobantePago buscarComprobante(String numeroComprobante) {
        return comprobantePagoDAO.read(numeroComprobante);
    }
}
