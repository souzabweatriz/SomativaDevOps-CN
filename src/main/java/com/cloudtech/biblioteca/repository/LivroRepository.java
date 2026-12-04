package com.cloudtech.biblioteca.repository;

import com.cloudtech.biblioteca.models.Livro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LivroRepository extends JpaRepository<Livro, Long> {
}
