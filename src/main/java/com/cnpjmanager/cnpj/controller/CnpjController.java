package com.cnpjmanager.cnpj.controller;

import com.cnpjmanager.cnpj.dto.CnpjRequest;
import com.cnpjmanager.cnpj.dto.CnpjResponse;
import com.cnpjmanager.cnpj.dto.SaudeCnpjResponse;
import com.cnpjmanager.cnpj.service.CnpjService;
import com.cnpjmanager.cnpj.service.SaudeCnpjService;
import com.cnpjmanager.security.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller de CNPJs.
 */
@RestController
@RequestMapping("/api/cnpjs")
public class CnpjController {

    private final CnpjService cnpjService;
    private final SaudeCnpjService saudeCnpjService;
    private final SecurityUtils securityUtils;

    public CnpjController(CnpjService cnpjService,
                          SaudeCnpjService saudeCnpjService,
                          SecurityUtils securityUtils) {
        this.cnpjService = cnpjService;
        this.saudeCnpjService = saudeCnpjService;
        this.securityUtils = securityUtils;
    }

    /**
     * POST /api/cnpjs
     * Cria um novo CNPJ.
     */
    @PostMapping
    public ResponseEntity<CnpjResponse> criar(@Valid @RequestBody CnpjRequest request) {
        CnpjResponse response = cnpjService.criar(securityUtils.getCurrentUser(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/cnpjs
     * Lista todos os CNPJs do usuário (paginado).
     */
    @GetMapping
    public ResponseEntity<Page<CnpjResponse>> listar(
            @PageableDefault(size = 10) Pageable pageable) {
        Page<CnpjResponse> response = cnpjService.listar(securityUtils.getCurrentUser(), pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/cnpjs/all
     * Lista todos os CNPJs do usuário (sem paginação).
     */
    @GetMapping("/all")
    public ResponseEntity<List<CnpjResponse>> listarTodos() {
        List<CnpjResponse> response = cnpjService.listarTodos(securityUtils.getCurrentUser());
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/cnpjs/{id}
     * Busca um CNPJ por ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<CnpjResponse> buscarPorId(@PathVariable Long id) {
        CnpjResponse response = cnpjService.buscarPorId(securityUtils.getCurrentUser(), id);
        return ResponseEntity.ok(response);
    }

    /**
     * PUT /api/cnpjs/{id}
     * Atualiza um CNPJ.
     */
    @PutMapping("/{id}")
    public ResponseEntity<CnpjResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody CnpjRequest request) {
        CnpjResponse response = cnpjService.atualizar(securityUtils.getCurrentUser(), id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * DELETE /api/cnpjs/{id}
     * Exclui um CNPJ (soft delete).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> excluir(@PathVariable Long id) {
        cnpjService.excluir(securityUtils.getCurrentUser(), id);
        return ResponseEntity.ok(Map.of("message", "CNPJ excluído com sucesso"));
    }

    /**
     * GET /api/cnpjs/{id}/saude
     * Retorna o score de saúde do CNPJ.
     */
    @GetMapping("/{id}/saude")
    public ResponseEntity<SaudeCnpjResponse> getSaude(@PathVariable Long id) {
        SaudeCnpjResponse response = saudeCnpjService.calcularSaude(securityUtils.getCurrentUser(), id);
        return ResponseEntity.ok(response);
    }
}
