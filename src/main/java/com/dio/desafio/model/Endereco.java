package com.dio.desafio.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "enderecos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Endereco {

    @Id
    @Column(name = "cep", length = 9)
    private String cep;

    private String logradouro;
    private String complemento;
    private String bairro;
    private String localidade;  // Cidade
    private String uf;           // Estado
    private String ibge;
    private String gia;
    private String ddd;
    private String siafi;
}