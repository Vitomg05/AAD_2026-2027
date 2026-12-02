package com.vmacgar473.aad.repository;

import com.vmacgar473.aad.model.Product;
import com.vmacgar473.aad.model.Sale;
import com.vmacgar473.aad.model.Store;
import lombok.experimental.UtilityClass;
import org.springframework.jdbc.core.RowMapper;

import java.sql.Timestamp;

/**
 * Mapeadores de filas (RowMapper) para transformar registros de PostgreSQL
 * en entidades inmutables mediante JdbcTemplate.
 */
@UtilityClass
class EntityMapper {

    /**
     * Mapea una fila de la tabla tienda a un objeto Store.
     */
    final RowMapper<Store> STORE_ROW_MAPPER = (rs, rowNum) -> Store.builder()
            .id(rs.getInt("id_tienda"))
            .code(rs.getString("codigo"))
            .name(rs.getString("nombre"))
            .country(rs.getString("pais"))
            .region(rs.getString("region"))
            .build();

    /**
     * Mapea una fila de la tabla producto a un objeto Product.
     */
    final RowMapper<Product> PRODUCT_ROW_MAPPER = (rs, rowNum) -> Product.builder()
            .id(rs.getInt("id_producto"))
            .sku(rs.getString("sku"))
            .name(rs.getString("nombre"))
            .price(rs.getBigDecimal("precio"))
            .build();

    /**
     * Mapea una fila de la tabla venta a un objeto Sale.
     */
    final RowMapper<Sale> SALE_ROW_MAPPER = (rs, rowNum) -> {
        Timestamp ts = rs.getTimestamp("fecha_venta");
        return Sale.builder()
                .id(rs.getInt("id_venta"))
                .storeId(rs.getInt("id_tienda"))
                .saleDate(ts != null ? ts.toLocalDateTime() : null)
                .total(rs.getBigDecimal("total"))
                .build();
    };
}