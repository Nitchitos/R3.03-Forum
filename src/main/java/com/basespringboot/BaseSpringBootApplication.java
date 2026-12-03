package com.basespringboot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BaseSpringBootApplication {

    public static void main(String[] args) {
        // @Bean 
        // CommandLineRunner // Pour ajouter de la data dès le lancement de l'application
        SpringApplication.run(BaseSpringBootApplication.class, args);
    }

}

