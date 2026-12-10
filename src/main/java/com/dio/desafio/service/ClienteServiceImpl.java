package com.dio.desafio.service;

import com.dio.desafio.client.ViaCepClient;
import com.dio.desafio.model.Cliente;
import com.dio.desafio.model.Endereco;
import com.dio.desafio.repository.ClienteRepository;
import com.dio.desafio.repository.EnderecoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Implementação concreta do ClienteService - Concrete Strategy
 *
 * Padrões demonstrados:
 * - Strategy: Implementa interface ClienteService (contrato)
 * - Facade: Método público simples (inserir/atualizar) abstrai orquestração complexa:
 *   busca no banco → API externa (ViaCEP) → persistência → associação
 * - Singleton: Bean gerenciado pelo Spring (@Service = singleton por padrão)
 * - DRY: buscarOuCriarEndereco() reutilizado em inserir() e atualizar()
 */
@Service
@Transactional
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final EnderecoRepository enderecoRepository;
    private final ViaCepClient viaCepClient;

    public ClienteServiceImpl(ClienteRepository clienteRepository,
                              EnderecoRepository enderecoRepository,
                              ViaCepClient viaCepClient) {
        this.clienteRepository = clienteRepository;
        this.enderecoRepository = enderecoRepository;
        this.viaCepClient = viaCepClient;
    }

    @Override
    public Iterable<Cliente> buscarTodos() {
        return clienteRepository.findAll();
    }

    @Override
    public Optional<Cliente> buscarPorId(Long id) {
        return clienteRepository.findById(id);
    }

    @Override
    public Cliente inserir(Cliente cliente) {
        String cep = cliente.getEndereco().getCep();
        Endereco endereco = buscarOuCriarEndereco(cep);
        cliente.setEndereco(endereco);
        return clienteRepository.save(cliente);
    }

    @Override
    public Cliente atualizar(Long id, Cliente cliente) {
        Optional<Cliente> optional = clienteRepository.findById(id);
        if (optional.isEmpty()) {
            return null; // Ou lançar exceção customizada
        }

        Cliente existente = optional.get();

        if (cliente.getNome() != null) {
            existente.setNome(cliente.getNome());
        }

        if (cliente.getEndereco() != null && cliente.getEndereco().getCep() != null) {
            Endereco endereco = buscarOuCriarEndereco(cliente.getEndereco().getCep());
            existente.setEndereco(endereco);
        }

        return clienteRepository.save(existente);
    }

    @Override
    public void deletar(Long id) {
        clienteRepository.deleteById(id);
    }

    /**
     * Facade interna: abstrai complexidade de buscar endereço
     * Fluxo: Banco (cache) → Se não existe, ViaCEP API → Persiste → Retorna
     *
     * @param cep CEP a buscar
     * @return Endereco persistido (existente ou novo da ViaCEP)
     */
    private Endereco buscarOuCriarEndereco(String cep) {
        return enderecoRepository.findById(cep)
                .orElseGet(() -> enderecoRepository.save(viaCepClient.buscarPorCep(cep)));
    }
}