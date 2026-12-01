package com.vmacgar473.aad.repository;

import com.vmacgar473.aad.config.PostgresqlDriver;
import com.vmacgar473.aad.model.Store;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio JDBC para la gestión de la tabla 'tienda'.
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class StoreRepository implements CrudRepository<Store, Integer> {

    private final PostgresqlDriver driver;

    @Override
    public Store create(Store store) {
        String sql = "INSERT INTO tienda (codigo, nombre, pais, region) VALUES (?, ?, ?, ?)";
        try (Connection conn = driver.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, store.code());
            ps.setString(2, store.name());
            ps.setString(3, store.country());
            ps.setString(4, store.region());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return new Store(rs.getInt(1), store.code(), store.name(), store.country(), store.region());
                }
            }
            return store;
        } catch (SQLException e) {
            log.error("Error al crear tienda con código {}: {}", store.code(), e.getMessage());
            throw new RuntimeException("Error al crear tienda", e);
        }
    }

    @Override
    public Store findById(Integer id) {
        String sql = "SELECT id_tienda, codigo, nombre, pais, region FROM tienda WHERE id_tienda = ?";
        try (Connection conn = driver.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? EntityMapper.mapStore(rs) : null;
            }
        } catch (SQLException e) {
            log.error("Error al buscar tienda por ID {}: {}", id, e.getMessage());
            throw new RuntimeException("Error al buscar tienda", e);
        }
    }

    @Override
    public List<Store> findAll() {
        String sql = "SELECT id_tienda, codigo, nombre, pais, region FROM tienda ORDER BY id_tienda";
        List<Store> stores = new ArrayList<>();
        try (Connection conn = driver.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                stores.add(EntityMapper.mapStore(rs));
            }
            return stores;
        } catch (SQLException e) {
            log.error("Error al listar tiendas: {}", e.getMessage());
            throw new RuntimeException("Error al listar tiendas", e);
        }
    }

    @Override
    public boolean update(Store store) {
        String sql = "UPDATE tienda SET codigo = ?, nombre = ?, pais = ?, region = ? WHERE id_tienda = ?";
        try (Connection conn = driver.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, store.code());
            ps.setString(2, store.name());
            ps.setString(3, store.country());
            ps.setString(4, store.region());
            ps.setInt(5, store.id());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Error al actualizar tienda ID {}: {}", store.id(), e.getMessage());
            throw new RuntimeException("Error al actualizar tienda", e);
        }
    }

    @Override
    public boolean delete(Integer id) {
        String sql = "DELETE FROM tienda WHERE id_tienda = ?";
        try (Connection conn = driver.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Error al eliminar tienda ID {}: {}", id, e.getMessage());
            throw new RuntimeException("Error al eliminar tienda", e);
        }
    }
}