package com.dio.desafio.client;

import com.dio.desafio.model.Endereco;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign Client para API ViaCEP - Facade HTTP Declarativa
 *
 * Padrão: Facade
 * - Interface Java simples abstrai complexidade HTTP/JSON
 * - Mesmas anotações do Spring Web (@GetMapping, @PathVariable)
 * - Conversão automática JSON → Endereco (Jackson)
 * - Integração nativa com Spring IoC (@Autowired direto no Service)
 *
 * URL Base: https://viacep.com.br/ws
 * Exemplo: GET /01001-000/json → Endereco completo
 */
@FeignClient(name = "viacep", url = "https://viacep.com.br/ws")
public interface ViaCepClient {

    @GetMapping(value = "/{cep}/json")
    Endereco buscarPorCep(@PathVariable("cep") String cep);
}