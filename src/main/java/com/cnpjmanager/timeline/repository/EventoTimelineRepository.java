package com.cnpjmanager.timeline.repository;

import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.domain.enums.TipoEvento;
import com.cnpjmanager.timeline.entity.EventoTimeline;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repositório de eventos da timeline.
 */
@Repository
public interface EventoTimelineRepository extends JpaRepository<EventoTimeline, Long> {

    Page<EventoTimeline> findByCnpjOrderByCriadoEmDesc(Cnpj cnpj, Pageable pageable);

    List<EventoTimeline> findByCnpjOrderByCriadoEmDesc(Cnpj cnpj);

    @Query("SELECT e FROM EventoTimeline e WHERE e.cnpj = :cnpj " +
           "AND CAST(e.criadoEm AS date) BETWEEN :dataInicio AND :dataFim " +
           "ORDER BY e.criadoEm DESC")
    List<EventoTimeline> findByCnpjAndPeriodo(Cnpj cnpj, LocalDate dataInicio, LocalDate dataFim);

    Page<EventoTimeline> findByCnpjAndTipoOrderByCriadoEmDesc(Cnpj cnpj, TipoEvento tipo, Pageable pageable);
}
