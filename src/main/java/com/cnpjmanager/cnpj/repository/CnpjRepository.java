package com.cnpjmanager.cnpj.repository;

import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositório de CNPJs.
 */
@Repository
public interface CnpjRepository extends JpaRepository<Cnpj, Long> {

    Page<Cnpj> findByUserAndAtivoTrue(User user, Pageable pageable);

    List<Cnpj> findByUserAndAtivoTrue(User user);

    Optional<Cnpj> findByIdAndUser(Long id, User user);

    Optional<Cnpj> findByIdAndUserAndAtivoTrue(Long id, User user);

    boolean existsByCnpjAndUser(String cnpj, User user);

    @Query("SELECT c FROM Cnpj c WHERE c.user = :user AND c.cnpj = :cnpj AND c.id <> :excludeId")
    Optional<Cnpj> findByCnpjAndUserExcludingId(String cnpj, User user, Long excludeId);
}
