package com.cnpjmanager.timeline.controller;

import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.cnpj.service.CnpjService;
import com.cnpjmanager.domain.enums.TipoEvento;
import com.cnpjmanager.security.SecurityUtils;
import com.cnpjmanager.timeline.dto.EventoTimelineResponse;
import com.cnpjmanager.timeline.service.TimelineService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller da timeline contábil.
 */
@RestController
@RequestMapping("/api/cnpjs/{cnpjId}/timeline")
public class TimelineController {

    private final TimelineService timelineService;
    private final CnpjService cnpjService;
    private final SecurityUtils securityUtils;

    public TimelineController(TimelineService timelineService,
                              CnpjService cnpjService,
                              SecurityUtils securityUtils) {
        this.timelineService = timelineService;
        this.cnpjService = cnpjService;
        this.securityUtils = securityUtils;
    }

    /**
     * GET /api/cnpjs/{cnpjId}/timeline
     * Lista todos os eventos da timeline de um CNPJ (paginado).
     */
    @GetMapping
    public ResponseEntity<Page<EventoTimelineResponse>> listar(
            @PathVariable Long cnpjId,
            @PageableDefault(size = 20) Pageable pageable) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, securityUtils.getCurrentUser());
        Page<EventoTimelineResponse> response = timelineService.listarEventos(cnpj, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/cnpjs/{cnpjId}/timeline/periodo
     * Lista eventos da timeline por período.
     */
    @GetMapping("/periodo")
    public ResponseEntity<List<EventoTimelineResponse>> listarPorPeriodo(
            @PathVariable Long cnpjId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, securityUtils.getCurrentUser());
        List<EventoTimelineResponse> response = timelineService.listarEventosPorPeriodo(cnpj, inicio, fim);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/cnpjs/{cnpjId}/timeline/tipo/{tipo}
     * Lista eventos da timeline por tipo.
     */
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<Page<EventoTimelineResponse>> listarPorTipo(
            @PathVariable Long cnpjId,
            @PathVariable TipoEvento tipo,
            @PageableDefault(size = 20) Pageable pageable) {
        Cnpj cnpj = cnpjService.getCnpjByIdAndUser(cnpjId, securityUtils.getCurrentUser());
        Page<EventoTimelineResponse> response = timelineService.listarEventosPorTipo(cnpj, tipo, pageable);
        return ResponseEntity.ok(response);
    }
}
