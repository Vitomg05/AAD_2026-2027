package com.vmacgar473.aad.repository;

import com.vmacgar473.aad.model.Store;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio Spring JDBC para la gestión de la tabla 'tienda'.
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class StoreRepository implements CrudRepository<Store, Integer> {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public Store create(Store store) {
        // RETURNING devuelve la PK autogenerada directamente en PostgreSQL
        String sql = "INSERT INTO tienda (codigo, nombre, pais, region) VALUES (?, ?, ?, ?) RETURNING id_tienda";
        Integer generatedId = jdbcTemplate.queryForObject(sql, Integer.class,
                store.code(), store.name(), store.country(), store.region());
        log.debug("Tienda creada con ID {}", generatedId);
        return Store.builder()
                .id(generatedId)
                .code(store.code())
                .name(store.name())
                .country(store.country())
                .region(store.region())
                .build();
    }

    @Override
    public Store findById(Integer id) {
        String sql = "SELECT id_tienda, codigo, nombre, pais, region FROM tienda WHERE id_tienda = ?";
        // Usamos query() en vez de queryForObject() para devolver null si no existe, sin lanzar excepción
        List<Store> results = jdbcTemplate.query(sql, EntityMapper.STORE_ROW_MAPPER, id);
        return results.stream().findFirst().orElse(null);
    }

    @Override
    public List<Store> findAll() {
        String sql = "SELECT id_tienda, codigo, nombre, pais, region FROM tienda ORDER BY id_tienda";
        return jdbcTemplate.query(sql, EntityMapper.STORE_ROW_MAPPER);
    }

    @Override
    public boolean update(Store store) {
        String sql = "UPDATE tienda SET codigo = ?, nombre = ?, pais = ?, region = ? WHERE id_tienda = ?";
        int rows = jdbcTemplate.update(sql, store.code(), store.name(), store.country(), store.region(), store.id());
        return rows > 0;
    }

    @Override
    public boolean delete(Integer id) {
        String sql = "DELETE FROM tienda WHERE id_tienda = ?";
        return jdbcTemplate.update(sql, id) > 0;
    }
}