package com.cnpjmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal da aplicação CNPJ Manager.
 * Sistema de gerenciamento de CNPJs para MEIs e pequenas empresas.
 */
@SpringBootApplication
public class CnpjManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(CnpjManagerApplication.class, args);
    }
}
