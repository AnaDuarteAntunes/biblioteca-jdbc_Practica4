package com.example.dao;

import com.example.db.Db;
import com.example.model.Libro;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LibroDao {

    // Helper: convierte una fila del ResultSet en un Libro
    private Libro mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String titulo = rs.getString("titulo");
        String isbn = rs.getString("isbn");
        Integer anio = (Integer) rs.getObject("anio"); // admite NULL
        boolean disponible = rs.getBoolean("disponible");
        return new Libro(id, titulo, isbn, anio, disponible);
    }

    // READ: listar todos
    public List<Libro> findAll() {
        String sql = "SELECT id, titulo, isbn, anio, disponible FROM libro ORDER BY id";
        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            List<Libro> libros = new ArrayList<>();
            while (rs.next()) {
                libros.add(mapRow(rs));
            }
            return libros;

        } catch (SQLException e) {
            throw new RuntimeException("Error leyendo libros", e);
        }
    }

    // READ: buscar por id
    public Optional<Libro> findById(int id) {
        String sql = "SELECT id, titulo, isbn, anio, disponible FROM libro WHERE id = ?";
        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error buscando libro por id=" + id, e);
        }
    }

    // CREATE: insertar y recuperar id generado
    public int insert(Libro libro) {
        String sql = "INSERT INTO libro (titulo, isbn, anio, disponible) VALUES (?,?,?,?)";
        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getIsbn());
            ps.setObject(3, libro.getAnio());
            ps.setBoolean(4, libro.isDisponible());

            int rows = ps.executeUpdate();
            if (rows != 1) {
                throw new SQLException("INSERT inesperado. Filas afectadas: " + rows);
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    libro.setId(id);
                    return id;
                }
                throw new SQLException("No se devolvió id generado (getGeneratedKeys vacío)");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error insertando libro", e);
        }
    }

    // UPDATE: actualizar por id
    public boolean update(Libro libro) {
        if (libro.getId() == null) {
            throw new IllegalArgumentException("No se puede UPDATE sin id. ¿Hiciste insert primero?");
        }

        String sql = "UPDATE libro SET titulo=?, isbn=?, anio=?, disponible=? WHERE id=?";
        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getIsbn());
            ps.setObject(3, libro.getAnio());
            ps.setBoolean(4, libro.isDisponible());
            ps.setInt(5, libro.getId());

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando libro id=" + libro.getId(), e);
        }
    }

    // DELETE: borrar por id
    public boolean deleteById(int id) {
        String sql = "DELETE FROM libro WHERE id=?";
        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException("Error borrando libro id=" + id, e);
        }
    }

    // SEARCH: buscar libros por texto en el título
    public List<Libro> searchByTitulo(String texto) {
        String sql = "SELECT id, titulo, isbn, anio, disponible " +
                "FROM libro " +
                "WHERE LOWER(titulo) LIKE ? " +
                "ORDER BY id";

        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            // Convertimos el texto a minúsculas y añadimos % para buscar coincidencias
            // parciales
            ps.setString(1, "%" + texto.toLowerCase() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                List<Libro> libros = new ArrayList<>();

                while (rs.next()) {
                    libros.add(mapRow(rs));
                }

                return libros;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error buscando libros por título", e);
        }
    }
}