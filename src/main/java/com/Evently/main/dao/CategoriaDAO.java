package com.Evently.main.dao;

import com.Evently.main.Connect;
import com.Evently.main.bo.Categoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {
    public static int insert(Categoria categoria) {
        String sql = "INSERT INTO CATEGORIA(nombre) VALUES (?)";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, categoria.getNombre());
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Get the generated ID
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
            return 0;
        } catch (SQLException e) {
            System.out.println("Error CategoriaDAO.insert: " + e);
            return 0;
        }
    }

    public static Categoria getById(int id) {
        Categoria categoria = null;
        String sql = "SELECT * FROM CATEGORIA WHERE id = ?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    categoria = new Categoria(rs.getInt("id"), rs.getString("nombre"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error CategoriaDAO.getById: " + e);
        }
        return categoria;
    }

    public static boolean update(Categoria categoria) {
        String sql = "UPDATE CATEGORIA SET nombre = ? WHERE id = ?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, categoria.getNombre());
            stmt.setInt(2, categoria.getId());
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.out.println("Error CategoriaDAO.update: " + e);
            return false;
        }
    }

    public static boolean delete(int id) {
        try (Connection conn = Connect.getConnection()) {
            // Primero borrar todas las relaciones con eventos
            String sqlEventoCategoria = "DELETE FROM EVENTO_CATEGORIA WHERE categoria_id = ?";
            try (PreparedStatement stmtEventoCategoria = conn.prepareStatement(sqlEventoCategoria)) {
                stmtEventoCategoria.setInt(1, id);
                stmtEventoCategoria.executeUpdate();
            }
            
            // Luego borrar la categoría
            String sqlCategoria = "DELETE FROM CATEGORIA WHERE id = ?";
            try (PreparedStatement stmtCategoria = conn.prepareStatement(sqlCategoria)) {
                stmtCategoria.setInt(1, id);
                int affectedRows = stmtCategoria.executeUpdate();
                return affectedRows > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error CategoriaDAO.delete: " + e);
            return false;
        }
    }

    public static List<Categoria> buscador(String cadena) {
        List<Categoria> categorias = new ArrayList<>();
        
        try (Connection conn = Connect.getConnection()) {
            String sql;
            PreparedStatement stmt;
            
            if (cadena == null || cadena.trim().isEmpty()) {
                // Si la cadena está vacía, devolver todas las categorías
                sql = "SELECT * FROM CATEGORIA ORDER BY nombre";
                stmt = conn.prepareStatement(sql);
            } else {
                // Buscar categorías que coincidan con la cadena (case-insensitive)
                sql = "SELECT * FROM CATEGORIA WHERE UPPER(nombre) LIKE UPPER(?) ORDER BY nombre";
                stmt = conn.prepareStatement(sql);
                stmt.setString(1, "%" + cadena.trim() + "%");
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Categoria categoria = new Categoria(rs.getInt("id"), rs.getString("nombre"));
                    categorias.add(categoria);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error CategoriaDAO.buscador: " + e);
        }
        
        return categorias;
    }
}
