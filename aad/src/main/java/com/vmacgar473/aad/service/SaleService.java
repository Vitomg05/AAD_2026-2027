package com.vmacgar473.aad.service;

import com.vmacgar473.aad.model.Sale;
import com.vmacgar473.aad.model.SaleDetail;
import com.vmacgar473.aad.repository.SaleRepository;
import com.vmacgar473.aad.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Servicio coordinador de ventas con gestión transaccional declarativa (ACID).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SaleService {

    private final SaleRepository saleRepository;
    private final StoreRepository storeRepository;

    /**
     * Procesa una venta completa (cabecera y líneas de detalle) de forma atómica.
     * Si falla cualquier operación, Spring ejecuta automáticamente un ROLLBACK.
     */
    @Transactional
    public Sale processSale(Integer storeId, List<SaleDetail> details) {
        // 1. Validar que la tienda existe
        if (storeRepository.findById(storeId) == null) {
            throw new IllegalArgumentException("La tienda con ID " + storeId + " no existe.");
        }

        // 2. Calcular el importe total de la venta
        BigDecimal total = calculateTotal(details);

        // 3. Persistir cabecera y líneas de detalle en lote dentro de la misma transacción
        Sale header = Sale.builder().storeId(storeId).total(total).build();
        Sale createdSale = saleRepository.createHeader(header);
        saleRepository.createDetailsBatch(createdSale.id(), details);

        // 4. Al finalizar sin excepciones, Spring confirma la transacción (COMMIT automático)
        log.info("Venta ID {} procesada correctamente. Total: {}", createdSale.id(), total);
        return createdSale;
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