package com.cnpjmanager.client.repository;

import com.cnpjmanager.client.entity.Cliente;
import com.cnpjmanager.cnpj.entity.Cnpj;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositório de clientes.
 */
@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Page<Cliente> findByCnpjAndAtivoTrue(Cnpj cnpj, Pageable pageable);

    List<Cliente> findByCnpjAndAtivoTrue(Cnpj cnpj);

    Optional<Cliente> findByIdAndCnpj(Long id, Cnpj cnpj);

    Optional<Cliente> findByIdAndCnpjAndAtivoTrue(Long id, Cnpj cnpj);

    boolean existsByDocumentoAndCnpj(String documento, Cnpj cnpj);
}
