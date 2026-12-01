package com.vmacgar473.aad.service;

import com.vmacgar473.aad.model.Store;
import com.vmacgar473.aad.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio de lógica de negocio para la gestión de tiendas AadTex.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StoreService {

    private final StoreRepository storeRepository;

    public Store createStore(Store store) {
        log.info("Registrando nueva tienda con código: {}", store.code());
        return storeRepository.create(store);
    }

    public Store getStoreById(Integer id) {
        return storeRepository.findById(id);
    }

    public List<Store> getAllStores() {
        return storeRepository.findAll();
    }

    public boolean updateStore(Store store) {
        log.info("Actualizando datos de la tienda ID: {}", store.id());
        return storeRepository.update(store);
    }

    public boolean deleteStore(Integer id) {
        log.info("Eliminando tienda ID: {}", id);
        return storeRepository.delete(id);
    }
}