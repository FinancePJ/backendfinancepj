package com.cnpjmanager.client.service;

import com.cnpjmanager.client.dto.ClienteRequest;
import com.cnpjmanager.client.dto.ClienteResponse;
import com.cnpjmanager.client.entity.Cliente;
import com.cnpjmanager.client.repository.ClienteRepository;
import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.cnpj.service.CnpjService;
import com.cnpjmanager.domain.enums.TipoEvento;
import com.cnpjmanager.exception.DuplicateResourceException;
import com.cnpjmanager.exception.ResourceNotFoundException;
import com.cnpjmanager.timeline.service.TimelineService;
import com.cnpjmanager.user.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço de gestão de clientes.
 */
@Service
public class ClienteService {

    private static final Logger logger = LoggerFactory.getLogger(ClienteService.class);

    private final ClienteRepository clienteRepository;
    private final CnpjService cnpjService;
    private final TimelineService timelineService;

    public ClienteService(ClienteRepository clienteRepository,
                          CnpjService cnpjService,
                          TimelineService timelineService) {
        this.clienteRepository = clienteRepository;
        this.cnpjService = cnpjService;
        this.timelineService = timelineService;
    }

    /**
     * Cria um novo cliente.
     */
    @Transactional
    public ClienteResponse criar(User user, Long cnpjId, ClienteRequest request) {
        logger.info("Criando cliente para CNPJ: {}", cnpjId);

        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);

        // Verifica duplicidade por documento
        if (request.getDocumento() != null && !request.getDocumento().isBlank()) {
            String docNumerico = request.getDocumento().replaceAll("[^0-9]", "");
            if (clienteRepository.existsByDocumentoAndCnpj(docNumerico, cnpj)) {
                throw new DuplicateResourceException("Cliente", "documento", request.getDocumento());
            }
        }

        Cliente cliente = Cliente.builder()
                .nome(request.getNome())
                .documento(request.getDocumento() != null ? 
                          request.getDocumento().replaceAll("[^0-9]", "") : null)
                .email(request.getEmail())
                .telefone(request.getTelefone())
                .ativo(true)
                .cnpj(cnpj)
                .build();

        clienteRepository.save(cliente);
        logger.info("Cliente criado: {}", cliente.getId());

        // Registra na timeline
        timelineService.registrarEvento(cnpj, TipoEvento.CLIENTE_CRIADO,
                "Cliente cadastrado: " + cliente.getNome(), null, cliente.getId(), "CLIENTE");

        return mapToResponse(cliente);
    }

    /**
     * Lista todos os clientes de um CNPJ.
     */
    @Transactional(readOnly = true)
    public Page<ClienteResponse> listar(User user, Long cnpjId, Pageable pageable) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        return clienteRepository.findByCnpjAndAtivoTrue(cnpj, pageable)
                .map(this::mapToResponse);
    }

    /**
     * Lista todos os clientes de um CNPJ (sem paginação).
     */
    @Transactional(readOnly = true)
    public List<ClienteResponse> listarTodos(User user, Long cnpjId) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        return clienteRepository.findByCnpjAndAtivoTrue(cnpj)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Busca um cliente por ID.
     */
    @Transactional(readOnly = true)
    public ClienteResponse buscarPorId(User user, Long cnpjId, Long clienteId) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        Cliente cliente = getClienteByIdAndCnpj(clienteId, cnpj);
        return mapToResponse(cliente);
    }

    /**
     * Atualiza um cliente.
     */
    @Transactional
    public ClienteResponse atualizar(User user, Long cnpjId, Long clienteId, ClienteRequest request) {
        logger.info("Atualizando cliente: {}", clienteId);

        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        Cliente cliente = getClienteByIdAndCnpj(clienteId, cnpj);

        cliente.setNome(request.getNome());
        cliente.setDocumento(request.getDocumento() != null ? 
                           request.getDocumento().replaceAll("[^0-9]", "") : null);
        cliente.setEmail(request.getEmail());
        cliente.setTelefone(request.getTelefone());

        clienteRepository.save(cliente);
        logger.info("Cliente atualizado: {}", cliente.getId());

        return mapToResponse(cliente);
    }

    /**
     * Exclui um cliente (soft delete).
     */
    @Transactional
    public void excluir(User user, Long cnpjId, Long clienteId) {
        logger.info("Excluindo cliente: {}", clienteId);

        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        Cliente cliente = getClienteByIdAndCnpj(clienteId, cnpj);
        
        cliente.setAtivo(false);
        clienteRepository.save(cliente);

        logger.info("Cliente excluído: {}", clienteId);
    }

    /**
     * Retorna a entidade Cliente validando pertencimento ao CNPJ.
     */
    @Transactional(readOnly = true)
    public Cliente getClienteByIdAndCnpj(Long clienteId, Cnpj cnpj) {
        return clienteRepository.findByIdAndCnpjAndAtivoTrue(clienteId, cnpj)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", clienteId));
    }

    private ClienteResponse mapToResponse(Cliente cliente) {
        return ClienteResponse.builder()
                .id(cliente.getId())
                .nome(cliente.getNome())
                .documento(cliente.getDocumento())
                .email(cliente.getEmail())
                .telefone(cliente.getTelefone())
                .ativo(cliente.isAtivo())
                .cnpjId(cliente.getCnpj().getId())
                .criadoEm(cliente.getCriadoEm())
                .build();
    }
}
