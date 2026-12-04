package com.cloudtech.biblioteca.controller;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cloudtech.biblioteca.models.Livro;
import com.cloudtech.biblioteca.repository.LivroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class LivroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LivroRepository repository;

    private Livro livroSalvo;

    @BeforeEach
    void prepararDados() {
        repository.deleteAll();
        livroSalvo = repository.save(new Livro("Redes de Computadores", "Carlos Mendes",
                "Net Books", 2021, "Redes", "Disponível"));
    }

    @Test
    @DisplayName("1. GET / retorna HTTP 200 e mensagem de boas-vindas")
    void paginaInicial() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem")
                        .value("Bem-vindo ao sistema de gerenciamento da Biblioteca CloudTech Solutions"));
    }

    @Test
    @DisplayName("2. GET /livros retorna a lista de livros e HTTP 200")
    void listarLivros() throws Exception {
        mockMvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].titulo").value("Redes de Computadores"));
    }

    @Test
    @DisplayName("3. POST /livros/cadastrar cadastra um livro e retorna HTTP 201")
    void cadastrarLivro() throws Exception {
        String json = """
                {
                  "titulo": "Banco de Dados para Iniciantes",
                  "autor": "Maria Souza",
                  "editora": "EduTech",
                  "ano": 2023,
                  "categoria": "Informática",
                  "status": "Disponível"
                }
                """;

        mockMvc.perform(post("/livros/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.titulo").value("Banco de Dados para Iniciantes"))
                .andExpect(jsonPath("$.status").value("Disponível"));
    }

    @Test
    @DisplayName("4. GET /livros/{id} retorna os dados do livro solicitado")
    void consultarPorId() throws Exception {
        mockMvc.perform(get("/livros/{id}", livroSalvo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(livroSalvo.getId()))
                .andExpect(jsonPath("$.titulo").value("Redes de Computadores"))
                .andExpect(jsonPath("$.autor").value("Carlos Mendes"));
    }

    @Test
    @DisplayName("5. PUT /livros/alterar/{id} atualiza as informações do livro")
    void alterarLivro() throws Exception {
        String json = """
                {
                  "titulo": "Banco de Dados Essencial",
                  "autor": "Maria Souza",
                  "editora": "EduTech",
                  "ano": 2024,
                  "categoria": "Banco de Dados",
                  "status": "Emprestado"
                }
                """;

        mockMvc.perform(put("/livros/alterar/{id}", livroSalvo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Banco de Dados Essencial"))
                .andExpect(jsonPath("$.ano").value(2024))
                .andExpect(jsonPath("$.status").value("Emprestado"));
    }

    @Test
    @DisplayName("6. GET /livros/{id} com ID inexistente retorna HTTP 404")
    void livroInexistente() throws Exception {
        mockMvc.perform(get("/livros/{id}", 9999))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("7. GET /documentacao retorna a lista de endpoints")
    void documentacao() throws Exception {
        mockMvc.perform(get("/documentacao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.endpoints").isArray())
                .andExpect(jsonPath("$.endpoints", hasItem("/livros/cadastrar")))
                .andExpect(jsonPath("$.endpoints", hasItem("/documentacao")));
    }

    @Test
    @DisplayName("8. DELETE /livros/deletar/{id} remove o livro e retorna HTTP 204")
    void deletarLivro() throws Exception {
        mockMvc.perform(delete("/livros/deletar/{id}", livroSalvo.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/livros/{id}", livroSalvo.getId()))
                .andExpect(status().isNotFound());
    }
}
