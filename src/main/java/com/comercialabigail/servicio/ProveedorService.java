package com.comercialabigail.servicio;

import com.comercialabigail.dto.ProveedorDTO;
import com.comercialabigail.interfaces.ProveedorDAO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio de gestión de proveedores e importadores (CU02, RF15).
 */
@Service
public class ProveedorService {

    private final ProveedorDAO proveedorDAO;

    public ProveedorService(ProveedorDAO proveedorDAO) {
        this.proveedorDAO = proveedorDAO;
    }

    public List<ProveedorDTO> listarTodos() {
        return proveedorDAO.findAll();
    }

    public List<ProveedorDTO> listarActivos() {
        return proveedorDAO.findActivos();
    }

    public ProveedorDTO obtenerPorRuc(String ruc) {
        return proveedorDAO.read(ruc);
    }

    public void registrar(ProveedorDTO dto) {
        validarDatos(dto);
        if (proveedorDAO.read(dto.getRucProveedor().trim()) != null) {
            throw new IllegalArgumentException("Ya existe un proveedor registrado con el RUC " + dto.getRucProveedor());
        }
        dto.setRucProveedor(dto.getRucProveedor().trim());
        dto.setEstado(true);
        proveedorDAO.create(dto);
    }

    public void actualizar(ProveedorDTO dto) {
        validarDatos(dto);
        proveedorDAO.update(dto);
    }

    private void validarDatos(ProveedorDTO dto) {
        if (dto == null || dto.getRucProveedor() == null || !dto.getRucProveedor().trim().matches("\\d{11}")) {
            throw new IllegalArgumentException("El RUC del proveedor debe contener exactamente 11 dígitos numéricos.");
        }
        if (dto.getRazonSocial() == null || dto.getRazonSocial().isBlank()) {
            throw new IllegalArgumentException("La razón social del proveedor es obligatoria.");
        }
        if (dto.getTelefono() == null || dto.getTelefono().isBlank() || dto.getProcedencia() == null || dto.getProcedencia().isBlank()) {
            throw new IllegalArgumentException("El teléfono y la procedencia del proveedor son obligatorios.");
        }
    }
}
