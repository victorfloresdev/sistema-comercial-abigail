package com.comercialabigail.dto;

public class ProveedorDTO {

    private String rucProveedor;
    private String razonSocial;
    private String telefono;
    private String procedencia;
    private Boolean estado = true;

    public ProveedorDTO() {
    }

    public ProveedorDTO(String rucProveedor, String razonSocial, String telefono, String procedencia, Boolean estado) {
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
