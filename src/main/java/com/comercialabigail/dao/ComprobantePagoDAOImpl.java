package com.comercialabigail.dao;

import com.comercialabigail.interfaces.ComprobantePagoDAO;
import com.comercialabigail.modelo.ComprobantePago;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public class ComprobantePagoDAOImpl implements ComprobantePagoDAO {

    @PersistenceContext
    private EntityManager em;

    @Override
    public void create(ComprobantePago entity) {
        em.persist(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public ComprobantePago read(String id) {
        return em.find(ComprobantePago.class, id);
    }

    @Override
    public void update(ComprobantePago entity) {
        em.merge(entity);
    }

    @Override
    public void delete(String id) {
        ComprobantePago c = read(id);
        if (c != null) {
            em.remove(c);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ComprobantePago buscarPorCodigoVenta(Integer codigoVenta) {
        List<ComprobantePago> lista = em.createQuery(
                        "SELECT c FROM ComprobantePago c WHERE c.venta.codigoVenta = :cod", ComprobantePago.class)
                .setParameter("cod", codigoVenta)
                .getResultList();
        return lista.isEmpty() ? null : lista.get(0);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComprobantePago> findAll() {
        return em.createQuery("SELECT c FROM ComprobantePago c ORDER BY c.fechaEmision DESC", ComprobantePago.class)
                .getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public long contarComprobantes() {
        return em.createQuery("SELECT COUNT(c) FROM ComprobantePago c", Long.class).getSingleResult();
    }
}
