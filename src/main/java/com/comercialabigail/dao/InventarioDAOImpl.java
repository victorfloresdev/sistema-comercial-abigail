package com.comercialabigail.dao;

import com.comercialabigail.dto.InventarioDTO;
import com.comercialabigail.interfaces.InventarioDAO;
import com.comercialabigail.modelo.Inventario;
import com.comercialabigail.modelo.Producto;
import com.comercialabigail.modelo.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@Transactional
public class InventarioDAOImpl implements InventarioDAO {

    @PersistenceContext
    private EntityManager em;

    @Override
    public void create(InventarioDTO dto) {
        Inventario inv = new Inventario();
        inv.setProducto(em.getReference(Producto.class, dto.getCodigoProducto()));
        inv.setUsuario(em.getReference(Usuario.class, dto.getIdUsuario()));
        inv.setCantidadActual(dto.getCantidadActual());
        inv.setStockMinimo(dto.getStockMinimo() != null ? dto.getStockMinimo() : 30);
        inv.setUbicacionAlmacen(dto.getUbicacionAlmacen());
        inv.setFechaActualizacion(dto.getFechaActualizacion() != null ? dto.getFechaActualizacion() : LocalDateTime.now());
        inv.setMotivoUltimoAjuste(dto.getMotivoUltimoAjuste());
        em.persist(inv);
    }

    @Override
    @Transactional(readOnly = true)
    public InventarioDTO read(Integer id) {
        Inventario inv = em.find(Inventario.class, id);
        return inv != null ? mapearDTO(inv) : null;
    }

    @Override
    public void update(InventarioDTO dto) {
        Inventario inv = em.find(Inventario.class, dto.getCodigoInventario());
        if (inv != null) {
            inv.setCantidadActual(dto.getCantidadActual());
            inv.setStockMinimo(dto.getStockMinimo());
            inv.setUbicacionAlmacen(dto.getUbicacionAlmacen());
            inv.setFechaActualizacion(LocalDateTime.now());
            if (dto.getIdUsuario() != null) {
                inv.setUsuario(em.getReference(Usuario.class, dto.getIdUsuario()));
            }
            inv.setMotivoUltimoAjuste(dto.getMotivoUltimoAjuste());
            em.merge(inv);
        }
    }

    @Override
    public void delete(Integer id) {
        Inventario inv = em.find(Inventario.class, id);
        if (inv != null) {
            em.remove(inv);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public InventarioDTO buscarPorCodigoProducto(String codigoProducto) {
        List<Inventario> lista = em.createQuery(
                        "SELECT i FROM Inventario i WHERE i.producto.codigoProducto = :cod", Inventario.class)
                .setParameter("cod", codigoProducto)
                .getResultList();
        return lista.isEmpty() ? null : mapearDTO(lista.get(0));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventarioDTO> findAll() {
        return em.createQuery("SELECT i FROM Inventario i ORDER BY i.producto.nombre ASC", Inventario.class)
                .getResultList()
                .stream()
                .map(this::mapearDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventarioDTO> buscarPorCriterio(String criterio) {
        String patron = "%" + (criterio == null ? "" : criterio.trim().toLowerCase()) + "%";
        return em.createQuery(
                        "SELECT i FROM Inventario i WHERE LOWER(i.producto.codigoProducto) LIKE :p "
                                + "OR LOWER(i.producto.nombre) LIKE :p "
                                + "OR LOWER(i.producto.categoria) LIKE :p ORDER BY i.producto.nombre ASC",
                        Inventario.class)
                .setParameter("p", patron)
                .getResultList()
                .stream()
                .map(this::mapearDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventarioDTO> listarStockBajo() {
        return em.createQuery(
                        "SELECT i FROM Inventario i WHERE i.cantidadActual <= i.stockMinimo ORDER BY i.cantidadActual ASC",
                        Inventario.class)
                .getResultList()
                .stream()
                .map(this::mapearDTO)
                .toList();
    }

    @Override
    public void actualizarStockYAuditoria(String codigoProducto, int nuevaCantidad, Integer idUsuario, String motivo) {
        List<Inventario> lista = em.createQuery(
                        "SELECT i FROM Inventario i WHERE i.producto.codigoProducto = :cod", Inventario.class)
                .setParameter("cod", codigoProducto)
                .getResultList();
        if (lista.isEmpty()) {
            throw new IllegalArgumentException("No existe registro de inventario para el producto: " + codigoProducto);
        }
        Inventario inv = lista.get(0);
        inv.setCantidadActual(nuevaCantidad);
        inv.setFechaActualizacion(LocalDateTime.now());
        inv.setMotivoUltimoAjuste(motivo);
        if (idUsuario != null) {
            inv.setUsuario(em.getReference(Usuario.class, idUsuario));
        }
        em.merge(inv);
    }

    private InventarioDTO mapearDTO(Inventario inv) {
        InventarioDTO dto = new InventarioDTO();
        dto.setCodigoInventario(inv.getCodigoInventario());
        dto.setCodigoProducto(inv.getProducto().getCodigoProducto());
        dto.setNombreProducto(inv.getProducto().getNombre());
        dto.setCategoriaProducto(inv.getProducto().getCategoria());
        dto.setPrecioMenor(inv.getProducto().getPrecioMenor().doubleValue());
        dto.setPrecioMayor(inv.getProducto().getPrecioMayor().doubleValue());
        dto.setImagenUrl(inv.getProducto().getImagenUrl());
        dto.setIdUsuario(inv.getUsuario().getIdUsuario());
        dto.setUsuarioResponsable(inv.getUsuario().getNombreCompleto());
        dto.setCantidadActual(inv.getCantidadActual());
        dto.setStockMinimo(inv.getStockMinimo());
        dto.setUbicacionAlmacen(inv.getUbicacionAlmacen());
        dto.setFechaActualizacion(inv.getFechaActualizacion());
        dto.setMotivoUltimoAjuste(inv.getMotivoUltimoAjuste());
        return dto;
    }
}
