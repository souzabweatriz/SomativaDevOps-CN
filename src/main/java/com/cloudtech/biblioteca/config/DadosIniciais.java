package com.cloudtech.biblioteca.config;

import com.cloudtech.biblioteca.models.Livro;
import com.cloudtech.biblioteca.repository.LivroRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DadosIniciais {

    // Popula o banco H2 com alguns livros ao iniciar a aplicação
    @Bean
    CommandLineRunner carregarLivros(LivroRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Livro("Introdução à Programação", "João Silva", "Tech Books", 2022, "Tecnologia", "Disponível"));
                repository.save(new Livro("Redes de Computadores", "Carlos Mendes", "Net Books", 2021, "Redes", "Disponível"));
            }
        };
    }
}
