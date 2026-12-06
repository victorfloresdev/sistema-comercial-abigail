package com.comercialabigail.dao;

import com.comercialabigail.dto.ProductoDTO;
import com.comercialabigail.interfaces.ProductoDAO;
import com.comercialabigail.modelo.Producto;
import com.comercialabigail.modelo.Proveedor;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Implementación concreta del patrón DAO para la entidad Producto sobre Hibernate/JPA.
 * Encapsula las consultas y persistencia sin exponer el acceso a datos a controladores ni vistas.
 */
@Repository
@Transactional
public class ProductoDAOImpl implements ProductoDAO {

    @PersistenceContext
    private EntityManager em;

    @Override
    public void create(ProductoDTO dto) {
        Proveedor proveedor = em.getReference(Proveedor.class, dto.getRucProveedor());
        Producto producto = new Producto(
                dto.getCodigoProducto(),
                proveedor,
                dto.getNombre(),
                dto.getCategoria(),
                BigDecimal.valueOf(dto.getCostoBase()),
                BigDecimal.valueOf(dto.getPrecioMenor()),
                BigDecimal.valueOf(dto.getPrecioMayor()),
                dto.getImagenUrl()
        );
        em.persist(producto);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoDTO read(String codigo) {
        Producto p = em.find(Producto.class, codigo);
        return p != null ? p.toDTO() : null;
    }

    @Override
    public void update(ProductoDTO dto) {
        Producto p = em.find(Producto.class, dto.getCodigoProducto());
        if (p != null) {
            Proveedor proveedor = em.getReference(Proveedor.class, dto.getRucProveedor());
            p.setProveedor(proveedor);
            p.setNombre(dto.getNombre());
            p.setCategoria(dto.getCategoria());
            p.setCostoBase(BigDecimal.valueOf(dto.getCostoBase()));
            p.setPrecioMenor(BigDecimal.valueOf(dto.getPrecioMenor()));
            p.setPrecioMayor(BigDecimal.valueOf(dto.getPrecioMayor()));
            p.setImagenUrl(dto.getImagenUrl());
            em.merge(p);
        }
    }

    @Override
    public void delete(String codigo) {
        Producto p = em.find(Producto.class, codigo);
        if (p != null) {
            em.remove(p);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoDTO> findAll() {
        return em.createQuery("SELECT p FROM Producto p ORDER BY p.codigoProducto ASC", Producto.class)
                .getResultList()
                .stream()
                .map(Producto::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoDTO> buscarPorCategoria(String categoria) {
        return em.createQuery(
                        "SELECT p FROM Producto p WHERE LOWER(p.categoria) = LOWER(:cat) ORDER BY p.nombre ASC",
                        Producto.class)
                .setParameter("cat", categoria)
                .getResultList()
                .stream()
                .map(Producto::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoDTO> buscarPorNombreOCodigo(String criterio) {
        String patron = "%" + (criterio == null ? "" : criterio.trim().toLowerCase()) + "%";
        return em.createQuery(
                        "SELECT p FROM Producto p WHERE LOWER(p.codigoProducto) LIKE :patron "
                                + "OR LOWER(p.nombre) LIKE :patron ORDER BY p.nombre ASC",
                        Producto.class)
                .setParameter("patron", patron)
                .getResultList()
                .stream()
                .map(Producto::toDTO)
                .toList();
    }
}
