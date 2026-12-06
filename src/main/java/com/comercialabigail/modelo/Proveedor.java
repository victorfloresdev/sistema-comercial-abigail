package com.comercialabigail.modelo;

import jakarta.persistence.*;

/**
 * Entidad del dominio para el directorio de proveedores e importadores (RF15).
 */
@Entity
@Table(name = "proveedor")
public class Proveedor {

    @Id
    @Column(name = "ruc_proveedor", nullable = false, length = 11, columnDefinition = "CHAR(11)")
    private String rucProveedor;

    @Column(name = "razon_social", nullable = false, length = 120)
    private String razonSocial;

    @Column(name = "telefono", nullable = false, length = 15)
    private String telefono;

    @Column(name = "procedencia", nullable = false, length = 60)
    private String procedencia;

    @Column(name = "estado", nullable = false)
    private Boolean estado = true;

    public Proveedor() {
    }

    public Proveedor(String rucProveedor, String razonSocial, String telefono, String procedencia, Boolean estado) {
        this.rucProveedor = rucProveedor;
        this.razonSocial = razonSocial;
        this.telefono = telefono;
        this.procedencia = procedencia;
        this.estado = estado;
    }

    public String getRucProveedor() {
        return rucProveedor;
    }

    public void setRucProveedor(String rucProveedor) {
        this.rucProveedor = rucProveedor;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getProcedencia() {
        return procedencia;
    }

    public void setProcedencia(String procedencia) {
        this.procedencia = procedencia;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }
}
