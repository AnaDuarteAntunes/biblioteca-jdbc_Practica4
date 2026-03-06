package com.example.repository;

import com.example.model.Libro;

import java.util.List;
import java.util.Optional;

public interface LibroRepository {
    List<Libro> findAll();
    Optional<Libro> findById(int id);
    int insert(Libro libro);
    boolean update(Libro libro);
    boolean deleteById(int id);
    List<Libro> searchByTitulo(String texto);
}