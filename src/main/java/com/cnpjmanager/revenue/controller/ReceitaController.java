package com.cnpjmanager.revenue.controller;

import com.cnpjmanager.revenue.dto.ReceitaRequest;
import com.cnpjmanager.revenue.dto.ReceitaResponse;
import com.cnpjmanager.revenue.dto.ResumoReceitaResponse;
import com.cnpjmanager.revenue.service.ReceitaService;
import com.cnpjmanager.security.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Controller de receitas.
 */
@RestController
@RequestMapping("/api/cnpjs/{cnpjId}/receitas")
public class ReceitaController {

    private final ReceitaService receitaService;
    private final SecurityUtils securityUtils;

    public ReceitaController(ReceitaService receitaService, SecurityUtils securityUtils) {
        this.receitaService = receitaService;
        this.securityUtils = securityUtils;
    }

    /**
     * POST /api/cnpjs/{cnpjId}/receitas
     * Cria uma nova receita.
     */
    @PostMapping
    public ResponseEntity<ReceitaResponse> criar(
            @PathVariable Long cnpjId,
            @Valid @RequestBody ReceitaRequest request) {
        ReceitaResponse response = receitaService.criar(securityUtils.getCurrentUser(), cnpjId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/cnpjs/{cnpjId}/receitas
     * Lista todas as receitas de um CNPJ (paginado).
     */
    @GetMapping
    public ResponseEntity<Page<ReceitaResponse>> listar(
            @PathVariable Long cnpjId,
            @PageableDefault(size = 10, sort = "data") Pageable pageable) {
        Page<ReceitaResponse> response = receitaService.listar(securityUtils.getCurrentUser(), cnpjId, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/cnpjs/{cnpjId}/receitas/periodo
     * Lista receitas por período.
     */
    @GetMapping("/periodo")
    public ResponseEntity<List<ReceitaResponse>> listarPorPeriodo(
            @PathVariable Long cnpjId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        List<ReceitaResponse> response = receitaService.listarPorPeriodo(
                securityUtils.getCurrentUser(), cnpjId, inicio, fim);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/cnpjs/{cnpjId}/receitas/resumo
     * Retorna o resumo de receitas do mês/ano.
     */
    @GetMapping("/resumo")
    public ResponseEntity<ResumoReceitaResponse> getResumo(
            @PathVariable Long cnpjId,
            @RequestParam int ano,
            @RequestParam int mes) {
        ResumoReceitaResponse response = receitaService.getResumo(
                securityUtils.getCurrentUser(), cnpjId, ano, mes);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/cnpjs/{cnpjId}/receitas/{receitaId}
     * Busca uma receita por ID.
     */
    @GetMapping("/{receitaId}")
    public ResponseEntity<ReceitaResponse> buscarPorId(
            @PathVariable Long cnpjId,
            @PathVariable Long receitaId) {
        ReceitaResponse response = receitaService.buscarPorId(
                securityUtils.getCurrentUser(), cnpjId, receitaId);
        return ResponseEntity.ok(response);
    }

    /**
     * PUT /api/cnpjs/{cnpjId}/receitas/{receitaId}
     * Atualiza uma receita.
     */
    @PutMapping("/{receitaId}")
    public ResponseEntity<ReceitaResponse> atualizar(
            @PathVariable Long cnpjId,
            @PathVariable Long receitaId,
            @Valid @RequestBody ReceitaRequest request) {
        ReceitaResponse response = receitaService.atualizar(
                securityUtils.getCurrentUser(), cnpjId, receitaId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * DELETE /api/cnpjs/{cnpjId}/receitas/{receitaId}
     * Exclui uma receita (soft delete).
     */
    @DeleteMapping("/{receitaId}")
    public ResponseEntity<Map<String, String>> excluir(
            @PathVariable Long cnpjId,
            @PathVariable Long receitaId) {
        receitaService.excluir(securityUtils.getCurrentUser(), cnpjId, receitaId);
        return ResponseEntity.ok(Map.of("message", "Receita excluída com sucesso"));
    }
}
