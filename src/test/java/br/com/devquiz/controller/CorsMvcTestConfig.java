package br.com.devquiz.controller;

import br.com.devquiz.config.CorsProperties;
import br.com.devquiz.config.WebConfig;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

import java.util.List;

@TestConfiguration
@Import(WebConfig.class)
class CorsMvcTestConfig {
    @Bean
    CorsProperties corsProperties() {
        return new CorsProperties(List.of("http://localhost:*", "http://127.0.0.1:*"));
    }
}
