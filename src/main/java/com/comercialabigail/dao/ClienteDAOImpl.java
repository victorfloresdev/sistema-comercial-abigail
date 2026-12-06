package com.comercialabigail.dao;

import com.comercialabigail.dto.ClienteDTO;
import com.comercialabigail.interfaces.ClienteDAO;
import com.comercialabigail.modelo.Cliente;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public class ClienteDAOImpl implements ClienteDAO {

    @PersistenceContext
    private EntityManager em;

    @Override
    public void create(ClienteDTO dto) {
        Cliente c = new Cliente(
                dto.getDocumentoIdentidad(),
                dto.getNombresCompletos(),
                dto.getTipoCliente(),
                dto.getTelefono(),
                dto.getProcedencia()
        );
        em.persist(c);
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteDTO read(String documento) {
        Cliente c = em.find(Cliente.class, documento);
        return c != null ? mapearDTO(c) : null;
    }

    @Override
    public void update(ClienteDTO dto) {
        Cliente c = em.find(Cliente.class, dto.getDocumentoIdentidad());
        if (c != null) {
            c.setNombresCompletos(dto.getNombresCompletos());
            c.setTipoCliente(dto.getTipoCliente());
            c.setTelefono(dto.getTelefono());
            c.setProcedencia(dto.getProcedencia());
            em.merge(c);
        }
    }

    @Override
    public void delete(String documento) {
        Cliente c = em.find(Cliente.class, documento);
        if (c != null) {
            em.remove(c);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteDTO> findAll() {
        return em.createQuery("SELECT c FROM Cliente c ORDER BY c.nombresCompletos ASC", Cliente.class)
                .getResultList()
                .stream()
                .map(this::mapearDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteDTO> buscarPorCriterio(String criterio) {
        String patron = "%" + (criterio == null ? "" : criterio.trim().toLowerCase()) + "%";
        return em.createQuery(
                        "SELECT c FROM Cliente c WHERE LOWER(c.documentoIdentidad) LIKE :p "
                                + "OR LOWER(c.nombresCompletos) LIKE :p "
                                + "OR LOWER(c.procedencia) LIKE :p ORDER BY c.nombresCompletos ASC",
                        Cliente.class)
                .setParameter("p", patron)
                .getResultList()
                .stream()
                .map(this::mapearDTO)
                .toList();
    }

    private ClienteDTO mapearDTO(Cliente c) {
        return new ClienteDTO(c.getDocumentoIdentidad(), c.getNombresCompletos(), c.getTipoCliente(), c.getTelefono(), c.getProcedencia());
    }
}
