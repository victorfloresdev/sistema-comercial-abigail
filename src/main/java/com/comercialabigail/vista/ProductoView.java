package com.comercialabigail.vista;

import com.comercialabigail.dto.ProductoDTO;
import java.util.List;

/**
 * Capa de Vista en la arquitectura MVC (Interfaz / Consola).
 * Encargada de presentar los datos de catálogo, tarifas por volumen y
 * mensajes de estado al usuario del sistema de Comercial Abigail.
 */
public class ProductoView {

    public void mostrarEncabezado(String titulo) {
        System.out.println("=============================================================");
        System.out.println("     COMERCIAL ABIGAIL - SISTEMA DE GESTIÓN Y VENTAS        ");
        System.out.println("     " + titulo);
        System.out.println("=============================================================");
    }

    public void mostrarFichaProducto(ProductoDTO p, int cantidad, double precioUnitarioAplicado, double subtotal) {
        System.out.println("\n--- FICHA DE COTIZACIÓN DE PRODUCTO ---");
        System.out.println(" Código:          " + p.getCodigoProducto());
        System.out.println(" Nombre:          " + p.getNombre());
        System.out.println(" Categoría:       " + p.getCategoria());
        System.out.println(" Proveedor RUC:   " + p.getRucProveedor());
        System.out.println(" Precio Minorista: S/ " + String.format("%.2f", p.getPrecioMenor()) + " (1 a 11 unidades)");
        System.out.println(" Precio Mayorista: S/ " + String.format("%.2f", p.getPrecioMayor()) + " (12 unidades a más)");
        System.out.println(" -------------------------------------------------------------");
        System.out.println(" Cantidad pedida: " + cantidad + " unidades");
        System.out.println(" Tarifa aplicada: S/ " + String.format("%.2f", precioUnitarioAplicado)
                + (cantidad >= 12 ? " [TARIFA MAYORISTA APLICADA]" : " [TARIFA MINORISTA]"));
        System.out.println(" Subtotal línea:  S/ " + String.format("%.2f", subtotal));
        System.out.println("-------------------------------------------------------------");
    }

    public void mostrarCatalogo(List<ProductoDTO> productos) {
        System.out.println("\n--- CATÁLOGO GENERAL DE PRODUCTOS EN ALMACÉN ---");
        if (productos == null || productos.isEmpty()) {
            System.out.println("(No existen productos registrados en la base de datos)");
            return;
        }

        System.out.printf("%-10s | %-30s | %-12s | %-10s | %-10s%n",
                "CÓDIGO", "NOMBRE DEL PRODUCTO", "CATEGORÍA", "P. MENOR", "P. MAYOR");
        System.out.println("--------------------------------------------------------------------------------");
        for (ProductoDTO p : productos) {
            System.out.printf("%-10s | %-30s | %-12s | S/ %-7.2f | S/ %-7.2f%n",
                    p.getCodigoProducto(),
                    truncar(p.getNombre(), 30),
                    truncar(p.getCategoria(), 12),
                    p.getPrecioMenor(),
                    p.getPrecioMayor());
        }
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("Total de productos en catálogo: " + productos.size());
    }

    public void mostrarMensajeExito(String mensaje) {
        System.out.println("[ÉXITO] " + mensaje);
    }

    public void mostrarMensajeError(String error) {
        System.err.println("[ERROR] " + error);
    }

    private String truncar(String texto, int longitud) {
        if (texto == null) return "";
        return texto.length() <= longitud ? texto : texto.substring(0, longitud - 3) + "...";
    }
}
