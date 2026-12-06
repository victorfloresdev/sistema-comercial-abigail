package com.comercialabigail.modelo;

import com.comercialabigail.dto.ProductoDTO;

/**
 * Clase de Entidad del Dominio (Modelo en el patrón MVC).
 * Encapsula los atributos de negocio y la lógica operativa para el cálculo
 * de tarifas minoristas y mayoristas según el volumen de compra en Comercial Abigail.
 */
public class Producto {

    private String codigoProducto;
    private String rucProveedor;
    private String nombre;
    private String categoria;
    private double costoBase;
    private double precioMenor;
    private double precioMayor;
    private String imagenUrl;

    public Producto() {
    }

    public Producto(String codigoProducto, String rucProveedor, String nombre,
                    String categoria, double costoBase, double precioMenor,
                    double precioMayor, String imagenUrl) {
        this.codigoProducto = codigoProducto;
        this.rucProveedor = rucProveedor;
        this.nombre = nombre;
        this.categoria = categoria;
        this.costoBase = costoBase;
        this.precioMenor = precioMenor;
        this.precioMayor = precioMayor;
        this.imagenUrl = imagenUrl;
    }

    /**
     * Construye un modelo a partir de un DTO recibido de la persistencia.
     * @param dto Objeto DTO.
     */
    public Producto(ProductoDTO dto) {
        if (dto != null) {
            this.codigoProducto = dto.getCodigoProducto();
            this.rucProveedor = dto.getRucProveedor();
            this.nombre = dto.getNombre();
            this.categoria = dto.getCategoria();
            this.costoBase = dto.getCostoBase();
            this.precioMenor = dto.getPrecioMenor();
            this.precioMayor = dto.getPrecioMayor();
            this.imagenUrl = dto.getImagenUrl();
        }
    }

    /**
     * Convierte el modelo de dominio en un DTO para transporte o persistencia.
     * @return ProductoDTO correspondiente.
     */
    public ProductoDTO toDTO() {
        return new ProductoDTO(codigoProducto, rucProveedor, nombre, categoria,
                costoBase, precioMenor, precioMayor, imagenUrl);
    }

    /**
     * Regla de Negocio Crítica (RF05):
     * Si la cantidad es menor a una docena (1 a 11 unidades), aplica precio minorista.
     * Si la cantidad es igual o mayor a una docena (12 a más unidades), aplica tarifa mayorista.
     *
     * @param cantidad Cantidad solicitada por el cliente.
     * @return Precio unitario aplicable.
     */
    public double obtenerPrecioPorVolumen(int cantidad) {
        if (cantidad >= 12) {
            return this.precioMayor;
        }
        return this.precioMenor;
    }

    /**
     * Calcula el subtotal multiplicando la cantidad por la tarifa correspondiente.
     *
     * @param cantidad Cantidad solicitada.
     * @return Subtotal monetario calculado.
     */
    public double calcularSubtotal(int cantidad) {
        return obtenerPrecioPorVolumen(cantidad) * cantidad;
    }

    // Getters y Setters
    public String getCodigoProducto() {
        return codigoProducto;
    }

    public void setCodigoProducto(String codigoProducto) {
        this.codigoProducto = codigoProducto;
    }

    public String getRucProveedor() {
        return rucProveedor;
    }

    public void setRucProveedor(String rucProveedor) {
        this.rucProveedor = rucProveedor;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public double getCostoBase() {
        return costoBase;
    }

    public void setCostoBase(double costoBase) {
        this.costoBase = costoBase;
    }

    public double getPrecioMenor() {
        return precioMenor;
    }

    public void setPrecioMenor(double precioMenor) {
        this.precioMenor = precioMenor;
    }

    public double getPrecioMayor() {
        return precioMayor;
    }

    public void setPrecioMayor(double precioMayor) {
        this.precioMayor = precioMayor;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }
}
