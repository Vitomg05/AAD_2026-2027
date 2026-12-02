package com.vmacgar473.aad.repository;

import com.vmacgar473.aad.model.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio Spring JDBC para la gestión del catálogo en la tabla 'producto'.
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class ProductRepository implements CrudRepository<Product, Integer> {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public Product create(Product product) {
        String sql = "INSERT INTO producto (sku, nombre, precio) VALUES (?, ?, ?) RETURNING id_producto";
        Integer generatedId = jdbcTemplate.queryForObject(sql, Integer.class,
                product.sku(), product.name(), product.price());
        log.debug("Producto creado con ID {}", generatedId);
        return Product.builder()
                .id(generatedId)
                .sku(product.sku())
                .name(product.name())
                .price(product.price())
                .build();
    }

    @Override
    public Product findById(Integer id) {
        String sql = "SELECT id_producto, sku, nombre, precio FROM producto WHERE id_producto = ?";
        List<Product> results = jdbcTemplate.query(sql, EntityMapper.PRODUCT_ROW_MAPPER, id);
        return results.stream().findFirst().orElse(null);
    }

    @Override
    public List<Product> findAll() {
        String sql = "SELECT id_producto, sku, nombre, precio FROM producto ORDER BY id_producto";
        return jdbcTemplate.query(sql, EntityMapper.PRODUCT_ROW_MAPPER);
    }

    @Override
    public boolean update(Product product) {
        String sql = "UPDATE producto SET sku = ?, nombre = ?, precio = ? WHERE id_producto = ?";
        int rows = jdbcTemplate.update(sql, product.sku(), product.name(), product.price(), product.id());
        return rows > 0;
    }

    @Override
    public boolean delete(Integer id) {
        String sql = "DELETE FROM producto WHERE id_producto = ?";
        return jdbcTemplate.update(sql, id) > 0;
    }
}