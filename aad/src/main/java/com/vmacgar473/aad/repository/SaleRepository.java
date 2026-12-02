package com.vmacgar473.aad.repository;

import com.vmacgar473.aad.model.Sale;
import com.vmacgar473.aad.model.SaleDetail;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Repositorio Spring JDBC para ventas, detalles y función PL/pgSQL.
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class SaleRepository implements CrudRepository<Sale, Integer> {

    private final JdbcTemplate jdbcTemplate;
    private SimpleJdbcCall calculateTotalCall;

    /**
     * Inicializa el invocador de la función PL/pgSQL tras la inyección de JdbcTemplate.
     */
    @PostConstruct
    void init() {
        this.calculateTotalCall = new SimpleJdbcCall(jdbcTemplate)
                .withFunctionName("calcular_total_ventas_tienda");
    }

    @Override
    public Sale create(Sale sale) {
        String sql = "INSERT INTO venta (id_tienda, total) VALUES (?, ?) RETURNING id_venta";
        Integer generatedId = jdbcTemplate.queryForObject(sql, Integer.class, sale.storeId(), sale.total());
        log.debug("Cabecera de venta creada con ID {}", generatedId);
        return Sale.builder()
                .id(generatedId)
                .storeId(sale.storeId())
                .saleDate(sale.saleDate())
                .total(sale.total())
                .build();
    }

    /**
     * Alias semántico utilizado por la capa de servicios para crear la cabecera.
     */
    public Sale createHeader(Sale sale) {
        return create(sale);
    }

    /**
     * Inserta una línea individual en la tabla detalle_venta.
     */
    public void createDetail(Integer saleId, SaleDetail detail) {
        String sql = "INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, saleId, detail.productId(), detail.quantity(), detail.unitPrice());
    }

    /**
     * Inserta múltiples líneas de detalle en lote mediante batchUpdate.
     */
    public void createDetailsBatch(Integer saleId, List<SaleDetail> details) {
        String sql = "INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario) VALUES (?, ?, ?, ?)";
        jdbcTemplate.batchUpdate(sql, details, details.size(), (ps, d) -> {
            ps.setInt(1, saleId);
            ps.setInt(2, d.productId());
            ps.setInt(3, d.quantity());
            ps.setBigDecimal(4, d.unitPrice());
        });
    }

    @Override
    public Sale findById(Integer id) {
        String sql = "SELECT id_venta, id_tienda, fecha_venta, total FROM venta WHERE id_venta = ?";
        List<Sale> results = jdbcTemplate.query(sql, EntityMapper.SALE_ROW_MAPPER, id);
        return results.stream().findFirst().orElse(null);
    }

    @Override
    public List<Sale> findAll() {
        String sql = "SELECT id_venta, id_tienda, fecha_venta, total FROM venta ORDER BY id_venta";
        return jdbcTemplate.query(sql, EntityMapper.SALE_ROW_MAPPER);
    }

    @Override
    public boolean update(Sale sale) {
        String sql = "UPDATE venta SET id_tienda = ?, total = ? WHERE id_venta = ?";
        return jdbcTemplate.update(sql, sale.storeId(), sale.total(), sale.id()) > 0;
    }

    @Override
    public boolean delete(Integer id) {
        String sql = "DELETE FROM venta WHERE id_venta = ?";
        return jdbcTemplate.update(sql, id) > 0;
    }

    /**
     * Invoca la función PL/pgSQL 'calcular_total_ventas_tienda' mediante SimpleJdbcCall.
     */
    public BigDecimal calculateTotalSalesByStore(Integer storeId) {
        BigDecimal total = calculateTotalCall.executeFunction(BigDecimal.class, storeId);
        return total != null ? total : BigDecimal.ZERO;
    }
}