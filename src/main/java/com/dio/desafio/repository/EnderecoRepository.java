package com.dio.desafio.repository;

import com.dio.desafio.model.Endereco;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository para Endereco - Strategy de Persistência
 * PK = CEP (String) - chave natural da API ViaCEP
 * Padrão: Strategy
 */
@Repository
public interface EnderecoRepository extends CrudRepository<Endereco, String> {
}