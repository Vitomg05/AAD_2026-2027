package com.vmacgar473.aad.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Componente que mapea automáticamente las propiedades definidas bajo el prefijo
 * 'aadtex.datasource' en el archivo application.yaml.
 */
@Data
@Component
@ConfigurationProperties(prefix = "aadtex.datasource")
public class DatabaseProperties {

    private String url;
    private String username;
    private String password;
    private String driverClassName;
}