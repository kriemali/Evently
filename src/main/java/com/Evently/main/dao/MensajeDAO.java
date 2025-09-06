package com.Evently.main.dao;

import com.Evently.main.Connect;
import com.Evently.main.bo.Mensaje;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MensajeDAO {
    public static int insertMensaje(Mensaje mensaje) {
        int idcreado = 0;
        String sql = "INSERT INTO MENSAJE(emisor,receptor,contenido) VALUES (?,?,?)";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, mensaje.getEmisor());
            stmt.setInt(2, mensaje.getReceptor());
            stmt.setString(3, mensaje.getContenido());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("No se ha insertado el mensaje, no se ha añadido ninguna fila");
            }
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    idcreado = generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error MensajeDAO: " + e);
        }
        return idcreado;
    }

    public static Mensaje getbyId(int id) {
        Mensaje mensaje = null;
        String sql = "SELECT * FROM MENSAJE WHERE id=?";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    mensaje = new Mensaje(
                            rs.getInt("id"),
                            rs.getInt("emisor"),
                            rs.getInt("receptor"),
                            rs.getString("contenido"),
                            rs.getTimestamp("fecha"),
                            rs.getBoolean("editado")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error MensajeDAO: " + e);
            mensaje = new Mensaje(0, 0, 0, null, null, false);
        }
        return mensaje;
    }

    public static List<Mensaje> getConversacion(int emisor, int receptor) {
        List<Mensaje> mensajes = new ArrayList<>();
        String sql = "SELECT * FROM MENSAJE WHERE (emisor = ? AND receptor = ?) OR (emisor = ? AND receptor = ?) ORDER BY fecha DESC";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, emisor);
            stmt.setInt(2, receptor);
            stmt.setInt(3, receptor);
            stmt.setInt(4, emisor);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Mensaje mensaje = new Mensaje(
                            rs.getInt("id"),
                            rs.getInt("emisor"),
                            rs.getInt("receptor"),
                            rs.getString("contenido"),
                            rs.getTimestamp("fecha"),
                            rs.getBoolean("editado")
                    );
                    mensajes.add(mensaje);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error MensajeDAO: " + e);
        }
        return mensajes;
    }

    public static boolean deleteAll(int idUsuario) {
        String sql = "DELETE FROM MENSAJE WHERE emisor = ? OR receptor = ?;";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);
            stmt.setInt(2, idUsuario);
            return stmt.executeUpdate() > 0; // Devuelve `true` si se eliminó al menos una fila.
        } catch (SQLException e) {
            System.out.println("Error MensajeDAO: " + e);
            return false;
        }
    }

    public static List<Integer> Mensajeria(int idusuario) {
        List<Integer> mensajes = new ArrayList<>();
        String sql = "SELECT id FROM MENSAJE WHERE emisor = ? OR receptor = ? ORDER BY fecha DESC";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idusuario);
            stmt.setInt(2, idusuario);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    mensajes.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error MensajeDAO: " + e);
        }

        return mensajes;
    }
    //modifica texto y pone editado=true
    public static boolean updatebyId(int id, String nuevomensaje) {
        String query = "UPDATE MENSAJE SET contenido = ?, editado = TRUE WHERE id = ?";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, nuevomensaje);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0; // Retorna `true` si la actualización fue exitosa
        } catch (SQLException e) {
            System.out.println("Error MensajeDAO: " + e);
            return false;
        }
    }
}
