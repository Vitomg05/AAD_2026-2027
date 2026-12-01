package com.vmacgar473.aad.repository;

import com.vmacgar473.aad.model.Product;
import com.vmacgar473.aad.model.Sale;
import com.vmacgar473.aad.model.Store;
import lombok.experimental.UtilityClass;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

@UtilityClass
class EntityMapper {

    Store mapStore(ResultSet rs) throws SQLException {
        return new Store(rs.getInt("id_tienda"), rs.getString("codigo"),
                rs.getString("nombre"), rs.getString("pais"), rs.getString("region"));
    }

    Product mapProduct(ResultSet rs) throws SQLException {
        return new Product(rs.getInt("id_producto"), rs.getString("sku"),
                rs.getString("nombre"), rs.getBigDecimal("precio"));
    }

    Sale mapSale(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("fecha_venta");
        return new Sale(rs.getInt("id_venta"), rs.getInt("id_tienda"),
                ts != null ? ts.toLocalDateTime() : null, rs.getBigDecimal("total"));
    }
}