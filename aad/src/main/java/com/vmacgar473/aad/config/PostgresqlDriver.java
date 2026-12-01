package com.vmacgar473.aad.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gestor manual de conexiones JDBC, inicialización de esquema y control transaccional ACID.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PostgresqlDriver {

    private final DatabaseProperties properties;
    private final SqlScriptRunner scriptRunner;

    // Almacena la conexión dedicada cuando hay una transacción manual activa en el hilo actual
    private final ThreadLocal<Connection> transactionConnection = new ThreadLocal<>();

    /**
     * Se ejecuta automáticamente al arrancar Spring Boot para crear tablas y funciones.
     */
    @PostConstruct
    public void initDatabase() {
        try (Connection conn = DriverManager.getConnection(
                properties.getUrl(), properties.getUsername(), properties.getPassword())) {
            scriptRunner.runScript(conn, "sql/ddl/01_schema.sql");
            scriptRunner.runScript(conn, "sql/ddl/02_procedures.sql");
            log.info("Esquema y funciones PL/pgSQL inicializados correctamente.");
        } catch (SQLException e) {
            log.error("Error inicializando la base de datos PostgreSQL", e);
            throw new RuntimeException("Error inicializando la base de datos PostgreSQL", e);
        }
    }

    /**
     * Devuelve la conexión transaccional si existe una abierta, o crea una nueva vía DriverManager.
     */
    public Connection getConnection() throws SQLException {
        Connection txConn = transactionConnection.get();
        if (txConn != null && !txConn.isClosed()) {
            return txConn;
        }
        return DriverManager.getConnection(
                properties.getUrl(), properties.getUsername(), properties.getPassword());
    }

    /**
     * Inicia una transacción manual desactivando el modo auto-commit.
     */
    public void beginTransaction() throws SQLException {
        Connection conn = DriverManager.getConnection(
                properties.getUrl(), properties.getUsername(), properties.getPassword());
        conn.setAutoCommit(false);
        transactionConnection.set(conn);
        log.debug("Transacción manual iniciada (autoCommit = false).");
    }

    /**
     * Confirma permanentemente los cambios de la transacción actual y cierra la conexión.
     */
    public void commit() throws SQLException {
        Connection conn = transactionConnection.get();
        if (conn != null) {
            try {
                conn.commit();
                log.debug("Transacción confirmada (COMMIT).");
            } finally {
                closeTransactionConnection(conn);
            }
        }
    }

    /**
     * Deshace todos los cambios de la transacción actual ante un fallo y cierra la conexión.
     */
    public void rollback() {
        Connection conn = transactionConnection.get();
        if (conn != null) {
            try {
                conn.rollback();
                log.warn("Transacción revertida (ROLLBACK).");
            } catch (SQLException e) {
                log.error("Error crítico al ejecutar rollback: {}", e.getMessage(), e);
            } finally {
                closeTransactionConnection(conn);
            }
        }
    }

    private void closeTransactionConnection(Connection conn) {
        try {
            conn.setAutoCommit(true);
            conn.close();
        } catch (SQLException e) {
            log.error("Error cerrando conexión transaccional: {}", e.getMessage(), e);
        } finally {
            transactionConnection.remove();
        }
    }
}