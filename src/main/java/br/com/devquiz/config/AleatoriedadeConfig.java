package br.com.devquiz.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.SecureRandom;
import java.util.random.RandomGenerator;

@Configuration
public class AleatoriedadeConfig {

    /** Fonte de aleatoriedade compartilhada (thread-safe); facilita trocar por uma semente fixa em testes. */
    @Bean
    public RandomGenerator randomGenerator() {
        return new SecureRandom();
    }
}
