package com.vmacgar473.aad.model;

import lombok.Builder;

/**
 * Entidad inmutable que representa una tienda física de AadTex.
 */
@Builder
public record Store(
        Integer id,
        String code,
        String name,
        String country,
        String region
) {
}
