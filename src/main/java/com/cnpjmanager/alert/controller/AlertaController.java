package com.cnpjmanager.alert.controller;

import com.cnpjmanager.alert.dto.AlertaResponse;
import com.cnpjmanager.alert.service.AlertaService;
import com.cnpjmanager.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller de alertas.
 */
@RestController
@RequestMapping("/api/cnpjs/{cnpjId}/alertas")
public class AlertaController {

    private final AlertaService alertaService;
    private final SecurityUtils securityUtils;

    public AlertaController(AlertaService alertaService, SecurityUtils securityUtils) {
        this.alertaService = alertaService;
        this.securityUtils = securityUtils;
    }

    /**
     * GET /api/cnpjs/{cnpjId}/alertas
     * Lista todos os alertas de um CNPJ (paginado).
     */
    @GetMapping
    public ResponseEntity<Page<AlertaResponse>> listar(
            @PathVariable Long cnpjId,
            @PageableDefault(size = 10) Pageable pageable) {
        Page<AlertaResponse> response = alertaService.listar(
                securityUtils.getCurrentUser(), cnpjId, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/cnpjs/{cnpjId}/alertas/nao-lidos
     * Lista alertas não lidos de um CNPJ.
     */
    @GetMapping("/nao-lidos")
    public ResponseEntity<List<AlertaResponse>> listarNaoLidos(@PathVariable Long cnpjId) {
        List<AlertaResponse> response = alertaService.listarNaoLidos(
                securityUtils.getCurrentUser(), cnpjId);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/cnpjs/{cnpjId}/alertas/count
     * Retorna a quantidade de alertas não lidos.
     */
    @GetMapping("/count")
    public ResponseEntity<Map<String, Integer>> contarNaoLidos(@PathVariable Long cnpjId) {
        int count = alertaService.contarNaoLidos(securityUtils.getCurrentUser(), cnpjId);
        return ResponseEntity.ok(Map.of("naoLidos", count));
    }

    /**
     * PUT /api/cnpjs/{cnpjId}/alertas/{alertaId}/lido
     * Marca um alerta como lido.
     */
    @PutMapping("/{alertaId}/lido")
    public ResponseEntity<AlertaResponse> marcarComoLido(
            @PathVariable Long cnpjId,
            @PathVariable Long alertaId) {
        AlertaResponse response = alertaService.marcarComoLido(
                securityUtils.getCurrentUser(), cnpjId, alertaId);
        return ResponseEntity.ok(response);
    }

    /**
     * PUT /api/cnpjs/{cnpjId}/alertas/marcar-todos-lidos
     * Marca todos os alertas como lidos.
     */
    @PutMapping("/marcar-todos-lidos")
    public ResponseEntity<Map<String, String>> marcarTodosComoLidos(@PathVariable Long cnpjId) {
        alertaService.marcarTodosComoLidos(securityUtils.getCurrentUser(), cnpjId);
        return ResponseEntity.ok(Map.of("message", "Todos os alertas foram marcados como lidos"));
    }
}
