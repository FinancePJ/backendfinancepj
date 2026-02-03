package com.cnpjmanager.invoice.controller;

import com.cnpjmanager.domain.enums.TipoNotaFiscal;
import com.cnpjmanager.invoice.dto.NotaFiscalRequest;
import com.cnpjmanager.invoice.dto.NotaFiscalResponse;
import com.cnpjmanager.invoice.service.NotaFiscalService;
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
 * Controller de notas fiscais.
 */
@RestController
@RequestMapping("/api/cnpjs/{cnpjId}/notas-fiscais")
public class NotaFiscalController {

    private final NotaFiscalService notaFiscalService;
    private final SecurityUtils securityUtils;

    public NotaFiscalController(NotaFiscalService notaFiscalService, SecurityUtils securityUtils) {
        this.notaFiscalService = notaFiscalService;
        this.securityUtils = securityUtils;
    }

    /**
     * POST /api/cnpjs/{cnpjId}/notas-fiscais
     * Cria uma nova nota fiscal.
     */
    @PostMapping
    public ResponseEntity<NotaFiscalResponse> criar(
            @PathVariable Long cnpjId,
            @Valid @RequestBody NotaFiscalRequest request) {
        NotaFiscalResponse response = notaFiscalService.criar(
                securityUtils.getCurrentUser(), cnpjId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/cnpjs/{cnpjId}/notas-fiscais
     * Lista todas as notas fiscais de um CNPJ (paginado).
     */
    @GetMapping
    public ResponseEntity<Page<NotaFiscalResponse>> listar(
            @PathVariable Long cnpjId,
            @PageableDefault(size = 10, sort = "dataEmissao") Pageable pageable) {
        Page<NotaFiscalResponse> response = notaFiscalService.listar(
                securityUtils.getCurrentUser(), cnpjId, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/cnpjs/{cnpjId}/notas-fiscais/periodo
     * Lista notas fiscais por período.
     */
    @GetMapping("/periodo")
    public ResponseEntity<List<NotaFiscalResponse>> listarPorPeriodo(
            @PathVariable Long cnpjId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        List<NotaFiscalResponse> response = notaFiscalService.listarPorPeriodo(
                securityUtils.getCurrentUser(), cnpjId, inicio, fim);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/cnpjs/{cnpjId}/notas-fiscais/tipo/{tipo}
     * Lista notas fiscais por tipo.
     */
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<Page<NotaFiscalResponse>> listarPorTipo(
            @PathVariable Long cnpjId,
            @PathVariable TipoNotaFiscal tipo,
            @PageableDefault(size = 10) Pageable pageable) {
        Page<NotaFiscalResponse> response = notaFiscalService.listarPorTipo(
                securityUtils.getCurrentUser(), cnpjId, tipo, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/cnpjs/{cnpjId}/notas-fiscais/{notaFiscalId}
     * Busca uma nota fiscal por ID.
     */
    @GetMapping("/{notaFiscalId}")
    public ResponseEntity<NotaFiscalResponse> buscarPorId(
            @PathVariable Long cnpjId,
            @PathVariable Long notaFiscalId) {
        NotaFiscalResponse response = notaFiscalService.buscarPorId(
                securityUtils.getCurrentUser(), cnpjId, notaFiscalId);
        return ResponseEntity.ok(response);
    }

    /**
     * PUT /api/cnpjs/{cnpjId}/notas-fiscais/{notaFiscalId}
     * Atualiza uma nota fiscal.
     */
    @PutMapping("/{notaFiscalId}")
    public ResponseEntity<NotaFiscalResponse> atualizar(
            @PathVariable Long cnpjId,
            @PathVariable Long notaFiscalId,
            @Valid @RequestBody NotaFiscalRequest request) {
        NotaFiscalResponse response = notaFiscalService.atualizar(
                securityUtils.getCurrentUser(), cnpjId, notaFiscalId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * DELETE /api/cnpjs/{cnpjId}/notas-fiscais/{notaFiscalId}
     * Exclui uma nota fiscal (soft delete).
     */
    @DeleteMapping("/{notaFiscalId}")
    public ResponseEntity<Map<String, String>> excluir(
            @PathVariable Long cnpjId,
            @PathVariable Long notaFiscalId) {
        notaFiscalService.excluir(securityUtils.getCurrentUser(), cnpjId, notaFiscalId);
        return ResponseEntity.ok(Map.of("message", "Nota fiscal excluída com sucesso"));
    }
}
