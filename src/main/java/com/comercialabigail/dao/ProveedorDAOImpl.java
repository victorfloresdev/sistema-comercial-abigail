package com.comercialabigail.dao;

import com.comercialabigail.dto.ProveedorDTO;
import com.comercialabigail.interfaces.ProveedorDAO;
import com.comercialabigail.modelo.Proveedor;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public class ProveedorDAOImpl implements ProveedorDAO {

    @PersistenceContext
    private EntityManager em;

    @Override
    public void create(ProveedorDTO dto) {
        Proveedor p = new Proveedor(
                dto.getRucProveedor(),
                dto.getRazonSocial(),
                dto.getTelefono(),
                dto.getProcedencia(),
                dto.getEstado() != null ? dto.getEstado() : true
        );
        em.persist(p);
    }

    @Override
    @Transactional(readOnly = true)
    public ProveedorDTO read(String ruc) {
        Proveedor p = em.find(Proveedor.class, ruc);
        return p != null ? mapearDTO(p) : null;
    }

    @Override
    public void update(ProveedorDTO dto) {
        Proveedor p = em.find(Proveedor.class, dto.getRucProveedor());
        if (p != null) {
            p.setRazonSocial(dto.getRazonSocial());
            p.setTelefono(dto.getTelefono());
            p.setProcedencia(dto.getProcedencia());
            p.setEstado(dto.getEstado() != null ? dto.getEstado() : true);
            em.merge(p);
        }
    }

    @Override
    public void delete(String ruc) {
        Proveedor p = em.find(Proveedor.class, ruc);
        if (p != null) {
            p.setEstado(false);
            em.merge(p);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProveedorDTO> findAll() {
        return em.createQuery("SELECT p FROM Proveedor p ORDER BY p.razonSocial ASC", Proveedor.class)
                .getResultList()
                .stream()
                .map(this::mapearDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProveedorDTO> findActivos() {
        return em.createQuery("SELECT p FROM Proveedor p WHERE p.estado = TRUE ORDER BY p.razonSocial ASC", Proveedor.class)
                .getResultList()
                .stream()
                .map(this::mapearDTO)
                .toList();
    }

    private ProveedorDTO mapearDTO(Proveedor p) {
        return new ProveedorDTO(p.getRucProveedor(), p.getRazonSocial(), p.getTelefono(), p.getProcedencia(), p.getEstado());
    }
}
