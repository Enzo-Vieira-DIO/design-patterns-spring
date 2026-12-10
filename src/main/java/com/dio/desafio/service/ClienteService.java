package com.dio.desafio.service;

import com.dio.desafio.model.Cliente;

import java.util.Optional;

/**
 * Interface do Service - Strategy Contract
 * Define operações de negócio para Cliente
 * Implementação concreta injetada pelo Spring (Strategy Pattern)
 */
public interface ClienteService {

    Iterable<Cliente> buscarTodos();

    Optional<Cliente> buscarPorId(Long id);

    Cliente inserir(Cliente cliente);

    Cliente atualizar(Long id, Cliente cliente);

    void deletar(Long id);
}