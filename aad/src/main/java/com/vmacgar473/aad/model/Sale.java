package com.vmacgar473.aad.model;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad inmutable que representa la cabecera de una operación de venta.
 */
@Builder
public record Sale(
        Integer id,
        Integer storeId,
        LocalDateTime saleDate,
        BigDecimal total
) {
}
