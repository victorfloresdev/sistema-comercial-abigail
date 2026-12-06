package com.comercialabigail.dao;

import com.comercialabigail.interfaces.UsuarioDAO;
import com.comercialabigail.modelo.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class UsuarioDAOImpl implements UsuarioDAO {

    @PersistenceContext
    private EntityManager em;

    @Override
    public void create(Usuario entity) {
        em.persist(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario read(Integer id) {
        return em.find(Usuario.class, id);
    }

    @Override
    public void update(Usuario entity) {
        em.merge(entity);
    }

    @Override
    public void delete(Integer id) {
        Usuario u = read(id);
        if (u != null) {
            em.remove(u);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorUsername(String username) {
        List<Usuario> lista = em.createQuery(
                        "SELECT u FROM Usuario u WHERE LOWER(u.username) = LOWER(:username)", Usuario.class)
                .setParameter("username", username)
                .getResultList();
        return lista.stream().findFirst();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> findAll() {
        return em.createQuery("SELECT u FROM Usuario u ORDER BY u.idUsuario ASC", Usuario.class)
                .getResultList();
    }
}
