package com.dio.desafio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Aplicação principal - Design Patterns com Spring Boot
 *
 * Padrões demonstrados:
 * - Singleton: Beans gerenciados pelo Spring IoC (@Service, @Repository, @Component, @RestController)
 * - Strategy: Interfaces de Service/Repository com implementações injetáveis
 * - Facade: Controller (HTTP), Service (domínio), FeignClient (externo) - camadas de fachada
 *
 * @author Venilton (DIO) - Adaptado para desafio de projeto
 */
@SpringBootApplication
@EnableFeignClients
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}