package com.comercialabigail.dto;

/**
 * Objeto de Transferencia de Datos (DTO) para la tabla 'producto'.
 * Transporta los datos entre la capa de acceso a datos (DAO),
 * la capa de servicios y la capa de presentación.
 */
public class ProductoDTO {

    private String codigoProducto;
    private String rucProveedor;
    private String nombre;
    private String categoria;
    private double costoBase;
    private double precioMenor;
    private double precioMayor;
    private String imagenUrl;

    public ProductoDTO() {
    }

    public ProductoDTO(String codigoProducto, String rucProveedor, String nombre,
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

    @Override
    public String toString() {
        return "ProductoDTO{" +
                "codigo='" + codigoProducto + '\'' +
                ", nombre='" + nombre + '\'' +
                ", categoria='" + categoria + '\'' +
                ", menor=" + precioMenor +
                ", mayor=" + precioMayor +
                '}';
    }
}
