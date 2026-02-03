package com.cnpjmanager.revenue.repository;

import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.revenue.entity.Receita;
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
 * Repositório de receitas.
 */
@Repository
public interface ReceitaRepository extends JpaRepository<Receita, Long> {

    Page<Receita> findByCnpjAndAtivoTrue(Cnpj cnpj, Pageable pageable);

    List<Receita> findByCnpjAndAtivoTrue(Cnpj cnpj);

    Optional<Receita> findByIdAndCnpj(Long id, Cnpj cnpj);

    Optional<Receita> findByIdAndCnpjAndAtivoTrue(Long id, Cnpj cnpj);

    @Query("SELECT r FROM Receita r WHERE r.cnpj = :cnpj AND r.ativo = true " +
           "AND r.data BETWEEN :dataInicio AND :dataFim ORDER BY r.data DESC")
    List<Receita> findByCnpjAndPeriodo(Cnpj cnpj, LocalDate dataInicio, LocalDate dataFim);

    @Query("SELECT COALESCE(SUM(r.valor), 0) FROM Receita r WHERE r.cnpj = :cnpj " +
           "AND r.ativo = true AND r.data BETWEEN :dataInicio AND :dataFim")
    BigDecimal sumByCnpjAndPeriodo(Cnpj cnpj, LocalDate dataInicio, LocalDate dataFim);

    @Query("SELECT COALESCE(SUM(r.valor), 0) FROM Receita r WHERE r.cnpj = :cnpj " +
           "AND r.ativo = true AND YEAR(r.data) = :ano")
    BigDecimal sumByCnpjAndAno(Cnpj cnpj, int ano);

    @Query("SELECT COALESCE(SUM(r.valor), 0) FROM Receita r WHERE r.cnpj = :cnpj " +
           "AND r.ativo = true AND YEAR(r.data) = :ano AND MONTH(r.data) = :mes")
    BigDecimal sumByCnpjAndAnoAndMes(Cnpj cnpj, int ano, int mes);

    @Query("SELECT COUNT(DISTINCT MONTH(r.data)) FROM Receita r WHERE r.cnpj = :cnpj " +
           "AND r.ativo = true AND YEAR(r.data) = :ano AND r.valor > 0")
    int countMesesComFaturamento(Cnpj cnpj, int ano);
}
