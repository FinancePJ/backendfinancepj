package com.cnpjmanager.expense.controller;

import com.cnpjmanager.expense.dto.ComparativoFinanceiroResponse;
import com.cnpjmanager.expense.dto.DespesaRequest;
import com.cnpjmanager.expense.dto.DespesaResponse;
import com.cnpjmanager.expense.dto.ResumoDespesaResponse;
import com.cnpjmanager.expense.service.DespesaService;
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
 * Controller de despesas.
 */
@RestController
@RequestMapping("/api/cnpjs/{cnpjId}/despesas")
public class DespesaController {

    private final DespesaService despesaService;
    private final SecurityUtils securityUtils;

    public DespesaController(DespesaService despesaService, SecurityUtils securityUtils) {
        this.despesaService = despesaService;
        this.securityUtils = securityUtils;
    }

    /**
     * POST /api/cnpjs/{cnpjId}/despesas
     * Cria uma nova despesa.
     */
    @PostMapping
    public ResponseEntity<DespesaResponse> criar(
            @PathVariable Long cnpjId,
            @Valid @RequestBody DespesaRequest request) {
        DespesaResponse response = despesaService.criar(securityUtils.getCurrentUser(), cnpjId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/cnpjs/{cnpjId}/despesas
     * Lista todas as despesas de um CNPJ (paginado).
     */
    @GetMapping
    public ResponseEntity<Page<DespesaResponse>> listar(
            @PathVariable Long cnpjId,
            @PageableDefault(size = 10, sort = "data") Pageable pageable) {
        Page<DespesaResponse> response = despesaService.listar(securityUtils.getCurrentUser(), cnpjId, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/cnpjs/{cnpjId}/despesas/periodo
     * Lista despesas por período.
     */
    @GetMapping("/periodo")
    public ResponseEntity<List<DespesaResponse>> listarPorPeriodo(
            @PathVariable Long cnpjId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        List<DespesaResponse> response = despesaService.listarPorPeriodo(
                securityUtils.getCurrentUser(), cnpjId, inicio, fim);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/cnpjs/{cnpjId}/despesas/resumo
     * Retorna o resumo de despesas do mês/ano.
     */
    @GetMapping("/resumo")
    public ResponseEntity<ResumoDespesaResponse> getResumo(
            @PathVariable Long cnpjId,
            @RequestParam int ano,
            @RequestParam int mes) {
        ResumoDespesaResponse response = despesaService.getResumo(
                securityUtils.getCurrentUser(), cnpjId, ano, mes);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/cnpjs/{cnpjId}/despesas/comparativo
     * Retorna o comparativo entre receitas e despesas.
     */
    @GetMapping("/comparativo")
    public ResponseEntity<ComparativoFinanceiroResponse> getComparativo(
            @PathVariable Long cnpjId,
            @RequestParam int ano,
            @RequestParam int mes) {
        ComparativoFinanceiroResponse response = despesaService.getComparativo(
                securityUtils.getCurrentUser(), cnpjId, ano, mes);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/cnpjs/{cnpjId}/despesas/{despesaId}
     * Busca uma despesa por ID.
     */
    @GetMapping("/{despesaId}")
    public ResponseEntity<DespesaResponse> buscarPorId(
            @PathVariable Long cnpjId,
            @PathVariable Long despesaId) {
        DespesaResponse response = despesaService.buscarPorId(
                securityUtils.getCurrentUser(), cnpjId, despesaId);
        return ResponseEntity.ok(response);
    }

    /**
     * PUT /api/cnpjs/{cnpjId}/despesas/{despesaId}
     * Atualiza uma despesa.
     */
    @PutMapping("/{despesaId}")
    public ResponseEntity<DespesaResponse> atualizar(
            @PathVariable Long cnpjId,
            @PathVariable Long despesaId,
            @Valid @RequestBody DespesaRequest request) {
        DespesaResponse response = despesaService.atualizar(
                securityUtils.getCurrentUser(), cnpjId, despesaId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * DELETE /api/cnpjs/{cnpjId}/despesas/{despesaId}
     * Exclui uma despesa (soft delete).
     */
    @DeleteMapping("/{despesaId}")
    public ResponseEntity<Map<String, String>> excluir(
            @PathVariable Long cnpjId,
            @PathVariable Long despesaId) {
        despesaService.excluir(securityUtils.getCurrentUser(), cnpjId, despesaId);
        return ResponseEntity.ok(Map.of("message", "Despesa excluída com sucesso"));
    }
}
