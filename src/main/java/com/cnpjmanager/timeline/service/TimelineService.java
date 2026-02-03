package com.cnpjmanager.timeline.service;

import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.domain.enums.TipoEvento;
import com.cnpjmanager.timeline.dto.EventoTimelineResponse;
import com.cnpjmanager.timeline.entity.EventoTimeline;
import com.cnpjmanager.timeline.repository.EventoTimelineRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço para gerenciamento da timeline contábil.
 */
@Service
public class TimelineService {

    private static final Logger logger = LoggerFactory.getLogger(TimelineService.class);

    private final EventoTimelineRepository eventoRepository;

    public TimelineService(EventoTimelineRepository eventoRepository) {
        this.eventoRepository = eventoRepository;
    }

    /**
     * Registra um evento na timeline.
     */
    @Transactional
    public void registrarEvento(Cnpj cnpj, TipoEvento tipo, String descricao, BigDecimal valor,
                                Long entidadeId, String entidadeTipo) {
        logger.debug("Registrando evento: {} para CNPJ: {}", tipo, cnpj.getId());

        EventoTimeline evento = EventoTimeline.builder()
                .cnpj(cnpj)
                .tipo(tipo)
                .descricao(descricao)
                .valor(valor)
                .entidadeId(entidadeId)
                .entidadeTipo(entidadeTipo)
                .build();

        eventoRepository.save(evento);
    }

    /**
     * Lista todos os eventos da timeline de um CNPJ.
     */
    @Transactional(readOnly = true)
    public Page<EventoTimelineResponse> listarEventos(Cnpj cnpj, Pageable pageable) {
        return eventoRepository.findByCnpjOrderByCriadoEmDesc(cnpj, pageable)
                .map(this::mapToResponse);
    }

    /**
     * Lista eventos por período.
     */
    @Transactional(readOnly = true)
    public List<EventoTimelineResponse> listarEventosPorPeriodo(Cnpj cnpj, LocalDate inicio, LocalDate fim) {
        return eventoRepository.findByCnpjAndPeriodo(cnpj, inicio, fim)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lista eventos por tipo.
     */
    @Transactional(readOnly = true)
    public Page<EventoTimelineResponse> listarEventosPorTipo(Cnpj cnpj, TipoEvento tipo, Pageable pageable) {
        return eventoRepository.findByCnpjAndTipoOrderByCriadoEmDesc(cnpj, tipo, pageable)
                .map(this::mapToResponse);
    }

    private EventoTimelineResponse mapToResponse(EventoTimeline evento) {
        return EventoTimelineResponse.builder()
                .id(evento.getId())
                .cnpjId(evento.getCnpj().getId())
                .tipo(evento.getTipo())
                .tipoDescricao(evento.getTipo().getDescricao())
                .descricao(evento.getDescricao())
                .valor(evento.getValor())
                .entidadeId(evento.getEntidadeId())
                .entidadeTipo(evento.getEntidadeTipo())
                .criadoEm(evento.getCriadoEm())
                .build();
    }
}
