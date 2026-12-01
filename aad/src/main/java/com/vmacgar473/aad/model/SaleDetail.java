package com.vmacgar473.aad.model;

import lombok.Builder;

import java.math.BigDecimal;

/**
 * Entidad inmutable que representa una línea de detalle asociada a una venta.
 */
@Builder
public record SaleDetail(
        Integer saleId,
        Integer productId,
        Integer quantity,
        BigDecimal unitPrice
) {
}
