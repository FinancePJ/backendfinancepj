package com.cnpjmanager.invoice.service;

import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.cnpj.service.CnpjService;
import com.cnpjmanager.domain.enums.TipoEvento;
import com.cnpjmanager.domain.enums.TipoNotaFiscal;
import com.cnpjmanager.exception.ResourceNotFoundException;
import com.cnpjmanager.invoice.dto.NotaFiscalRequest;
import com.cnpjmanager.invoice.dto.NotaFiscalResponse;
import com.cnpjmanager.invoice.entity.NotaFiscal;
import com.cnpjmanager.invoice.repository.NotaFiscalRepository;
import com.cnpjmanager.timeline.service.TimelineService;
import com.cnpjmanager.user.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço de gestão de notas fiscais.
 */
@Service
public class NotaFiscalService {

    private static final Logger logger = LoggerFactory.getLogger(NotaFiscalService.class);

    private final NotaFiscalRepository notaFiscalRepository;
    private final CnpjService cnpjService;
    private final TimelineService timelineService;

    public NotaFiscalService(NotaFiscalRepository notaFiscalRepository,
                             CnpjService cnpjService,
                             TimelineService timelineService) {
        this.notaFiscalRepository = notaFiscalRepository;
        this.cnpjService = cnpjService;
        this.timelineService = timelineService;
    }

    /**
     * Cria uma nova nota fiscal.
     */
    @Transactional
    public NotaFiscalResponse criar(User user, Long cnpjId, NotaFiscalRequest request) {
        logger.info("Criando nota fiscal para CNPJ: {}", cnpjId);

        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);

        NotaFiscal notaFiscal = NotaFiscal.builder()
                .cnpj(cnpj)
                .empresaContratante(request.getEmpresaContratante())
                .valor(request.getValor())
                .dataEmissao(request.getDataEmissao())
                .tipo(request.getTipo())
                .condicoes(request.getCondicoes())
                .ativo(true)
                .build();

        notaFiscalRepository.save(notaFiscal);
        logger.info("Nota fiscal criada: {}", notaFiscal.getId());

        // Registra na timeline
        String descricaoEvento = String.format("Nota fiscal %s: R$ %.2f - %s",
                request.getTipo().getDescricao().toLowerCase(),
                request.getValor(),
                request.getEmpresaContratante());
        timelineService.registrarEvento(cnpj, TipoEvento.NOTA_FISCAL_REGISTRADA,
                descricaoEvento, notaFiscal.getValor(), notaFiscal.getId(), "NOTA_FISCAL");

        return mapToResponse(notaFiscal);
    }

    /**
     * Lista todas as notas fiscais de um CNPJ.
     */
    @Transactional(readOnly = true)
    public Page<NotaFiscalResponse> listar(User user, Long cnpjId, Pageable pageable) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        return notaFiscalRepository.findByCnpjAndAtivoTrue(cnpj, pageable)
                .map(this::mapToResponse);
    }

    /**
     * Lista notas fiscais por período.
     */
    @Transactional(readOnly = true)
    public List<NotaFiscalResponse> listarPorPeriodo(User user, Long cnpjId, LocalDate inicio, LocalDate fim) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        return notaFiscalRepository.findByCnpjAndPeriodo(cnpj, inicio, fim)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lista notas fiscais por tipo.
     */
    @Transactional(readOnly = true)
    public Page<NotaFiscalResponse> listarPorTipo(User user, Long cnpjId, TipoNotaFiscal tipo, Pageable pageable) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        return notaFiscalRepository.findByCnpjAndTipoAndAtivoTrue(cnpj, tipo, pageable)
                .map(this::mapToResponse);
    }

    /**
     * Busca uma nota fiscal por ID.
     */
    @Transactional(readOnly = true)
    public NotaFiscalResponse buscarPorId(User user, Long cnpjId, Long notaFiscalId) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        NotaFiscal notaFiscal = getNotaFiscalByIdAndCnpj(notaFiscalId, cnpj);
        return mapToResponse(notaFiscal);
    }

    /**
     * Atualiza uma nota fiscal.
     */
    @Transactional
    public NotaFiscalResponse atualizar(User user, Long cnpjId, Long notaFiscalId, NotaFiscalRequest request) {
        logger.info("Atualizando nota fiscal: {}", notaFiscalId);

        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        NotaFiscal notaFiscal = getNotaFiscalByIdAndCnpj(notaFiscalId, cnpj);

        notaFiscal.setEmpresaContratante(request.getEmpresaContratante());
        notaFiscal.setValor(request.getValor());
        notaFiscal.setDataEmissao(request.getDataEmissao());
        notaFiscal.setTipo(request.getTipo());
        notaFiscal.setCondicoes(request.getCondicoes());

        notaFiscalRepository.save(notaFiscal);
        logger.info("Nota fiscal atualizada: {}", notaFiscal.getId());

        return mapToResponse(notaFiscal);
    }

    /**
     * Exclui uma nota fiscal (soft delete).
     */
    @Transactional
    public void excluir(User user, Long cnpjId, Long notaFiscalId) {
        logger.info("Excluindo nota fiscal: {}", notaFiscalId);

        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        NotaFiscal notaFiscal = getNotaFiscalByIdAndCnpj(notaFiscalId, cnpj);
        
        notaFiscal.setAtivo(false);
        notaFiscalRepository.save(notaFiscal);

        logger.info("Nota fiscal excluída: {}", notaFiscalId);
    }

    private NotaFiscal getNotaFiscalByIdAndCnpj(Long notaFiscalId, Cnpj cnpj) {
        return notaFiscalRepository.findByIdAndCnpjAndAtivoTrue(notaFiscalId, cnpj)
                .orElseThrow(() -> new ResourceNotFoundException("Nota Fiscal", notaFiscalId));
    }

    private NotaFiscalResponse mapToResponse(NotaFiscal notaFiscal) {
        return NotaFiscalResponse.builder()
                .id(notaFiscal.getId())
                .cnpjId(notaFiscal.getCnpj().getId())
                .empresaContratante(notaFiscal.getEmpresaContratante())
                .valor(notaFiscal.getValor())
                .dataEmissao(notaFiscal.getDataEmissao())
                .tipo(notaFiscal.getTipo())
                .tipoDescricao(notaFiscal.getTipo().getDescricao())
                .condicoes(notaFiscal.getCondicoes())
                .ativo(notaFiscal.isAtivo())
                .criadoEm(notaFiscal.getCriadoEm())
                .build();
    }
}
