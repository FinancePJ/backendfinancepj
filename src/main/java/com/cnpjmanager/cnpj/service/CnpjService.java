package com.cnpjmanager.cnpj.service;

import com.cnpjmanager.cnpj.dto.CnpjRequest;
import com.cnpjmanager.cnpj.dto.CnpjResponse;
import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.cnpj.repository.CnpjRepository;
import com.cnpjmanager.domain.enums.TipoEvento;
import com.cnpjmanager.exception.BusinessException;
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
 * Serviço de gestão de CNPJs.
 */
@Service
public class CnpjService {

    private static final Logger logger = LoggerFactory.getLogger(CnpjService.class);

    private final CnpjRepository cnpjRepository;
    private final TimelineService timelineService;

    public CnpjService(CnpjRepository cnpjRepository, TimelineService timelineService) {
        this.cnpjRepository = cnpjRepository;
        this.timelineService = timelineService;
    }

    /**
     * Cria um novo CNPJ.
     */
    @Transactional
    public CnpjResponse criar(User user, CnpjRequest request) {
        logger.info("Criando CNPJ para usuário: {}", user.getId());

        String cnpjNumerico = request.getCnpj().replaceAll("[^0-9]", "");

        // Verifica duplicidade
        if (cnpjRepository.existsByCnpjAndUser(cnpjNumerico, user)) {
            throw new DuplicateResourceException("CNPJ", "número", request.getCnpj());
        }

        Cnpj cnpj = Cnpj.builder()
                .razaoSocial(request.getRazaoSocial())
                .nomeFantasia(request.getNomeFantasia())
                .cnpj(cnpjNumerico)
                .tipoCnpj(request.getTipoCnpj())
                .regimeTributario(request.getRegimeTributario())
                .dataAbertura(request.getDataAbertura())
                .ativo(true)
                .user(user)
                .build();

        cnpjRepository.save(cnpj);
        logger.info("CNPJ criado: {}", cnpj.getId());

        // Registra na timeline
        timelineService.registrarEvento(cnpj, TipoEvento.CNPJ_CRIADO,
                "CNPJ cadastrado: " + cnpj.getRazaoSocial(), null, cnpj.getId(), "CNPJ");

        return mapToResponse(cnpj);
    }

    /**
     * Lista todos os CNPJs do usuário.
     */
    @Transactional(readOnly = true)
    public Page<CnpjResponse> listar(User user, Pageable pageable) {
        return cnpjRepository.findByUserAndAtivoTrue(user, pageable)
                .map(this::mapToResponse);
    }

    /**
     * Lista todos os CNPJs do usuário (sem paginação).
     */
    @Transactional(readOnly = true)
    public List<CnpjResponse> listarTodos(User user) {
        return cnpjRepository.findByUserAndAtivoTrue(user)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Busca um CNPJ por ID.
     */
    @Transactional(readOnly = true)
    public CnpjResponse buscarPorId(User user, Long id) {
        Cnpj cnpj = getCnpjByIdAndUser(id, user);
        return mapToResponse(cnpj);
    }

    /**
     * Atualiza um CNPJ.
     */
    @Transactional
    public CnpjResponse atualizar(User user, Long id, CnpjRequest request) {
        logger.info("Atualizando CNPJ: {}", id);

        Cnpj cnpj = getCnpjByIdAndUser(id, user);
        String cnpjNumerico = request.getCnpj().replaceAll("[^0-9]", "");

        // Verifica duplicidade (excluindo o próprio)
        cnpjRepository.findByCnpjAndUserExcludingId(cnpjNumerico, user, id)
                .ifPresent(c -> {
                    throw new DuplicateResourceException("CNPJ", "número", request.getCnpj());
                });

        cnpj.setRazaoSocial(request.getRazaoSocial());
        cnpj.setNomeFantasia(request.getNomeFantasia());
        cnpj.setCnpj(cnpjNumerico);
        cnpj.setTipoCnpj(request.getTipoCnpj());
        cnpj.setRegimeTributario(request.getRegimeTributario());
        cnpj.setDataAbertura(request.getDataAbertura());

        cnpjRepository.save(cnpj);
        logger.info("CNPJ atualizado: {}", cnpj.getId());

        return mapToResponse(cnpj);
    }

    /**
     * Exclui um CNPJ (soft delete).
     */
    @Transactional
    public void excluir(User user, Long id) {
        logger.info("Excluindo CNPJ: {}", id);

        Cnpj cnpj = getCnpjByIdAndUser(id, user);
        cnpj.setAtivo(false);
        cnpjRepository.save(cnpj);

        logger.info("CNPJ excluído: {}", id);
    }

    /**
     * Retorna a entidade CNPJ validando propriedade.
     */
    @Transactional(readOnly = true)
    public Cnpj getCnpjByIdAndUser(Long id, User user) {
        return cnpjRepository.findByIdAndUserAndAtivoTrue(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("CNPJ", id));
    }

    private CnpjResponse mapToResponse(Cnpj cnpj) {
        return CnpjResponse.builder()
                .id(cnpj.getId())
                .razaoSocial(cnpj.getRazaoSocial())
                .nomeFantasia(cnpj.getNomeFantasia())
                .cnpj(cnpj.getCnpj())
                .cnpjFormatado(cnpj.getCnpjFormatado())
                .tipoCnpj(cnpj.getTipoCnpj())
                .regimeTributario(cnpj.getRegimeTributario())
                .dataAbertura(cnpj.getDataAbertura())
                .ativo(cnpj.isAtivo())
                .criadoEm(cnpj.getCriadoEm())
                .build();
    }
}
