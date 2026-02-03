package com.cnpjmanager.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Configuração de CORS com origens configuráveis via variável de ambiente.
 * 
 * Configure a variável CORS_ALLOWED_ORIGINS com as URLs separadas por vírgula.
 * Exemplo: CORS_ALLOWED_ORIGINS=http://localhost:3000,https://meusite.com,https://app.meusite.com
 */
@Configuration
public class CorsConfig {

    @Value("${cors.allowed-origins:*}")
    private String allowedOrigins;

    @Value("${cors.allowed-methods:GET,POST,PUT,DELETE,PATCH,OPTIONS}")
    private String allowedMethods;

    @Value("${cors.allowed-headers:*}")
    private String allowedHeaders;

    @Value("${cors.exposed-headers:Authorization,Content-Disposition}")
    private String exposedHeaders;

    @Value("${cors.allow-credentials:true}")
    private boolean allowCredentials;

    @Value("${cors.max-age:3600}")
    private long maxAge;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Configura origens permitidas
        if ("*".equals(allowedOrigins)) {
            configuration.setAllowedOriginPatterns(List.of("*"));
        } else {
            List<String> origins = Arrays.asList(allowedOrigins.split(","));
            configuration.setAllowedOrigins(origins.stream().map(String::trim).toList());
        }

        // Configura métodos permitidos
        configuration.setAllowedMethods(
                Arrays.asList(allowedMethods.split(",")).stream().map(String::trim).toList()
        );

        // Configura headers permitidos
        if ("*".equals(allowedHeaders)) {
            configuration.setAllowedHeaders(List.of("*"));
        } else {
            configuration.setAllowedHeaders(
                    Arrays.asList(allowedHeaders.split(",")).stream().map(String::trim).toList()
            );
        }

        // Configura headers expostos
        configuration.setExposedHeaders(
                Arrays.asList(exposedHeaders.split(",")).stream().map(String::trim).toList()
        );

        // Permite credentials (cookies, authorization headers)
        configuration.setAllowCredentials(allowCredentials);

        // Tempo de cache do preflight
        configuration.setMaxAge(maxAge);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
