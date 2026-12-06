package com.comercialabigail.dao;

import com.comercialabigail.dto.ProductoRotacionDTO;
import com.comercialabigail.interfaces.VentaDAO;
import com.comercialabigail.modelo.Venta;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@Transactional
public class VentaDAOImpl implements VentaDAO {

    @PersistenceContext
    private EntityManager em;

    @Override
    public void create(Venta entity) {
        em.persist(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Venta read(Integer id) {
        return em.find(Venta.class, id);
    }

    @Override
    public void update(Venta entity) {
        em.merge(entity);
    }

    @Override
    public void delete(Integer id) {
        Venta v = read(id);
        if (v != null) {
            em.remove(v);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Venta> findAll() {
        return em.createQuery("SELECT v FROM Venta v ORDER BY v.fechaHora DESC", Venta.class)
                .getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Venta> listarPendientesCobro() {
        return em.createQuery(
                        "SELECT v FROM Venta v WHERE v.estadoVenta IN ('PENDIENTE_COBRO', 'AJUSTADA') ORDER BY v.fechaHora DESC",
                        Venta.class)
                .getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Venta> listarPorCliente(String documentoIdentidad) {
        return em.createQuery(
                        "SELECT v FROM Venta v WHERE v.cliente.documentoIdentidad = :doc ORDER BY v.fechaHora DESC",
                        Venta.class)
                .setParameter("doc", documentoIdentidad)
                .getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Venta> listarPagadasPorRango(LocalDateTime inicio, LocalDateTime fin) {
        return em.createQuery(
                        "SELECT v FROM Venta v WHERE v.estadoVenta = 'PAGADA' "
                                + "AND v.fechaHora >= :inicio AND v.fechaHora <= :fin ORDER BY v.fechaHora DESC",
                        Venta.class)
                .setParameter("inicio", inicio)
                .setParameter("fin", fin)
                .getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoRotacionDTO> obtenerRankingRotacion(LocalDateTime inicio, LocalDateTime fin) {
        return em.createQuery(
                        "SELECT new com.comercialabigail.dto.ProductoRotacionDTO("
                                + "d.producto.codigoProducto, d.producto.nombre, d.producto.categoria, "
                                + "SUM(CAST(d.cantidadVendida AS long)), SUM(d.subtotal)) "
                                + "FROM DetalleVenta d "
                                + "WHERE d.venta.estadoVenta = 'PAGADA' "
                                + "AND d.venta.fechaHora >= :inicio AND d.venta.fechaHora <= :fin "
                                + "GROUP BY d.producto.codigoProducto, d.producto.nombre, d.producto.categoria "
                                + "ORDER BY SUM(d.cantidadVendida) DESC",
                        ProductoRotacionDTO.class)
                .setParameter("inicio", inicio)
                .setParameter("fin", fin)
                .getResultList();
    }
}
