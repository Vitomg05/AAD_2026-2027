package com.vmacgar473.aad.repository;

import java.util.List;

/**
 * Interfaz genérica que define las operaciones CRUD estándar sobre JDBC.
 */
public interface CrudRepository<T, ID> {

    T create(T entity);

    T findById(ID id);

    List<T> findAll();

    boolean update(T entity);

    boolean delete(ID id);
}