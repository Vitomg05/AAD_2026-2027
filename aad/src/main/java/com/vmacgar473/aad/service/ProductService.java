package com.vmacgar473.aad.service;

import com.vmacgar473.aad.model.Product;
import com.vmacgar473.aad.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio de lógica de negocio para el catálogo de productos AadTex.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Product createProduct(Product product) {
        log.info("Registrando nuevo producto SKU: {}", product.sku());
        return productRepository.create(product);
    }

    public Product getProductById(Integer id) {
        return productRepository.findById(id);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public boolean updateProduct(Product product) {
        log.info("Actualizando producto ID: {}", product.id());
        return productRepository.update(product);
    }

    public boolean deleteProduct(Integer id) {
        log.info("Eliminando producto ID: {}", id);
        return productRepository.delete(id);
    }
}