package br.com.devquiz;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.PropertySource;

@SpringBootApplication
@ConfigurationPropertiesScan
@PropertySource(value = "File:.env", ignoreResourceNotFound = true)
public class DevQuizApplication {

    public static void main(String[] args) {
        SpringApplication.run(DevQuizApplication.class, args);
    }
}
