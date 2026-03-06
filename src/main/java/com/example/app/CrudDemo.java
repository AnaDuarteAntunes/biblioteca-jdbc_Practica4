package com.example.app;

import com.example.model.Libro;
import com.example.repository.LibroRepository;
import com.example.repository.jdbc.JdbcLibroRepository;
import com.example.service.LibroService;

public class CrudDemo {
    public static void main(String[] args) {
        LibroRepository repo = new JdbcLibroRepository();
        LibroService service = new LibroService(repo);

        System.out.println("=== LISTADO ===");
        service.listar().forEach(System.out::println);

        System.out.println("\n=== ALTA ===");
        Libro nuevo = new Libro("Clean Code", "9780132350884-X", 2008, true);
        int id = service.alta(nuevo);
        System.out.println("Creado: " + nuevo);

        System.out.println("\n=== VER DETALLE ===");
        System.out.println(service.verDetalle(id));

        System.out.println("\n=== MARCAR NO DISPONIBLE ===");
        service.marcarNoDisponible(id);
        System.out.println(service.verDetalle(id));

        System.out.println("\n=== SEARCH BY TITULO ===");
        service.buscarPorTitulo("Harry").forEach(System.out::println);

        System.out.println("\n=== BORRAR ===");
        service.borrar(id);

        System.out.println("\n=== LISTADO FINAL ===");
        service.listar().forEach(System.out::println);
    }
}