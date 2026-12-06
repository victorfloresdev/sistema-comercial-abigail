package com.comercialabigail.servicio;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Servicio especializado en la regla de tarifas diferenciadas por volumen (RF05).
 */
@Service
public class ReglaPreciosService {

    public static final int UMBRAL_DOCENA = 12;

    public String determinarTipoTarifa(int cantidad) {
        return cantidad >= UMBRAL_DOCENA ? "MAYORISTA" : "MINORISTA";
    }

    public BigDecimal obtenerPrecioAplicable(int cantidad, BigDecimal precioMenor, BigDecimal precioMayor) {
        return cantidad >= UMBRAL_DOCENA ? precioMayor : precioMenor;
    }

    public BigDecimal calcularSubtotal(int cantidad, BigDecimal precioMenor, BigDecimal precioMayor) {
        BigDecimal precio = obtenerPrecioAplicable(cantidad, precioMenor, precioMayor);
        return precio.multiply(BigDecimal.valueOf(cantidad)).setScale(2, RoundingMode.HALF_UP);
    }
}
