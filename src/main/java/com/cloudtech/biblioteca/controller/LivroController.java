package com.cloudtech.biblioteca.controller;

import java.util.List;

import com.cloudtech.biblioteca.models.Livro;
import com.cloudtech.biblioteca.repository.LivroRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/livros")
public class LivroController {

    private final LivroRepository repository;

    public LivroController(LivroRepository repository) {
        this.repository = repository;
    }

    // GET /livros -> lista todos os livros
    @GetMapping
    public List<Livro> listar() {
        return repository.findAll();
    }

    // GET /livros/{id} -> consulta um livro pelo ID (404 se não existir)
    @GetMapping("/{id}")
    public ResponseEntity<Livro> buscarPorId(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /livros/cadastrar -> cadastra um novo livro (201 Created)
    @PostMapping("/cadastrar")
    public ResponseEntity<Livro> cadastrar(@RequestBody Livro livro) {
        livro.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(livro));
    }

    // PUT /livros/alterar/{id} -> atualiza um livro existente (200 OK ou 404)
    @PutMapping("/alterar/{id}")
    public ResponseEntity<Livro> alterar(@PathVariable Long id, @RequestBody Livro dados) {
        return repository.findById(id)
                .map(livro -> {
                    livro.setTitulo(dados.getTitulo());
                    livro.setAutor(dados.getAutor());
                    livro.setEditora(dados.getEditora());
                    livro.setAno(dados.getAno());
                    livro.setCategoria(dados.getCategoria());
                    livro.setStatus(dados.getStatus());
                    return ResponseEntity.ok(repository.save(livro));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /livros/deletar/{id} -> remove um livro (204 No Content ou 404)
    @DeleteMapping("/deletar/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
