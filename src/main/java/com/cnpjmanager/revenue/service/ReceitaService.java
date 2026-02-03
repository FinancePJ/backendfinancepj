package com.cnpjmanager.revenue.service;

import com.cnpjmanager.alert.service.AlertaService;
import com.cnpjmanager.client.entity.Cliente;
import com.cnpjmanager.client.repository.ClienteRepository;
import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.cnpj.service.CnpjService;
import com.cnpjmanager.domain.enums.TipoEvento;
import com.cnpjmanager.exception.ResourceNotFoundException;
import com.cnpjmanager.revenue.dto.ReceitaRequest;
import com.cnpjmanager.revenue.dto.ReceitaResponse;
import com.cnpjmanager.revenue.dto.ResumoReceitaResponse;
import com.cnpjmanager.revenue.entity.Receita;
import com.cnpjmanager.revenue.repository.ReceitaRepository;
import com.cnpjmanager.timeline.service.TimelineService;
import com.cnpjmanager.user.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço de gestão de receitas.
 */
@Service
public class ReceitaService {

    private static final Logger logger = LoggerFactory.getLogger(ReceitaService.class);

    private final ReceitaRepository receitaRepository;
    private final CnpjService cnpjService;
    private final ClienteRepository clienteRepository;
    private final TimelineService timelineService;
    private final AlertaService alertaService;

    public ReceitaService(ReceitaRepository receitaRepository,
                          CnpjService cnpjService,
                          ClienteRepository clienteRepository,
                          TimelineService timelineService,
                          @Lazy AlertaService alertaService) {
        this.receitaRepository = receitaRepository;
        this.cnpjService = cnpjService;
        this.clienteRepository = clienteRepository;
        this.timelineService = timelineService;
        this.alertaService = alertaService;
    }

    /**
     * Cria uma nova receita.
     */
    @Transactional
    public ReceitaResponse criar(User user, Long cnpjId, ReceitaRequest request) {
        logger.info("Criando receita para CNPJ: {}", cnpjId);

        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);

        Cliente cliente = null;
        if (request.getClienteId() != null) {
            cliente = clienteRepository.findByIdAndCnpjAndAtivoTrue(request.getClienteId(), cnpj)
                    .orElseThrow(() -> new ResourceNotFoundException("Cliente", request.getClienteId()));
        }

        Receita receita = Receita.builder()
                .cnpj(cnpj)
                .cliente(cliente)
                .valor(request.getValor())
                .data(request.getData())
                .descricao(request.getDescricao())
                .ativo(true)
                .build();

        receitaRepository.save(receita);
        logger.info("Receita criada: {}", receita.getId());

        // Registra na timeline
        String descricaoEvento = String.format("Receita registrada: R$ %.2f", request.getValor());
        if (cliente != null) {
            descricaoEvento += " - Cliente: " + cliente.getNome();
        }
        timelineService.registrarEvento(cnpj, TipoEvento.RECEITA_CRIADA,
                descricaoEvento, receita.getValor(), receita.getId(), "RECEITA");

        // Verifica alertas de limite
        alertaService.verificarLimites(cnpj, request.getData().getYear());

        return mapToResponse(receita);
    }

    /**
     * Lista todas as receitas de um CNPJ.
     */
    @Transactional(readOnly = true)
    public Page<ReceitaResponse> listar(User user, Long cnpjId, Pageable pageable) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        return receitaRepository.findByCnpjAndAtivoTrue(cnpj, pageable)
                .map(this::mapToResponse);
    }

    /**
     * Lista receitas por período.
     */
    @Transactional(readOnly = true)
    public List<ReceitaResponse> listarPorPeriodo(User user, Long cnpjId, LocalDate inicio, LocalDate fim) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        return receitaRepository.findByCnpjAndPeriodo(cnpj, inicio, fim)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Busca uma receita por ID.
     */
    @Transactional(readOnly = true)
    public ReceitaResponse buscarPorId(User user, Long cnpjId, Long receitaId) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        Receita receita = getReceitaByIdAndCnpj(receitaId, cnpj);
        return mapToResponse(receita);
    }

    /**
     * Atualiza uma receita.
     */
    @Transactional
    public ReceitaResponse atualizar(User user, Long cnpjId, Long receitaId, ReceitaRequest request) {
        logger.info("Atualizando receita: {}", receitaId);

        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        Receita receita = getReceitaByIdAndCnpj(receitaId, cnpj);

        Cliente cliente = null;
        if (request.getClienteId() != null) {
            cliente = clienteRepository.findByIdAndCnpjAndAtivoTrue(request.getClienteId(), cnpj)
                    .orElseThrow(() -> new ResourceNotFoundException("Cliente", request.getClienteId()));
        }

        receita.setCliente(cliente);
        receita.setValor(request.getValor());
        receita.setData(request.getData());
        receita.setDescricao(request.getDescricao());

        receitaRepository.save(receita);
        logger.info("Receita atualizada: {}", receita.getId());

        return mapToResponse(receita);
    }

    /**
     * Exclui uma receita (soft delete).
     */
    @Transactional
    public void excluir(User user, Long cnpjId, Long receitaId) {
        logger.info("Excluindo receita: {}", receitaId);

        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        Receita receita = getReceitaByIdAndCnpj(receitaId, cnpj);
        
        receita.setAtivo(false);
        receitaRepository.save(receita);

        logger.info("Receita excluída: {}", receitaId);
    }

    /**
     * Retorna o resumo de receitas do mês e ano.
     */
    @Transactional(readOnly = true)
    public ResumoReceitaResponse getResumo(User user, Long cnpjId, int ano, int mes) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);

        BigDecimal totalMensal = receitaRepository.sumByCnpjAndAnoAndMes(cnpj, ano, mes);
        BigDecimal totalAnual = receitaRepository.sumByCnpjAndAno(cnpj, ano);

        YearMonth yearMonth = YearMonth.of(ano, mes);
        LocalDate inicio = yearMonth.atDay(1);
        LocalDate fim = yearMonth.atEndOfMonth();
        int quantidade = receitaRepository.findByCnpjAndPeriodo(cnpj, inicio, fim).size();

        return ResumoReceitaResponse.builder()
                .cnpjId(cnpjId)
                .ano(ano)
                .mes(mes)
                .totalMensal(totalMensal)
                .totalAnual(totalAnual)
                .quantidadeReceitas(quantidade)
                .build();
    }

    /**
     * Retorna o total de receitas do ano.
     */
    @Transactional(readOnly = true)
    public BigDecimal getTotalAnual(Cnpj cnpj, int ano) {
        return receitaRepository.sumByCnpjAndAno(cnpj, ano);
    }

    /**
     * Retorna o total de receitas do mês.
     */
    @Transactional(readOnly = true)
    public BigDecimal getTotalMensal(Cnpj cnpj, int ano, int mes) {
        return receitaRepository.sumByCnpjAndAnoAndMes(cnpj, ano, mes);
    }

    /**
     * Retorna a quantidade de meses com faturamento no ano.
     */
    @Transactional(readOnly = true)
    public int getMesesComFaturamento(Cnpj cnpj, int ano) {
        return receitaRepository.countMesesComFaturamento(cnpj, ano);
    }

    private Receita getReceitaByIdAndCnpj(Long receitaId, Cnpj cnpj) {
        return receitaRepository.findByIdAndCnpjAndAtivoTrue(receitaId, cnpj)
                .orElseThrow(() -> new ResourceNotFoundException("Receita", receitaId));
    }

    private ReceitaResponse mapToResponse(Receita receita) {
        return ReceitaResponse.builder()
                .id(receita.getId())
                .cnpjId(receita.getCnpj().getId())
                .clienteId(receita.getCliente() != null ? receita.getCliente().getId() : null)
                .clienteNome(receita.getCliente() != null ? receita.getCliente().getNome() : null)
                .valor(receita.getValor())
                .data(receita.getData())
                .descricao(receita.getDescricao())
                .ativo(receita.isAtivo())
                .criadoEm(receita.getCriadoEm())
                .build();
    }
}
