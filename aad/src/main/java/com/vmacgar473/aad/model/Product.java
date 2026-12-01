package com.vmacgar473.aad.model;

import lombok.Builder;

import java.math.BigDecimal;

/**
 * Entidad inmutable que representa un artículo del catálogo de AadTex.
 */
@Builder
public record Product(
        Integer id,
        String sku,
        String name,
        BigDecimal price
) {
}
