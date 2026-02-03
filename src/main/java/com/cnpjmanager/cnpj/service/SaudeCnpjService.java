package com.cnpjmanager.cnpj.service;

import com.cnpjmanager.alert.repository.AlertaRepository;
import com.cnpjmanager.alert.service.AlertaService;
import com.cnpjmanager.cnpj.dto.SaudeCnpjResponse;
import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.domain.enums.StatusSaude;
import com.cnpjmanager.expense.repository.DespesaRepository;
import com.cnpjmanager.revenue.repository.ReceitaRepository;
import com.cnpjmanager.user.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Serviço para cálculo da saúde do CNPJ.
 * Calcula score de 0 a 100 baseado em múltiplos critérios.
 */
@Service
public class SaudeCnpjService {

    private static final Logger logger = LoggerFactory.getLogger(SaudeCnpjService.class);

    private final CnpjService cnpjService;
    private final ReceitaRepository receitaRepository;
    private final DespesaRepository despesaRepository;
    private final AlertaRepository alertaRepository;
    private final AlertaService alertaService;

    public SaudeCnpjService(CnpjService cnpjService,
                            ReceitaRepository receitaRepository,
                            DespesaRepository despesaRepository,
                            AlertaRepository alertaRepository,
                            AlertaService alertaService) {
        this.cnpjService = cnpjService;
        this.receitaRepository = receitaRepository;
        this.despesaRepository = despesaRepository;
        this.alertaRepository = alertaRepository;
        this.alertaService = alertaService;
    }

    /**
     * Calcula o score de saúde do CNPJ.
     */
    @Transactional(readOnly = true)
    public SaudeCnpjResponse calcularSaude(User user, Long cnpjId) {
        logger.info("Calculando saúde para CNPJ: {}", cnpjId);

        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        int ano = LocalDate.now().getYear();

        // 1. Pontuação de limite utilizado (0-40 pontos)
        BigDecimal limiteAnual = alertaService.getLimiteAnual(cnpj);
        BigDecimal faturamentoAnual = receitaRepository.sumByCnpjAndAno(cnpj, ano);
        BigDecimal percentualLimite = BigDecimal.ZERO;
        int pontuacaoLimite = 40;

        if (limiteAnual.compareTo(BigDecimal.ZERO) > 0) {
            percentualLimite = faturamentoAnual.multiply(new BigDecimal("100"))
                    .divide(limiteAnual, 2, RoundingMode.HALF_UP);

            if (percentualLimite.compareTo(new BigDecimal("100")) >= 0) {
                pontuacaoLimite = 0;
            } else if (percentualLimite.compareTo(new BigDecimal("90")) >= 0) {
                pontuacaoLimite = 10;
            } else if (percentualLimite.compareTo(new BigDecimal("80")) >= 0) {
                pontuacaoLimite = 25;
            } else {
                pontuacaoLimite = 40;
            }
        }

        // 2. Pontuação de relação receita x despesa (0-35 pontos)
        BigDecimal despesaAnual = despesaRepository.sumByCnpjAndAno(cnpj, ano);
        BigDecimal relacaoReceitaDespesa = BigDecimal.ZERO;
        int pontuacaoRelacao = 35;

        if (faturamentoAnual.compareTo(BigDecimal.ZERO) > 0) {
            relacaoReceitaDespesa = despesaAnual.multiply(new BigDecimal("100"))
                    .divide(faturamentoAnual, 2, RoundingMode.HALF_UP);

            if (relacaoReceitaDespesa.compareTo(new BigDecimal("80")) > 0) {
                pontuacaoRelacao = 0;
            } else if (relacaoReceitaDespesa.compareTo(new BigDecimal("60")) > 0) {
                pontuacaoRelacao = 15;
            } else if (relacaoReceitaDespesa.compareTo(new BigDecimal("40")) > 0) {
                pontuacaoRelacao = 25;
            } else {
                pontuacaoRelacao = 35;
            }
        }

        // 3. Pontuação de regularidade de faturamento (0-25 pontos)
        int mesesComFaturamento = receitaRepository.countMesesComFaturamento(cnpj, ano);
        int mesAtual = LocalDate.now().getMonthValue();
        int pontuacaoRegularidade = 0;

        if (mesesComFaturamento > 0) {
            double percentualMeses = (double) mesesComFaturamento / mesAtual * 100;
            if (percentualMeses >= 90) {
                pontuacaoRegularidade = 25;
            } else if (percentualMeses >= 70) {
                pontuacaoRegularidade = 20;
            } else if (percentualMeses >= 50) {
                pontuacaoRegularidade = 15;
            } else if (percentualMeses >= 30) {
                pontuacaoRegularidade = 10;
            } else {
                pontuacaoRegularidade = 5;
            }
        }

        // Calcula score total
        int score = pontuacaoLimite + pontuacaoRelacao + pontuacaoRegularidade;
        StatusSaude status = StatusSaude.fromScore(score);

        // Alertas não lidos
        int alertasNaoLidos = alertaRepository.countNaoLidos(cnpj);

        // Gera recomendações
        List<String> recomendacoes = gerarRecomendacoes(
                percentualLimite, relacaoReceitaDespesa, mesesComFaturamento, mesAtual, alertasNaoLidos);

        logger.info("Score calculado para CNPJ {}: {} - Status: {}", cnpjId, score, status);

        return SaudeCnpjResponse.builder()
                .cnpjId(cnpjId)
                .score(score)
                .status(status)
                .statusDescricao(status.getDescricao())
                .percentualLimiteUtilizado(percentualLimite)
                .pontuacaoLimite(pontuacaoLimite)
                .relacaoReceitaDespesa(relacaoReceitaDespesa)
                .pontuacaoRelacao(pontuacaoRelacao)
                .mesesComFaturamento(mesesComFaturamento)
                .pontuacaoRegularidade(pontuacaoRegularidade)
                .alertasNaoLidos(alertasNaoLidos)
                .recomendacoes(recomendacoes)
                .build();
    }

    private List<String> gerarRecomendacoes(BigDecimal percentualLimite, BigDecimal relacaoReceitaDespesa,
                                            int mesesComFaturamento, int mesAtual, int alertasNaoLidos) {
        List<String> recomendacoes = new ArrayList<>();

        if (percentualLimite.compareTo(new BigDecimal("90")) >= 0) {
            recomendacoes.add("Considere migrar para outro regime tributário, pois está próximo do limite.");
        } else if (percentualLimite.compareTo(new BigDecimal("80")) >= 0) {
            recomendacoes.add("Acompanhe seu faturamento de perto, você está se aproximando do limite anual.");
        }

        if (relacaoReceitaDespesa.compareTo(new BigDecimal("60")) > 0) {
            recomendacoes.add("Suas despesas estão altas em relação à receita. Avalie reduzir custos.");
        }

        if (mesesComFaturamento < mesAtual * 0.5) {
            recomendacoes.add("Procure ter faturamento mais regular ao longo do ano para melhor saúde financeira.");
        }

        if (alertasNaoLidos > 0) {
            recomendacoes.add("Você tem " + alertasNaoLidos + " alerta(s) não lido(s). Verifique suas notificações.");
        }

        if (recomendacoes.isEmpty()) {
            recomendacoes.add("Continue mantendo boas práticas de gestão financeira!");
        }

        return recomendacoes;
    }
}
