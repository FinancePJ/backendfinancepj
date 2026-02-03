package com.cnpjmanager.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/**
 * Configuração de impostos carregada do application.yml.
 * Permite configurar valores de DAS, limites e alíquotas.
 */
@Configuration
@ConfigurationProperties(prefix = "tax")
@Getter
@Setter
public class TaxConfig {

    private MeiConfig mei = new MeiConfig();
    private SimplesConfig simples = new SimplesConfig();

    @Getter
    @Setter
    public static class MeiConfig {
        private BigDecimal dasFixo = new BigDecimal("71.60");
        private BigDecimal limiteAnual = new BigDecimal("81000.00");
    }

    @Getter
    @Setter
    public static class SimplesConfig {
        private BigDecimal limiteAnual = new BigDecimal("4800000.00");
        private BigDecimal aliquotaBase = new BigDecimal("0.06");
    }
}
