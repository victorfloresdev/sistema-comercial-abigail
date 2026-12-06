package com.comercialabigail.modelo;

import jakarta.persistence.*;

/**
 * Entidad del dominio para clientes minoristas y mayoristas frecuentes (RF09).
 */
@Entity
@Table(name = "cliente")
public class Cliente {

    @Id
    @Column(name = "documento_identidad", nullable = false, length = 11)
    private String documentoIdentidad;

    @Column(name = "nombres_completos", nullable = false, length = 120)
    private String nombresCompletos;

    @Column(name = "tipo_cliente", nullable = false, length = 20)
    private String tipoCliente; // MINORISTA, MAYORISTA

    @Column(name = "telefono", nullable = false, length = 15)
    private String telefono;

    @Column(name = "procedencia", nullable = false, length = 60)
    private String procedencia;

    public Cliente() {
    }

    public Cliente(String documentoIdentidad, String nombresCompletos, String tipoCliente, String telefono, String procedencia) {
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
