package com.cnpjmanager.alert.repository;

import com.cnpjmanager.alert.entity.Alerta;
import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.domain.enums.TipoAlerta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositório de alertas.
 */
@Repository
public interface AlertaRepository extends JpaRepository<Alerta, Long> {

    Page<Alerta> findByCnpjAndAtivoTrueOrderByCriadoEmDesc(Cnpj cnpj, Pageable pageable);

    List<Alerta> findByCnpjAndAtivoTrueOrderByCriadoEmDesc(Cnpj cnpj);

    List<Alerta> findByCnpjAndLidoFalseAndAtivoTrueOrderByCriadoEmDesc(Cnpj cnpj);

    Optional<Alerta> findByIdAndCnpj(Long id, Cnpj cnpj);

    @Query("SELECT a FROM Alerta a WHERE a.cnpj = :cnpj AND a.tipo = :tipo " +
           "AND a.ativo = true AND YEAR(a.criadoEm) = :ano")
    Optional<Alerta> findByCnpjAndTipoAndAno(Cnpj cnpj, TipoAlerta tipo, int ano);

    @Query("SELECT COUNT(a) FROM Alerta a WHERE a.cnpj = :cnpj AND a.lido = false AND a.ativo = true")
    int countNaoLidos(Cnpj cnpj);
}
