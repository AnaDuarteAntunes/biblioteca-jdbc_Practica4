package com.example.service;

import com.example.model.Libro;
import com.example.repository.LibroRepository;

import java.util.List;

public class LibroService {

    private final LibroRepository repo;

    public LibroService(LibroRepository repo) {
        this.repo = repo;
    }

    public List<Libro> listar() {
        return repo.findAll();
    }

    public Libro verDetalle(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe libro con id=" + id));
    }

    public int alta(Libro libro) {
        if (libro.getTitulo() == null || libro.getTitulo().isBlank()) {
            throw new IllegalArgumentException("Título obligatorio");
        }

        if (libro.getIsbn() == null || libro.getIsbn().isBlank()) {
            throw new IllegalArgumentException("ISBN obligatorio");
        }

        return repo.insert(libro);
    }

    public void marcarNoDisponible(int id) {
        Libro libro = verDetalle(id);
        libro.setDisponible(false);

        boolean ok = repo.update(libro);
        if (!ok) {
            throw new IllegalStateException("No se pudo actualizar id=" + id);
        }
    }

    public void borrar(int id) {
        boolean ok = repo.deleteById(id);
        if (!ok) {
            throw new IllegalArgumentException("No existe id=" + id);
        }
    }

    public List<Libro> buscarPorTitulo(String texto) {
        return repo.searchByTitulo(texto);
    }
}