package com.cnpjmanager.client.controller;

import com.cnpjmanager.client.dto.ClienteRequest;
import com.cnpjmanager.client.dto.ClienteResponse;
import com.cnpjmanager.client.service.ClienteService;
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
 * Controller de clientes.
 */
@RestController
@RequestMapping("/api/cnpjs/{cnpjId}/clientes")
public class ClienteController {

    private final ClienteService clienteService;
    private final SecurityUtils securityUtils;

    public ClienteController(ClienteService clienteService, SecurityUtils securityUtils) {
        this.clienteService = clienteService;
        this.securityUtils = securityUtils;
    }

    /**
     * POST /api/cnpjs/{cnpjId}/clientes
     * Cria um novo cliente.
     */
    @PostMapping
    public ResponseEntity<ClienteResponse> criar(
            @PathVariable Long cnpjId,
            @Valid @RequestBody ClienteRequest request) {
        ClienteResponse response = clienteService.criar(securityUtils.getCurrentUser(), cnpjId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/cnpjs/{cnpjId}/clientes
     * Lista todos os clientes de um CNPJ (paginado).
     */
    @GetMapping
    public ResponseEntity<Page<ClienteResponse>> listar(
            @PathVariable Long cnpjId,
            @PageableDefault(size = 10) Pageable pageable) {
        Page<ClienteResponse> response = clienteService.listar(securityUtils.getCurrentUser(), cnpjId, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/cnpjs/{cnpjId}/clientes/all
     * Lista todos os clientes de um CNPJ (sem paginação).
     */
    @GetMapping("/all")
    public ResponseEntity<List<ClienteResponse>> listarTodos(@PathVariable Long cnpjId) {
        List<ClienteResponse> response = clienteService.listarTodos(securityUtils.getCurrentUser(), cnpjId);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/cnpjs/{cnpjId}/clientes/{clienteId}
     * Busca um cliente por ID.
     */
    @GetMapping("/{clienteId}")
    public ResponseEntity<ClienteResponse> buscarPorId(
            @PathVariable Long cnpjId,
            @PathVariable Long clienteId) {
        ClienteResponse response = clienteService.buscarPorId(securityUtils.getCurrentUser(), cnpjId, clienteId);
        return ResponseEntity.ok(response);
    }

    /**
     * PUT /api/cnpjs/{cnpjId}/clientes/{clienteId}
     * Atualiza um cliente.
     */
    @PutMapping("/{clienteId}")
    public ResponseEntity<ClienteResponse> atualizar(
            @PathVariable Long cnpjId,
            @PathVariable Long clienteId,
            @Valid @RequestBody ClienteRequest request) {
        ClienteResponse response = clienteService.atualizar(
                securityUtils.getCurrentUser(), cnpjId, clienteId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * DELETE /api/cnpjs/{cnpjId}/clientes/{clienteId}
     * Exclui um cliente (soft delete).
     */
    @DeleteMapping("/{clienteId}")
    public ResponseEntity<Map<String, String>> excluir(
            @PathVariable Long cnpjId,
            @PathVariable Long clienteId) {
        clienteService.excluir(securityUtils.getCurrentUser(), cnpjId, clienteId);
        return ResponseEntity.ok(Map.of("message", "Cliente excluído com sucesso"));
    }
}
