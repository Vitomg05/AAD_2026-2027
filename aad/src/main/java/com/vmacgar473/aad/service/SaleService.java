package com.vmacgar473.aad.service;

import com.vmacgar473.aad.config.PostgresqlDriver;
import com.vmacgar473.aad.model.Sale;
import com.vmacgar473.aad.model.SaleDetail;
import com.vmacgar473.aad.repository.SaleRepository;
import com.vmacgar473.aad.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * Servicio coordinador de ventas que garantiza la atomicidad transaccional (ACID).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SaleService {

    private final PostgresqlDriver driver;
    private final SaleRepository saleRepository;
    private final StoreRepository storeRepository;


    public Sale processSale(Integer storeId, List<SaleDetail> details) {
        // 1. Validar que la tienda existe ANTES de iniciar la transacción
        if (storeRepository.findById(storeId) == null) {
            throw new IllegalArgumentException("La tienda con ID " + storeId + " no existe.");
        }

        try {
            // 2. Iniciar transacción manual (setAutoCommit = false)
            driver.beginTransaction();

            // 3. Calcular el importe total de la venta
            BigDecimal total = calculateTotal(details);

            // 4. Persistir cabecera y líneas de detalle en lote
            Sale header = Sale.builder().storeId(storeId).total(total).build();
            Sale createdSale = saleRepository.createHeader(header);
            saleRepository.createDetailsBatch(createdSale.id(), details);

            // 5. Confirmar transacción si todas las operaciones tuvieron éxito
            driver.commit();
            log.info("Venta ID {} procesada y confirmada (COMMIT). Total: {}", createdSale.id(), total);
            return createdSale;

        } catch (Exception e) {
            // 6. Ante cualquier fallo de integridad o SQL, deshacer toda la operación
            log.warn("Fallo procesando venta para tienda {}. Ejecutando ROLLBACK: {}", storeId, e.getMessage());
            driver.rollback();
            throw new RuntimeException("Error transaccional al procesar la venta", e);
        }
    }

    public BigDecimal getTotalSalesByStore(Integer storeId) {
        return saleRepository.calculateTotalSalesByStore(storeId);
    }

    private BigDecimal calculateTotal(List<SaleDetail> details) {
        return details.stream()
                .map(d -> d.unitPrice().multiply(BigDecimal.valueOf(d.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}