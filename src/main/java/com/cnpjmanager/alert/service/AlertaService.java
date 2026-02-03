package com.cnpjmanager.alert.service;

import com.cnpjmanager.alert.dto.AlertaResponse;
import com.cnpjmanager.alert.entity.Alerta;
import com.cnpjmanager.alert.repository.AlertaRepository;
import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.cnpj.service.CnpjService;
import com.cnpjmanager.config.TaxConfig;
import com.cnpjmanager.domain.enums.RegimeTributario;
import com.cnpjmanager.domain.enums.TipoAlerta;
import com.cnpjmanager.domain.enums.TipoEvento;
import com.cnpjmanager.exception.ResourceNotFoundException;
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
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço de gestão de alertas.
 */
@Service
public class AlertaService {

    private static final Logger logger = LoggerFactory.getLogger(AlertaService.class);

    private final AlertaRepository alertaRepository;
    private final ReceitaRepository receitaRepository;
    private final CnpjService cnpjService;
    private final TimelineService timelineService;
    private final TaxConfig taxConfig;

    public AlertaService(AlertaRepository alertaRepository,
                         ReceitaRepository receitaRepository,
                         CnpjService cnpjService,
                         TimelineService timelineService,
                         TaxConfig taxConfig) {
        this.alertaRepository = alertaRepository;
        this.receitaRepository = receitaRepository;
        this.cnpjService = cnpjService;
        this.timelineService = timelineService;
        this.taxConfig = taxConfig;
    }

    /**
     * Verifica se devem ser gerados alertas de limite.
     */
    @Transactional
    public void verificarLimites(Cnpj cnpj, int ano) {
        logger.debug("Verificando limites para CNPJ: {} - Ano: {}", cnpj.getId(), ano);

        BigDecimal faturamentoAnual = receitaRepository.sumByCnpjAndAno(cnpj, ano);
        BigDecimal limiteAnual = getLimiteAnual(cnpj);

        if (limiteAnual.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }

        BigDecimal percentual = faturamentoAnual.multiply(new BigDecimal("100"))
                .divide(limiteAnual, 2, RoundingMode.HALF_UP);

        // Verifica 100%
        if (percentual.compareTo(new BigDecimal("100")) >= 0) {
            criarAlertaSeNaoExiste(cnpj, TipoAlerta.LIMITE_100, faturamentoAnual, limiteAnual, percentual, ano);
        }
        // Verifica 90%
        else if (percentual.compareTo(new BigDecimal("90")) >= 0) {
            criarAlertaSeNaoExiste(cnpj, TipoAlerta.LIMITE_90, faturamentoAnual, limiteAnual, percentual, ano);
        }
        // Verifica 80%
        else if (percentual.compareTo(new BigDecimal("80")) >= 0) {
            criarAlertaSeNaoExiste(cnpj, TipoAlerta.LIMITE_80, faturamentoAnual, limiteAnual, percentual, ano);
        }
    }

    private void criarAlertaSeNaoExiste(Cnpj cnpj, TipoAlerta tipo, BigDecimal faturamento,
                                        BigDecimal limite, BigDecimal percentual, int ano) {
        // Verifica se já existe alerta deste tipo no ano
        if (alertaRepository.findByCnpjAndTipoAndAno(cnpj, tipo, ano).isPresent()) {
            return;
        }

        String mensagem = String.format("Atenção! Seu faturamento atingiu %.2f%% do limite anual de R$ %.2f. " +
                "Faturamento atual: R$ %.2f", percentual, limite, faturamento);

        Alerta alerta = Alerta.builder()
                .cnpj(cnpj)
                .tipo(tipo)
                .mensagem(mensagem)
                .faturamentoAtual(faturamento)
                .limiteAnual(limite)
                .percentualUtilizado(percentual)
                .lido(false)
                .ativo(true)
                .build();

        alertaRepository.save(alerta);
        logger.info("Alerta criado: {} para CNPJ: {}", tipo, cnpj.getId());

        // Registra na timeline
        timelineService.registrarEvento(cnpj, TipoEvento.ALERTA_GERADO,
                tipo.getDescricao() + " - " + mensagem, faturamento, alerta.getId(), "ALERTA");
    }

    /**
     * Lista todos os alertas de um CNPJ.
     */
    @Transactional(readOnly = true)
    public Page<AlertaResponse> listar(User user, Long cnpjId, Pageable pageable) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        return alertaRepository.findByCnpjAndAtivoTrueOrderByCriadoEmDesc(cnpj, pageable)
                .map(this::mapToResponse);
    }

    /**
     * Lista alertas não lidos de um CNPJ.
     */
    @Transactional(readOnly = true)
    public List<AlertaResponse> listarNaoLidos(User user, Long cnpjId) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        return alertaRepository.findByCnpjAndLidoFalseAndAtivoTrueOrderByCriadoEmDesc(cnpj)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retorna a quantidade de alertas não lidos.
     */
    @Transactional(readOnly = true)
    public int contarNaoLidos(User user, Long cnpjId) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        return alertaRepository.countNaoLidos(cnpj);
    }

    /**
     * Marca um alerta como lido.
     */
    @Transactional
    public AlertaResponse marcarComoLido(User user, Long cnpjId, Long alertaId) {
        logger.info("Marcando alerta como lido: {}", alertaId);

        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        Alerta alerta = alertaRepository.findByIdAndCnpj(alertaId, cnpj)
                .orElseThrow(() -> new ResourceNotFoundException("Alerta", alertaId));

        alerta.setLido(true);
        alertaRepository.save(alerta);

        return mapToResponse(alerta);
    }

    /**
     * Marca todos os alertas como lidos.
     */
    @Transactional
    public void marcarTodosComoLidos(User user, Long cnpjId) {
        logger.info("Marcando todos alertas como lidos para CNPJ: {}", cnpjId);

        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, user);
        List<Alerta> alertas = alertaRepository.findByCnpjAndLidoFalseAndAtivoTrueOrderByCriadoEmDesc(cnpj);
        
        alertas.forEach(alerta -> alerta.setLido(true));
        alertaRepository.saveAll(alertas);
    }

    /**
     * Retorna o limite anual baseado no regime tributário.
     */
    public BigDecimal getLimiteAnual(Cnpj cnpj) {
        if (cnpj.getRegimeTributario() == RegimeTributario.MEI) {
            return taxConfig.getMei().getLimiteAnual();
        } else {
            return taxConfig.getSimples().getLimiteAnual();
        }
    }

    private AlertaResponse mapToResponse(Alerta alerta) {
        return AlertaResponse.builder()
                .id(alerta.getId())
                .cnpjId(alerta.getCnpj().getId())
                .tipo(alerta.getTipo())
                .tipoDescricao(alerta.getTipo().getDescricao())
                .mensagem(alerta.getMensagem())
                .faturamentoAtual(alerta.getFaturamentoAtual())
                .limiteAnual(alerta.getLimiteAnual())
                .percentualUtilizado(alerta.getPercentualUtilizado())
                .lido(alerta.isLido())
                .criadoEm(alerta.getCriadoEm())
                .build();
    }
}
