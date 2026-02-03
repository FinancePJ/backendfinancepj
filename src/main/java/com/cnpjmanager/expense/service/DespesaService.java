package com.cnpjmanager.expense.service;

import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.cnpj.service.CnpjService;
import com.cnpjmanager.domain.enums.TipoEvento;
import com.cnpjmanager.exception.ResourceNotFoundException;
import com.cnpjmanager.expense.dto.ComparativoFinanceiroResponse;
import com.cnpjmanager.expense.dto.DespesaRequest;
import com.cnpjmanager.expense.dto.DespesaResponse;
import com.cnpjmanager.expense.dto.ResumoDespesaResponse;
import com.cnpjmanager.expense.entity.Despesa;
import com.cnpjmanager.expense.repository.DespesaRepository;
import com.cnpjmanager.revenue.repository.ReceitaRepository;
import com.cnpjmanager.timeline.service.TimelineService;
import com.cnpjmanager.user.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço de gestão de despesas.
 */
@Service
public class DespesaService {

    private static final Logger logger = LoggerFactory.getLogger(DespesaService.class);

    private final DespesaRepository despesaRepository;
    private final ReceitaRepository receitaRepository;
    private final CnpjService cnpjService;
    private final TimelineService timelineService;

    public DespesaService(DespesaRepository despesaRepository,
                          ReceitaRepository receitaRepository,
                          CnpjService cnpjService,
                          TimelineService timelineService) {
        this.despesaRepository = despesaRepository;
        this.receitaRepository = receitaRepository;
        this.cnpjService = cnpjService;
        this.timelineService = timelineService;
    }

    /**
     * Cria uma nova despesa.
     */
    @Transactional
    public DespesaResponse criar(User user, Long cnpjId, DespesaRequest request) {
        logger.info("Criando despesa para CNPJ: {}", cnpjId);

        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);

        Despesa despesa = Despesa.builder()
                .cnpj(cnpj)
                .categoria(request.getCategoria())
                .valor(request.getValor())
                .data(request.getData())
                .descricao(request.getDescricao())
                .ativo(true)
                .build();

        despesaRepository.save(despesa);
        logger.info("Despesa criada: {}", despesa.getId());

        // Registra na timeline
        String descricaoEvento = String.format("Despesa registrada: R$ %.2f - %s",
                request.getValor(), request.getCategoria().getDescricao());
        timelineService.registrarEvento(cnpj, TipoEvento.DESPESA_CRIADA,
                descricaoEvento, despesa.getValor(), despesa.getId(), "DESPESA");

        return mapToResponse(despesa);
    }

    /**
     * Lista todas as despesas de um CNPJ.
     */
    @Transactional(readOnly = true)
    public Page<DespesaResponse> listar(User user, Long cnpjId, Pageable pageable) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        return despesaRepository.findByCnpjAndAtivoTrue(cnpj, pageable)
                .map(this::mapToResponse);
    }

    /**
     * Lista despesas por período.
     */
    @Transactional(readOnly = true)
    public List<DespesaResponse> listarPorPeriodo(User user, Long cnpjId, LocalDate inicio, LocalDate fim) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        return despesaRepository.findByCnpjAndPeriodo(cnpj, inicio, fim)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Busca uma despesa por ID.
     */
    @Transactional(readOnly = true)
    public DespesaResponse buscarPorId(User user, Long cnpjId, Long despesaId) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        Despesa despesa = getDespesaByIdAndCnpj(despesaId, cnpj);
        return mapToResponse(despesa);
    }

    /**
     * Atualiza uma despesa.
     */
    @Transactional
    public DespesaResponse atualizar(User user, Long cnpjId, Long despesaId, DespesaRequest request) {
        logger.info("Atualizando despesa: {}", despesaId);

        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        Despesa despesa = getDespesaByIdAndCnpj(despesaId, cnpj);

        despesa.setCategoria(request.getCategoria());
        despesa.setValor(request.getValor());
        despesa.setData(request.getData());
        despesa.setDescricao(request.getDescricao());

        despesaRepository.save(despesa);
        logger.info("Despesa atualizada: {}", despesa.getId());

        return mapToResponse(despesa);
    }

    /**
     * Exclui uma despesa (soft delete).
     */
    @Transactional
    public void excluir(User user, Long cnpjId, Long despesaId) {
        logger.info("Excluindo despesa: {}", despesaId);

        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        Despesa despesa = getDespesaByIdAndCnpj(despesaId, cnpj);
        
        despesa.setAtivo(false);
        despesaRepository.save(despesa);

        logger.info("Despesa excluída: {}", despesaId);
    }

    /**
     * Retorna o resumo de despesas do mês e ano.
     */
    @Transactional(readOnly = true)
    public ResumoDespesaResponse getResumo(User user, Long cnpjId, int ano, int mes) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);

        BigDecimal totalMensal = despesaRepository.sumByCnpjAndAnoAndMes(cnpj, ano, mes);
        BigDecimal totalAnual = despesaRepository.sumByCnpjAndAno(cnpj, ano);

        YearMonth yearMonth = YearMonth.of(ano, mes);
        LocalDate inicio = yearMonth.atDay(1);
        LocalDate fim = yearMonth.atEndOfMonth();
        int quantidade = despesaRepository.findByCnpjAndPeriodo(cnpj, inicio, fim).size();

        return ResumoDespesaResponse.builder()
                .cnpjId(cnpjId)
                .ano(ano)
                .mes(mes)
                .totalMensal(totalMensal)
                .totalAnual(totalAnual)
                .quantidadeDespesas(quantidade)
                .build();
    }

    /**
     * Retorna o comparativo entre receitas e despesas.
     */
    @Transactional(readOnly = true)
    public ComparativoFinanceiroResponse getComparativo(User user, Long cnpjId, int ano, int mes) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);

        // Totais mensais
        BigDecimal receitaMensal = receitaRepository.sumByCnpjAndAnoAndMes(cnpj, ano, mes);
        BigDecimal despesaMensal = despesaRepository.sumByCnpjAndAnoAndMes(cnpj, ano, mes);
        BigDecimal saldoMensal = receitaMensal.subtract(despesaMensal);

        // Totais anuais
        BigDecimal receitaAnual = receitaRepository.sumByCnpjAndAno(cnpj, ano);
        BigDecimal despesaAnual = despesaRepository.sumByCnpjAndAno(cnpj, ano);
        BigDecimal saldoAnual = receitaAnual.subtract(despesaAnual);

        // Percentuais
        BigDecimal percentualDespesa = BigDecimal.ZERO;
        BigDecimal margemLiquida = BigDecimal.ZERO;

        if (receitaAnual.compareTo(BigDecimal.ZERO) > 0) {
            percentualDespesa = despesaAnual.multiply(new BigDecimal("100"))
                    .divide(receitaAnual, 2, RoundingMode.HALF_UP);
            margemLiquida = saldoAnual.multiply(new BigDecimal("100"))
                    .divide(receitaAnual, 2, RoundingMode.HALF_UP);
        }

        return ComparativoFinanceiroResponse.builder()
                .cnpjId(cnpjId)
                .ano(ano)
                .mes(mes)
                .receitaMensal(receitaMensal)
                .despesaMensal(despesaMensal)
                .saldoMensal(saldoMensal)
                .receitaAnual(receitaAnual)
                .despesaAnual(despesaAnual)
                .saldoAnual(saldoAnual)
                .percentualDespesaSobreReceita(percentualDespesa)
                .margemLiquida(margemLiquida)
                .build();
    }

    /**
     * Retorna o total de despesas do ano.
     */
    @Transactional(readOnly = true)
    public BigDecimal getTotalAnual(Cnpj cnpj, int ano) {
        return despesaRepository.sumByCnpjAndAno(cnpj, ano);
    }

    private Despesa getDespesaByIdAndCnpj(Long despesaId, Cnpj cnpj) {
        return despesaRepository.findByIdAndCnpjAndAtivoTrue(despesaId, cnpj)
                .orElseThrow(() -> new ResourceNotFoundException("Despesa", despesaId));
    }

    private DespesaResponse mapToResponse(Despesa despesa) {
        return DespesaResponse.builder()
                .id(despesa.getId())
                .cnpjId(despesa.getCnpj().getId())
                .categoria(despesa.getCategoria())
                .categoriaDescricao(despesa.getCategoria().getDescricao())
                .valor(despesa.getValor())
                .data(despesa.getData())
                .descricao(despesa.getDescricao())
                .ativo(despesa.isAtivo())
                .criadoEm(despesa.getCriadoEm())
                .build();
    }
}
