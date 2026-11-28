package br.uern.megafilmes;

import java.time.Clock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MegaFilmesApplication {

    public static void main(String[] args) {
        SpringApplication.run(MegaFilmesApplication.class, args);
    }

    /** Relogio injetavel: facilita testar regras que dependem da data atual. */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
