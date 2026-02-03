package com.cnpjmanager.invoice.repository;

import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.domain.enums.TipoNotaFiscal;
import com.cnpjmanager.invoice.entity.NotaFiscal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repositório de notas fiscais.
 */
@Repository
public interface NotaFiscalRepository extends JpaRepository<NotaFiscal, Long> {

    Page<NotaFiscal> findByCnpjAndAtivoTrue(Cnpj cnpj, Pageable pageable);

    List<NotaFiscal> findByCnpjAndAtivoTrue(Cnpj cnpj);

    Optional<NotaFiscal> findByIdAndCnpj(Long id, Cnpj cnpj);

    Optional<NotaFiscal> findByIdAndCnpjAndAtivoTrue(Long id, Cnpj cnpj);

    @Query("SELECT nf FROM NotaFiscal nf WHERE nf.cnpj = :cnpj AND nf.ativo = true " +
           "AND nf.dataEmissao BETWEEN :dataInicio AND :dataFim ORDER BY nf.dataEmissao DESC")
    List<NotaFiscal> findByCnpjAndPeriodo(Cnpj cnpj, LocalDate dataInicio, LocalDate dataFim);

    Page<NotaFiscal> findByCnpjAndTipoAndAtivoTrue(Cnpj cnpj, TipoNotaFiscal tipo, Pageable pageable);

    @Query("SELECT COALESCE(SUM(nf.valor), 0) FROM NotaFiscal nf WHERE nf.cnpj = :cnpj " +
           "AND nf.ativo = true AND nf.tipo = :tipo AND YEAR(nf.dataEmissao) = :ano")
    BigDecimal sumByCnpjAndTipoAndAno(Cnpj cnpj, TipoNotaFiscal tipo, int ano);
}
