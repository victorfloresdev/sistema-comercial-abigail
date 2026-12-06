package com.comercialabigail.servicio;

import com.comercialabigail.dto.ClienteDTO;
import com.comercialabigail.interfaces.ClienteDAO;
import com.comercialabigail.interfaces.VentaDAO;
import com.comercialabigail.modelo.Venta;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio para gestión de clientes frecuentes y mayoristas de provincia (CU05, RF09).
 */
@Service
public class ClienteService {

    private final ClienteDAO clienteDAO;
    private final VentaDAO ventaDAO;

    public ClienteService(ClienteDAO clienteDAO, VentaDAO ventaDAO) {
        this.clienteDAO = clienteDAO;
        this.ventaDAO = ventaDAO;
    }

    public List<ClienteDTO> buscarClientes(String criterio) {
        if (criterio == null || criterio.isBlank()) {
            return clienteDAO.findAll();
        }
        return clienteDAO.buscarPorCriterio(criterio);
    }

    public ClienteDTO obtenerPorDocumento(String documento) {
        return clienteDAO.read(documento);
    }

    public List<Venta> obtenerHistorialCompras(String documento) {
        return ventaDAO.listarPorCliente(documento);
    }

    public void guardarCliente(ClienteDTO dto) {
        if (dto == null || dto.getDocumentoIdentidad() == null || !dto.getDocumentoIdentidad().trim().matches("\\d{8}|\\d{11}")) {
            throw new IllegalArgumentException("El documento de identidad debe tener 8 dígitos (DNI) u 11 dígitos (RUC).");
        }
        if (dto.getNombresCompletos() == null || dto.getNombresCompletos().isBlank()
                || dto.getTelefono() == null || dto.getTelefono().isBlank()
                || dto.getProcedencia() == null || dto.getProcedencia().isBlank()) {
            throw new IllegalArgumentException("Faltan datos obligatorios del cliente (nombre, teléfono o procedencia).");
        }
        dto.setDocumentoIdentidad(dto.getDocumentoIdentidad().trim());
        if (dto.getTipoCliente() == null || dto.getTipoCliente().isBlank()) {
            dto.setTipoCliente("MAYORISTA");
        }
        if (clienteDAO.read(dto.getDocumentoIdentidad()) == null) {
            clienteDAO.create(dto);
        } else {
            clienteDAO.update(dto);
        }
    }
}
