package com.comercialabigail.dto;

public class ClienteDTO {

    private String documentoIdentidad;
    private String nombresCompletos;
    private String tipoCliente;
    private String telefono;
    private String procedencia;

    public ClienteDTO() {
    }

    public ClienteDTO(String documentoIdentidad, String nombresCompletos, String tipoCliente, String telefono, String procedencia) {
        this.documentoIdentidad = documentoIdentidad;
        this.nombresCompletos = nombresCompletos;
        this.tipoCliente = tipoCliente;
        this.telefono = telefono;
        this.procedencia = procedencia;
    }

    public String getDocumentoIdentidad() {
        return documentoIdentidad;
    }

    public void setDocumentoIdentidad(String documentoIdentidad) {
        this.documentoIdentidad = documentoIdentidad;
    }

    public String getNombresCompletos() {
        return nombresCompletos;
    }

    public void setNombresCompletos(String nombresCompletos) {
        this.nombresCompletos = nombresCompletos;
    }

    public String getTipoCliente() {
        return tipoCliente;
    }

    public void setTipoCliente(String tipoCliente) {
        this.tipoCliente = tipoCliente;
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
}
