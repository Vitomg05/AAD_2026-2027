package com.vmacgar473.aad.repository;

import com.vmacgar473.aad.config.PostgresqlDriver;
import com.vmacgar473.aad.model.Sale;
import com.vmacgar473.aad.model.SaleDetail;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio JDBC para cabecera de ventas, líneas de detalle y funciones PL/pgSQL.
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class SaleRepository {

    private final PostgresqlDriver driver;

    public Sale createHeader(Sale sale) {
        String sql = "INSERT INTO venta (id_tienda, total) VALUES (?, ?)";
        try {
            Connection conn = driver.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, sale.storeId());
                ps.setBigDecimal(2, sale.total());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return new Sale(rs.getInt(1), sale.storeId(), sale.saleDate(), sale.total());
                    }
                }
            } finally {
                if (conn.getAutoCommit()) conn.close();
            }
            return sale;
        } catch (SQLException e) {
            log.error("Error al crear cabecera de venta: {}", e.getMessage());
            throw new RuntimeException("Error al crear cabecera de venta", e);
        }
    }

    public void createDetail(Integer saleId, SaleDetail detail) {
        createDetailsBatch(saleId, List.of(detail));
    }

    public void createDetailsBatch(Integer saleId, List<SaleDetail> details) {
        String sql = "INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario) VALUES (?, ?, ?, ?)";
        try {
            Connection conn = driver.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (SaleDetail d : details) {
                    ps.setInt(1, saleId);
                    ps.setInt(2, d.productId());
                    ps.setInt(3, d.quantity());
                    ps.setBigDecimal(4, d.unitPrice());
                    ps.addBatch();
                }
                ps.executeBatch();
            } finally {
                if (conn.getAutoCommit()) conn.close();
            }
        } catch (SQLException e) {
            log.error("Error al insertar detalles de venta ID {}: {}", saleId, e.getMessage());
            throw new RuntimeException("Error al insertar detalles de venta", e);
        }
    }

    public Sale findById(Integer id) {
        String sql = "SELECT id_venta, id_tienda, fecha_venta, total FROM venta WHERE id_venta = ?";
        try (Connection conn = driver.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? EntityMapper.mapSale(rs) : null;
            }
        } catch (SQLException e) {
            log.error("Error al buscar venta ID {}: {}", id, e.getMessage());
            throw new RuntimeException("Error al buscar venta", e);
        }
    }

    public List<Sale> findAll() {
        String sql = "SELECT id_venta, id_tienda, fecha_venta, total FROM venta ORDER BY id_venta";
        List<Sale> sales = new ArrayList<>();
        try (Connection conn = driver.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sales.add(EntityMapper.mapSale(rs));
            }
            return sales;
        } catch (SQLException e) {
            log.error("Error al listar ventas: {}", e.getMessage());
            throw new RuntimeException("Error al listar ventas", e);
        }
    }

    public BigDecimal calculateTotalSalesByStore(Integer storeId) {
        String sql = "{ ? = call calcular_total_ventas_tienda(?) }";
        try (Connection conn = driver.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.NUMERIC);
            cs.setInt(2, storeId);
            cs.execute();
            return cs.getBigDecimal(1);
        } catch (SQLException e) {
            log.error("Error al invocar función PL/pgSQL para tienda {}: {}", storeId, e.getMessage());
            throw new RuntimeException("Error calculando total de ventas por tienda", e);
        }
    }
}