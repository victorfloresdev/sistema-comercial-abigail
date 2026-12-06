package com.comercialabigail.dao;

import com.comercialabigail.dto.ProductoDTO;
import com.comercialabigail.interfaces.ProductoDAO;
import com.comercialabigail.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación concreta del patrón DAO para la entidad Producto.
 * Encapsula todas las sentencias SQL y la interacción directa con la base de datos PostgreSQL,
 * asegurando que la capa de control o de servicios nunca ejecute código SQL.
 */
public class ProductoDAOImpl implements ProductoDAO {

    @Override
    public void create(ProductoDTO p) throws SQLException {
        String sql = "INSERT INTO producto (codigo_producto, ruc_proveedor, nombre, categoria, "
                   + "costo_base, precio_menor, precio_mayor, imagen_url) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, p.getCodigoProducto());
            ps.setString(2, p.getRucProveedor());
            ps.setString(3, p.getNombre());
            ps.setString(4, p.getCategoria());
            ps.setDouble(5, p.getCostoBase());
            ps.setDouble(6, p.getPrecioMenor());
            ps.setDouble(7, p.getPrecioMayor());
            ps.setString(8, p.getImagenUrl());

            ps.executeUpdate();
        }
    }

    @Override
    public ProductoDTO read(String codigo) throws SQLException {
        String sql = "SELECT codigo_producto, ruc_proveedor, nombre, categoria, "
                   + "costo_base, precio_menor, precio_mayor, imagen_url "
                   + "FROM producto WHERE codigo_producto = ?";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
            }
        }
        return null;
    }

    @Override
    public void update(ProductoDTO p) throws SQLException {
        String sql = "UPDATE producto SET ruc_proveedor = ?, nombre = ?, categoria = ?, "
                   + "costo_base = ?, precio_menor = ?, precio_mayor = ?, imagen_url = ? "
                   + "WHERE codigo_producto = ?";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, p.getRucProveedor());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getCategoria());
            ps.setDouble(4, p.getCostoBase());
            ps.setDouble(5, p.getPrecioMenor());
            ps.setDouble(6, p.getPrecioMayor());
            ps.setString(7, p.getImagenUrl());
            ps.setString(8, p.getCodigoProducto());

            ps.executeUpdate();
        }
    }

    @Override
    public void delete(String codigo) throws SQLException {
        String sql = "DELETE FROM producto WHERE codigo_producto = ?";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }

    @Override
    public List<ProductoDTO> findAll() throws SQLException {
        String sql = "SELECT codigo_producto, ruc_proveedor, nombre, categoria, "
                   + "costo_base, precio_menor, precio_mayor, imagen_url "
                   + "FROM producto ORDER BY codigo_producto ASC";

        List<ProductoDTO> lista = new ArrayList<>();

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearResultSet(rs));
            }
        }
        return lista;
    }

    @Override
    public List<ProductoDTO> buscarPorCategoria(String categoria) throws SQLException {
        String sql = "SELECT codigo_producto, ruc_proveedor, nombre, categoria, "
                   + "costo_base, precio_menor, precio_mayor, imagen_url "
                   + "FROM producto WHERE LOWER(categoria) = LOWER(?) ORDER BY nombre ASC";

        List<ProductoDTO> lista = new ArrayList<>();

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, categoria);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearResultSet(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Mapea un registro de ResultSet a una instancia de ProductoDTO.
     */
    private ProductoDTO mapearResultSet(ResultSet rs) throws SQLException {
        return new ProductoDTO(
                rs.getString("codigo_producto"),
                rs.getString("ruc_proveedor"),
                rs.getString("nombre"),
                rs.getString("categoria"),
                rs.getDouble("costo_base"),
                rs.getDouble("precio_menor"),
                rs.getDouble("precio_mayor"),
                rs.getString("imagen_url")
        );
    }
}
