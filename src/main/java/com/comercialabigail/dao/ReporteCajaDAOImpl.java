package com.comercialabigail.dao;

import com.comercialabigail.interfaces.ReporteCajaDAO;
import com.comercialabigail.modelo.ReporteCaja;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public class ReporteCajaDAOImpl implements ReporteCajaDAO {

    @PersistenceContext
    private EntityManager em;

    @Override
    public void create(ReporteCaja entity) {
        em.persist(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public ReporteCaja read(Integer id) {
        return em.find(ReporteCaja.class, id);
    }

    @Override
    public void update(ReporteCaja entity) {
        em.merge(entity);
    }

    @Override
    public void delete(Integer id) {
        ReporteCaja r = read(id);
        if (r != null) {
            em.remove(r);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReporteCaja> findAll() {
        return em.createQuery("SELECT r FROM ReporteCaja r ORDER BY r.fechaReporte DESC", ReporteCaja.class)
                .getResultList();
    }
}
