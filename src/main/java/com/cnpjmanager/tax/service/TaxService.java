package com.cnpjmanager.tax.service;

import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.cnpj.service.CnpjService;
import com.cnpjmanager.config.TaxConfig;
import com.cnpjmanager.domain.enums.RegimeTributario;
import com.cnpjmanager.domain.enums.TipoEvento;
import com.cnpjmanager.expense.repository.DespesaRepository;
import com.cnpjmanager.revenue.repository.ReceitaRepository;
import com.cnpjmanager.tax.dto.SimulacaoImpostoRequest;
import com.cnpjmanager.tax.dto.SimulacaoImpostoResponse;
import com.cnpjmanager.timeline.service.TimelineService;
import com.cnpjmanager.user.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Serviço de simulação de impostos.
 * Engine isolada para cálculo de impostos MEI e Simples.
 */
@Service
public class TaxService {

    private static final Logger logger = LoggerFactory.getLogger(TaxService.class);

    private final ReceitaRepository receitaRepository;
    private final DespesaRepository despesaRepository;
    private final CnpjService cnpjService;
    private final TimelineService timelineService;
    private final TaxConfig taxConfig;

    public TaxService(ReceitaRepository receitaRepository,
                      DespesaRepository despesaRepository,
                      CnpjService cnpjService,
                      TimelineService timelineService,
                      TaxConfig taxConfig) {
        this.receitaRepository = receitaRepository;
        this.despesaRepository = despesaRepository;
        this.cnpjService = cnpjService;
        this.timelineService = timelineService;
        this.taxConfig = taxConfig;
    }

    /**
     * Realiza simulação de impostos para um CNPJ.
     */
    @Transactional
    public SimulacaoImpostoResponse simular(User user, Long cnpjId, SimulacaoImpostoRequest request) {
        logger.info("Simulando impostos para CNPJ: {} - Ano: {} - Mês: {}",
                cnpjId, request.getAno(), request.getMes());

        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);

        SimulacaoImpostoResponse response;

        if (cnpj.getRegimeTributario() == RegimeTributario.MEI) {
            response = simularMei(cnpj, request);
        } else {
            response = simularSimples(cnpj, request);
        }

        // Registra na timeline
        String descricao = String.format("Simulação de impostos %s realizada - Imposto estimado: R$ %.2f",
                cnpj.getRegimeTributario(), response.getImpostoAnual());
        timelineService.registrarEvento(cnpj, TipoEvento.SIMULACAO_REALIZADA,
                descricao, response.getImpostoAnual(), null, "SIMULACAO");

        return response;
    }

    /**
     * Simula impostos para MEI.
     * MEI paga DAS fixo mensal, independente do faturamento.
     */
    private SimulacaoImpostoResponse simularMei(Cnpj cnpj, SimulacaoImpostoRequest request) {
        int ano = request.getAno();
        Integer mes = request.getMes();

        BigDecimal faturamentoAnual = receitaRepository.sumByCnpjAndAno(cnpj, ano);
        BigDecimal faturamentoMensal = BigDecimal.ZERO;
        
        if (mes != null) {
            faturamentoMensal = receitaRepository.sumByCnpjAndAnoAndMes(cnpj, ano, mes);
        }

        BigDecimal limiteAnual = taxConfig.getMei().getLimiteAnual();
        BigDecimal dasFixo = taxConfig.getMei().getDasFixo();

        // Calcula número de meses com atividade
        int mesesAtivos = 12; // Padrão: ano completo
        if (cnpj.getDataAbertura() != null && cnpj.getDataAbertura().getYear() == ano) {
            mesesAtivos = 12 - cnpj.getDataAbertura().getMonthValue() + 1;
        }

        BigDecimal impostoAnual = dasFixo.multiply(new BigDecimal(mesesAtivos));
        BigDecimal impostoMensal = dasFixo;

        BigDecimal percentualLimite = faturamentoAnual.multiply(new BigDecimal("100"))
                .divide(limiteAnual, 2, RoundingMode.HALF_UP);

        StringBuilder observacoes = new StringBuilder();
        observacoes.append("MEI paga DAS fixo mensal de R$ ").append(dasFixo);
        observacoes.append(", independente do faturamento. ");

        if (percentualLimite.compareTo(new BigDecimal("80")) >= 0) {
            observacoes.append("ATENÇÃO: Faturamento próximo do limite anual de R$ ")
                    .append(limiteAnual).append(". ");
        }

        if (faturamentoAnual.compareTo(limiteAnual) > 0) {
            observacoes.append("ALERTA: Limite anual EXCEDIDO! É necessário migrar para outro regime. ");
        }

        return SimulacaoImpostoResponse.builder()
                .cnpjId(cnpj.getId())
                .regimeTributario(cnpj.getRegimeTributario())
                .ano(ano)
                .mes(mes)
                .faturamentoMensal(faturamentoMensal)
                .faturamentoAnual(faturamentoAnual)
                .despesasAnuais(despesaRepository.sumByCnpjAndAno(cnpj, ano))
                .impostoMensal(impostoMensal)
                .impostoAnual(impostoAnual)
                .aliquotaEfetiva(calcularAliquotaEfetiva(impostoAnual, faturamentoAnual))
                .dasFixoMensal(dasFixo)
                .limiteAnual(limiteAnual)
                .percentualLimiteUtilizado(percentualLimite)
                .proximoDoLimite(percentualLimite.compareTo(new BigDecimal("80")) >= 0)
                .observacoes(observacoes.toString())
                .build();
    }

    /**
     * Simula impostos para Simples Nacional.
     * Cálculo simplificado baseado em faixas de faturamento.
     */
    private SimulacaoImpostoResponse simularSimples(Cnpj cnpj, SimulacaoImpostoRequest request) {
        int ano = request.getAno();
        Integer mes = request.getMes();

        BigDecimal faturamentoAnual = receitaRepository.sumByCnpjAndAno(cnpj, ano);
        BigDecimal faturamentoMensal = BigDecimal.ZERO;
        
        if (mes != null) {
            faturamentoMensal = receitaRepository.sumByCnpjAndAnoAndMes(cnpj, ano, mes);
        }

        BigDecimal despesasAnuais = despesaRepository.sumByCnpjAndAno(cnpj, ano);
        BigDecimal limiteAnual = taxConfig.getSimples().getLimiteAnual();

        // Determina a faixa e alíquota do Simples (simplificado)
        FaixaSimples faixa = determinarFaixaSimples(faturamentoAnual);

        BigDecimal impostoAnual = faturamentoAnual.multiply(faixa.aliquota)
                .setScale(2, RoundingMode.HALF_UP);
        
        BigDecimal impostoMensal = BigDecimal.ZERO;
        if (mes != null && faturamentoMensal.compareTo(BigDecimal.ZERO) > 0) {
            impostoMensal = faturamentoMensal.multiply(faixa.aliquota)
                    .setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal percentualLimite = faturamentoAnual.multiply(new BigDecimal("100"))
                .divide(limiteAnual, 2, RoundingMode.HALF_UP);

        StringBuilder observacoes = new StringBuilder();
        observacoes.append("Simples Nacional - Faixa ").append(faixa.faixa);
        observacoes.append(" com alíquota de ").append(faixa.aliquota.multiply(new BigDecimal("100")))
                .append("%. ");

        if (percentualLimite.compareTo(new BigDecimal("80")) >= 0) {
            observacoes.append("ATENÇÃO: Faturamento próximo do limite de R$ ")
                    .append(limiteAnual).append(". ");
        }

        return SimulacaoImpostoResponse.builder()
                .cnpjId(cnpj.getId())
                .regimeTributario(cnpj.getRegimeTributario())
                .ano(ano)
                .mes(mes)
                .faturamentoMensal(faturamentoMensal)
                .faturamentoAnual(faturamentoAnual)
                .despesasAnuais(despesasAnuais)
                .impostoMensal(impostoMensal)
                .impostoAnual(impostoAnual)
                .aliquotaEfetiva(calcularAliquotaEfetiva(impostoAnual, faturamentoAnual))
                .faixaSimples(new BigDecimal(faixa.faixa))
                .aliquotaSimples(faixa.aliquota.multiply(new BigDecimal("100")))
                .limiteAnual(limiteAnual)
                .percentualLimiteUtilizado(percentualLimite)
                .proximoDoLimite(percentualLimite.compareTo(new BigDecimal("80")) >= 0)
                .observacoes(observacoes.toString())
                .build();
    }

    /**
     * Determina a faixa do Simples Nacional (simplificado - Anexo III Serviços).
     */
    private FaixaSimples determinarFaixaSimples(BigDecimal faturamento) {
        if (faturamento.compareTo(new BigDecimal("180000")) <= 0) {
            return new FaixaSimples(1, new BigDecimal("0.06"));
        } else if (faturamento.compareTo(new BigDecimal("360000")) <= 0) {
            return new FaixaSimples(2, new BigDecimal("0.112"));
        } else if (faturamento.compareTo(new BigDecimal("720000")) <= 0) {
            return new FaixaSimples(3, new BigDecimal("0.135"));
        } else if (faturamento.compareTo(new BigDecimal("1800000")) <= 0) {
            return new FaixaSimples(4, new BigDecimal("0.16"));
        } else if (faturamento.compareTo(new BigDecimal("3600000")) <= 0) {
            return new FaixaSimples(5, new BigDecimal("0.21"));
        } else {
            return new FaixaSimples(6, new BigDecimal("0.33"));
        }
    }

    private BigDecimal calcularAliquotaEfetiva(BigDecimal imposto, BigDecimal faturamento) {
        if (faturamento.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return imposto.multiply(new BigDecimal("100"))
                .divide(faturamento, 2, RoundingMode.HALF_UP);
    }

    private static class FaixaSimples {
        int faixa;
        BigDecimal aliquota;

        FaixaSimples(int faixa, BigDecimal aliquota) {
            this.faixa = faixa;
            this.aliquota = aliquota;
        }
    }
}
