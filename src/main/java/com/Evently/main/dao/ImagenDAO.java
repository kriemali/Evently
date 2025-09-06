package com.Evently.main.dao;

import com.Evently.main.Connect;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ImagenDAO {
    
    public static int buscarImagenPorContenido(byte[] imagen) {
        int id = 0;
        String sql = "SELECT id FROM IMAGEN WHERE contenido = ?";
        
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setBytes(1, imagen);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    id = rs.getInt("id");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error buscando imagen existente: " + e);
        }
        
        return id;
    }
    
    public static int insertarImagen(byte[] imagen) {
        // Primero buscar si la imagen ya existe
        int idExistente = buscarImagenPorContenido(imagen);
        
        if (idExistente > 0) {
            // La imagen ya existe, devolver su ID
            return idExistente;
        }
        
        // Si no existe, insertar nueva imagen
        int idcreado = 0;
        String sql = "INSERT INTO IMAGEN(contenido) VALUES (?)";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setBytes(1, imagen);

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("No se ha insertado la imagen, no se ha añadido ninguna fila");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    idcreado = generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println(e);
        }

        return idcreado;
    }

    public static byte[] getbyId(int id) {
        byte[] contenido = null;
        String sql = "SELECT contenido FROM IMAGEN WHERE id = ?";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    contenido = rs.getBytes("contenido");
                }
            }
        } catch (SQLException e) {
            System.out.println(e);
        }

        return contenido;
    }
}
