package com.cnpjmanager.tax.controller;

import com.cnpjmanager.security.SecurityUtils;
import com.cnpjmanager.tax.dto.SimulacaoImpostoRequest;
import com.cnpjmanager.tax.dto.SimulacaoImpostoResponse;
import com.cnpjmanager.tax.service.TaxService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller do simulador de impostos.
 */
@RestController
@RequestMapping("/api/cnpjs/{cnpjId}/impostos")
public class TaxController {

    private final TaxService taxService;
    private final SecurityUtils securityUtils;

    public TaxController(TaxService taxService, SecurityUtils securityUtils) {
        this.taxService = taxService;
        this.securityUtils = securityUtils;
    }

    /**
     * POST /api/cnpjs/{cnpjId}/impostos/simular
     * Realiza simulação de impostos para um CNPJ.
     */
    @PostMapping("/simular")
    public ResponseEntity<SimulacaoImpostoResponse> simular(
            @PathVariable Long cnpjId,
            @Valid @RequestBody SimulacaoImpostoRequest request) {
        SimulacaoImpostoResponse response = taxService.simular(
                securityUtils.getCurrentUser(), cnpjId, request);
        return ResponseEntity.ok(response);
    }
}
