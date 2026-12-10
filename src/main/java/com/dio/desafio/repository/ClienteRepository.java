package com.dio.desafio.repository;

import com.dio.desafio.model.Cliente;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository para Cliente - Strategy de Persistência
 * Spring Data JPA gera implementação automática em runtime
 * Padrão: Strategy (interface = contrato, Spring = provider concreto)
 */
@Repository
public interface ClienteRepository extends CrudRepository<Cliente, Long> {
}