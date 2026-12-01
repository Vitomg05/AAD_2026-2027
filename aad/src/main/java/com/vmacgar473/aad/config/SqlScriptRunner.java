package com.vmacgar473.aad.config;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;

/**
 * Utilidad encargada de leer y ejecutar scripts SQL ubicados en src/main/resources.
 */
@Component
public class SqlScriptRunner {

    /**
     * Lee el contenido completo de un archivo SQL del classpath y lo ejecuta.
     *
     * @param conn       Conexión JDBC activa donde ejecutar el script.
     * @param scriptPath Ruta relativa dentro de resources (ej. "sql/ddl/01_schema.sql").
     */
    public void runScript(Connection conn, String scriptPath) {
        try {
            ClassPathResource resource = new ClassPathResource(scriptPath);
            // Leemos todo el archivo como una única cadena de texto en UTF-8
            String sqlContent = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

            // Usamos Statement estándar porque ejecutamos bloques DDL (CREATE TABLE / FUNCTION)
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(sqlContent);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error ejecutando el script SQL: " + scriptPath, e);
        }
    }
}