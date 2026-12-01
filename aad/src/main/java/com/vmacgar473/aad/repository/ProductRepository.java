package com.vmacgar473.aad.repository;

import com.vmacgar473.aad.config.PostgresqlDriver;
import com.vmacgar473.aad.model.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio JDBC para la gestión del catálogo en la tabla 'producto'.
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class ProductRepository implements CrudRepository<Product, Integer> {

    private final PostgresqlDriver driver;

    @Override
    public Product create(Product product) {
        String sql = "INSERT INTO producto (sku, nombre, precio) VALUES (?, ?, ?)";
        try (Connection conn = driver.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, product.sku());
            ps.setString(2, product.name());
            ps.setBigDecimal(3, product.price());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return new Product(rs.getInt(1), product.sku(), product.name(), product.price());
                }
            }
            return product;
        } catch (SQLException e) {
            log.error("Error al crear producto SKU {}: {}", product.sku(), e.getMessage());
            throw new RuntimeException("Error al crear producto", e);
        }
    }

    @Override
    public Product findById(Integer id) {
        String sql = "SELECT id_producto, sku, nombre, precio FROM producto WHERE id_producto = ?";
        try (Connection conn = driver.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? EntityMapper.mapProduct(rs) : null;
            }
        } catch (SQLException e) {
            log.error("Error al buscar producto ID {}: {}", id, e.getMessage());
            throw new RuntimeException("Error al buscar producto", e);
        }
    }

    @Override
    public List<Product> findAll() {
        String sql = "SELECT id_producto, sku, nombre, precio FROM producto ORDER BY id_producto";
        List<Product> products = new ArrayList<>();
        try (Connection conn = driver.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                products.add(EntityMapper.mapProduct(rs));
            }
            return products;
        } catch (SQLException e) {
            log.error("Error al listar productos: {}", e.getMessage());
            throw new RuntimeException("Error al listar productos", e);
        }
    }

    @Override
    public boolean update(Product product) {
        String sql = "UPDATE producto SET sku = ?, nombre = ?, precio = ? WHERE id_producto = ?";
        try (Connection conn = driver.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, product.sku());
            ps.setString(2, product.name());
            ps.setBigDecimal(3, product.price());
            ps.setInt(4, product.id());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Error al actualizar producto ID {}: {}", product.id(), e.getMessage());
            throw new RuntimeException("Error al actualizar producto", e);
        }
    }

    @Override
    public boolean delete(Integer id) {
        String sql = "DELETE FROM producto WHERE id_producto = ?";
        try (Connection conn = driver.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Error al eliminar producto ID {}: {}", id, e.getMessage());
            throw new RuntimeException("Error al eliminar producto", e);
        }
    }
}