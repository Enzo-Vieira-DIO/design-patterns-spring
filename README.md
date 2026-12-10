# Design Patterns com Spring Boot

API REST demonstrando **padrões de projeto (GoF)** aplicados com **Spring Framework**:

- **Singleton** → Beans gerenciados pelo Spring IoC
- **Strategy** → Interfaces de Service/Repository com implementações injetáveis
- **Facade** → Controller (HTTP), Service (domínio), FeignClient (externo)

---

## 👨‍💻 Autor

**Enzo Vieira**  
Estudante de Análise e Desenvolvimento de Sistemas (Tecnólogo) — 5º semestre — UniBF  
São Paulo, Brasil

[![LinkedIn](https://img.shields.io/badge/LinkedIn-0077B5?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/enzovieiratrabalho/)
[![GitHub](https://img.shields.io/badge/GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/Enzo-Vieira-DIO)
[![Email](https://img.shields.io/badge/Email-D14836?style=for-the-badge&logo=gmail&logoColor=white)](mailto:enzovieiratrabalho@gmail.com)

---

## 🏷️ Projeto

Desenvolvido como parte da **Formação Java Developer** — **Digital Innovation One (DIO)**  
Módulo: *Design Patterns com Java: Dos Clássicos (GoF) ao Spring Framework*

---

## 🛠️ Tech Stack

| Linguagens | Java 11 |
|---|---|
| Framework | Spring Boot 2.7.18 |
| API REST | Spring Web (`@RestController`) |
| Persistência | Spring Data JPA + Hibernate |
| Banco | H2 (em memória, zero config) |
| Cliente HTTP | OpenFeign (ViaCEP API) |
| Documentação | SpringDoc OpenAPI (Swagger UI) |
| Validação | Bean Validation (`@Valid`) |
| Boilerplate | Lombok (`@Data`, `@Builder`, etc.) |
| Build | Maven 3.6+ |
| Versionamento | Git + GitHub |

---

### 1. Singleton (Spring IoC)
**Onde**: Todos os beans (`@Service`, `@Repository`, `@Component`, `@RestController`, `@FeignClient`)

```java
@Service  // ← Singleton por padrão
public class ClienteServiceImpl implements ClienteService { ... }

@Repository  // ← Singleton por padrão
public interface ClienteRepository extends CrudRepository<Cliente, Long> { }
```

> Spring gerencia ciclo de vida → **uma instância por bean** no container IoC.  
> Injeção via `@Autowired`/construtor sempre retorna a **mesma instância**.

---

### 2. Strategy
**Contrato**: `ClienteService` (interface)  
**Implementação concreta**: `ClienteServiceImpl` (injetada onde a interface é necessária)

```java
public interface ClienteService {  // Strategy Contract
    Cliente inserir(Cliente cliente);
    // ...
}

@Service  // Concrete Strategy
public class ClienteServiceImpl implements ClienteService { ... }
```

**Repository como Strategy de Persistência**:
```java
@Repository
public interface ClienteRepository extends CrudRepository<Cliente, Long> { }
// Spring Data JPA gera implementação automática em runtime
```

---

### 3. Facade (3 Camadas)

| Camada | Classe | Responsabilidade |
| --- | --- | --- |
| **HTTP Facade** | `ClienteController` | JSON/HTTP simples → delega para Service |
| **Domain Facade** | `ClienteServiceImpl` | Orquestra regras: banco → API externa → persistência |
| **External Facade** | `ViaCepClient` | Interface Java simples abstrai HTTP/JSON sobre ViaCEP |

**Exemplo - Facade Interna no Service**:
```java
// Interface SIMPLES para o cliente
public Cliente inserir(Cliente cliente) {
    String cep = cliente.getEndereco().getCep();
    Endereco endereco = buscarOuCriarEndereco(cep);  // Facade: abstrai complexidade
    cliente.setEndereco(endereco);
    return clienteRepository.save(cliente);
}

// Complexidade ESCONDIDA aqui:
private Endereco buscarOuCriarEndereco(String cep) {
    return enderecoRepository.findById(cep)           // 1. Busca no banco (cache)
            .orElseGet(() -> enderecoRepository.save( // 2. Se não tem → ViaCEP API
                    viaCepClient.buscarPorCep(cep))); // 3. Persiste → 4. Retorna
}
```

---

## Estrutura do Projeto

```
src/main/java/com/dio/desafio/
├── Application.java                 # Main + @EnableFeignClients
├── model/
│   ├── Cliente.java                 # Entidade JPA (id, nome, endereco)
│   └── Endereco.java                # Entidade JPA (PK = CEP)
├── repository/
│   ├── ClienteRepository.java       # Strategy: CrudRepository<Cliente, Long>
│   └── EnderecoRepository.java      # Strategy: CrudRepository<Endereco, String>
├── service/
│   ├── ClienteService.java          # Strategy Contract (interface)
│   └── ClienteServiceImpl.java      # Concrete Strategy + Facade interna
├── client/
│   └── ViaCepClient.java            # Facade HTTP (Feign)
└── controller/
    └── ClienteController.java       # Facade HTTP (REST + Swagger)
```

---

## Como Rodar

### Pré-requisitos
- Java 11+
- Maven 3.6+

### Executar
```bash
# Clone o repositório
git clone <seu-repo>
cd design-patterns-spring

# Compilar e rodar
mvn spring-boot:run
```

### Acessar
| Recurso | URL |
| --- | --- |
| **API Base** | http://localhost:8080/clientes |
| **Swagger UI** | http://localhost:8080/swagger-ui.html |
| **H2 Console** | http://localhost:8080/h2-console (se habilitado) |

---

## Endpoints da API

| Método | Endpoint | Descrição |
| --- | --- | --- |
| `GET` | `/clientes` | Listar todos |
| `GET` | `/clientes/{id}` | Buscar por ID |
| `POST` | `/clientes` | Inserir (apenas `nome` + `endereco.cep`) |
| `PUT` | `/clientes/{id}` | Atualizar |
| `DELETE` | `/clientes/{id}` | Remover |

### Exemplo: Inserir Cliente
```bash
curl -X POST http://localhost:8080/clientes \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "João Silva",
    "endereco": { "cep": "01001-000" }
  }'
```

**Response** (endereço enriquecido automaticamente via ViaCEP):
```json
{
  "id": 1,
  "nome": "João Silva",
  "endereco": {
    "cep": "01001-000",
    "logradouro": "Praça da Sé",
    "complemento": "lado ímpar",
    "bairro": "Sé",
    "localidade": "São Paulo",
    "uf": "SP",
    "ibge": "3550308",
    "gia": "1004",
    "ddd": "11",
    "siafi": "7107"
  }
}
```

> **Facade em ação**: Cliente envia **2 campos** → Recebe **endereço completo** (11 campos).

---

## Design Decisions

| Decisão | Justificativa |
| --- | --- |
| **PK de Endereco = CEP** | Chave natural da ViaCEP; evita duplicatas; clientes no mesmo CEP compartilham endereço |
| **H2 em memória** | Zero config; foco no padrão, não na infra |
| **Feign Client** | Facade declarativa; mesmas anotações do Spring Web; conversão automática JSON↔Objeto |
| **`orElseGet` lazy** | Evita chamada desnecessária à API externa se endereço já existe no banco |
| **Injeção por construtor** | Imutabilidade; testabilidade; falha rápida se dependência faltar |
| **`@Transactional` no Service** | Garante atomicidade das operações compostas |

---

## Testes (Sugestão de Evolução)

```bash
# Rodar testes
mvn test
```

**Cenários sugeridos para implementar**:
- `ClienteServiceTest`: Mock `ViaCepClient` + `Repository` → testar lógica de enriquecimento
- `ClienteControllerTest`: `@WebMvcTest` + `MockMvc` → testar endpoints HTTP
- `ViaCepClientTest`: `@SpringBootTest` + WireMock → testar integração Feign

---

## Referências

- **Curso DIO**: [Formação Java Developer - Design Patterns](https://web.dio.me/project/explorando-padroes-de-projetos-na-pratica-com-java)
- **Repositório Base Java Puro**: `digitalinnovationone/lab-padroes-projeto-java`
- **Repositório Base Spring**: `digitalinnovationone/lab-padroes-projeto-spring`
- **GoF Book**: *Design Patterns: Elements of Reusable Object-Oriented Software*
- **Refactoring Guru**: https://refactoring.guru/design-patterns/java

---

## Licença

Projeto educacional - DIO (Digital Innovation One)  
Livre para estudo, fork e evolução.