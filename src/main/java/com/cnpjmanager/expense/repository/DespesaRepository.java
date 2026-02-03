package com.cnpjmanager.expense.repository;

import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.expense.entity.Despesa;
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
 * Repositório de despesas.
 */
@Repository
public interface DespesaRepository extends JpaRepository<Despesa, Long> {

    Page<Despesa> findByCnpjAndAtivoTrue(Cnpj cnpj, Pageable pageable);

    List<Despesa> findByCnpjAndAtivoTrue(Cnpj cnpj);

    Optional<Despesa> findByIdAndCnpj(Long id, Cnpj cnpj);

    Optional<Despesa> findByIdAndCnpjAndAtivoTrue(Long id, Cnpj cnpj);

    @Query("SELECT d FROM Despesa d WHERE d.cnpj = :cnpj AND d.ativo = true " +
           "AND d.data BETWEEN :dataInicio AND :dataFim ORDER BY d.data DESC")
    List<Despesa> findByCnpjAndPeriodo(Cnpj cnpj, LocalDate dataInicio, LocalDate dataFim);

    @Query("SELECT COALESCE(SUM(d.valor), 0) FROM Despesa d WHERE d.cnpj = :cnpj " +
           "AND d.ativo = true AND d.data BETWEEN :dataInicio AND :dataFim")
    BigDecimal sumByCnpjAndPeriodo(Cnpj cnpj, LocalDate dataInicio, LocalDate dataFim);

    @Query("SELECT COALESCE(SUM(d.valor), 0) FROM Despesa d WHERE d.cnpj = :cnpj " +
           "AND d.ativo = true AND YEAR(d.data) = :ano")
    BigDecimal sumByCnpjAndAno(Cnpj cnpj, int ano);

    @Query("SELECT COALESCE(SUM(d.valor), 0) FROM Despesa d WHERE d.cnpj = :cnpj " +
           "AND d.ativo = true AND YEAR(d.data) = :ano AND MONTH(d.data) = :mes")
    BigDecimal sumByCnpjAndAnoAndMes(Cnpj cnpj, int ano, int mes);
}
