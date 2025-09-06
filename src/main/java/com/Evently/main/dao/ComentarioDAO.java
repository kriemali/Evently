package com.Evently.main.dao;

import com.Evently.main.Connect;
import com.Evently.main.bo.Comentario.Comentario;
import com.Evently.main.bo.Comentario.ComentarioLikes;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ComentarioDAO {
    public static int insertComentario(Comentario comentario) {
        String sql = "INSERT INTO COMENTARIO(autor,publicacion,contenido) VALUES (?,?,?)";
        int idcreado = 0;
        try (Connection conn = Connect.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, comentario.getAutor());
            stmt.setInt(2, comentario.getPublicacion());
            stmt.setString(3, comentario.getContenido());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("No se ha insertado el comentario, no se ha devuelto una fila nueva");
            }
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    idcreado = generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error: ComentarioDAO: " + e);
        }
        return (idcreado);
    }

    public static Comentario getbyId(int id) {
        Comentario comentario = null;
        String sql = "SELECT id,autor,publicacion,contenido,f_creacion FROM COMENTARIO WHERE id=?";
        try (Connection conn = Connect.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    comentario = new Comentario(
                            rs.getInt("id"),
                            rs.getInt("autor"),
                            rs.getInt("publicacion"),
                            rs.getString("contenido"),
                            rs.getTimestamp("f_creacion")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error ComentarioDAO:" + e);
        }
        return comentario;
    }

    public static boolean deletebyId(int id) {
        try (Connection conn = Connect.getConnection()) {
            // Primero borrar todos los likes del comentario
            String sqlDeleteLikes = "DELETE FROM COMENTARIO_LIKES WHERE comentario_id = ?";
            try (PreparedStatement stmtDeleteLikes = conn.prepareStatement(sqlDeleteLikes)) {
                stmtDeleteLikes.setInt(1, id);
                stmtDeleteLikes.executeUpdate(); // No necesitamos verificar el resultado aquí
            }
            
            // Luego borrar el comentario
            String sqlDeleteComentario = "DELETE FROM COMENTARIO WHERE id = ?";
            try (PreparedStatement stmtDeleteComentario = conn.prepareStatement(sqlDeleteComentario)) {
                stmtDeleteComentario.setInt(1, id);
                int affectedRows = stmtDeleteComentario.executeUpdate();
                return affectedRows > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error ComentarioDAO.deletebyId: " + e);
            return false;
        }
    }

    public static boolean updatebyId(int id, Map<String, Object> CamposActualizar) {
        if (CamposActualizar.isEmpty()) {
            return false; // No hay campos para actualizar
        }

        StringBuilder query = new StringBuilder("UPDATE COMENTARIO SET ");
        List<Object> values = new ArrayList<>();

        for (Map.Entry<String, Object> entry : CamposActualizar.entrySet()) {
            query.append(entry.getKey()).append(" = ?, ");
            values.add(entry.getValue());
        }

        // Eliminar la última coma y agregar la condición WHERE
        query.setLength(query.length() - 2);
        query.append(" WHERE id = ?");
        values.add(id);

        try (Connection conn = Connect.getConnection(); PreparedStatement stmt = conn.prepareStatement(query.toString())) {

            // Asignar valores dinámicos al `PreparedStatement`
            for (int i = 0; i < values.size(); i++) {
                stmt.setObject(i + 1, values.get(i));
            }

            return stmt.executeUpdate() > 0; // Retorna `true` si la actualización fue exitosa
        } catch (SQLException e) {
            System.out.println("Error ComentarioDAO: " + e);
            return false;
        }
    }

    public static List<Integer> getbyAutor(int idAutor) {
        List<Integer> comentariosList = new ArrayList<>();
        String sql = "SELECT id FROM COMENTARIO WHERE autor = ?";

        try (Connection conn = Connect.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idAutor);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    comentariosList.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error ComentarioDAO: " + e);
        }

        return comentariosList;
    }

    public static List<Integer> getbyPublicacion(int idPublicacion) {
        List<Integer> comentariosList = new ArrayList<>();
        String sql = "SELECT id FROM COMENTARIO WHERE publicacion = ?";

        try (Connection conn = Connect.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idPublicacion);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    comentariosList.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error ComentarioDAO: " + e);
        }

        return comentariosList;
    }

    public static boolean likeado(Integer idcomentario, Integer idusuario){
        boolean likeado = false;

        String sql = "SELECT * FROM COMENTARIO_LIKES WHERE comentario_id = ? AND usuario_id = ?";
        try (Connection conn = Connect.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idcomentario);
            stmt.setInt(2, idusuario);

            try (ResultSet rs = stmt.executeQuery()) {
                //Si existe una linea existe un Like de parte del usuario al comentario asi que likeado = true, en caso contrario likeado se queda en false
                if (rs.next()) {
                    likeado = true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error ComentarioDAO: " + e);
        }
        return likeado;
    }

    public static boolean DarLike(Integer idcomentario, Integer idusuario){
        String sql = "INSERT INTO COMENTARIO_LIKES (comentario_id, usuario_id) VALUES (?, ?)";
        try (Connection conn = Connect.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idcomentario);
            stmt.setInt(2, idusuario);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error ComentarioDAO: " + e);
            return false;
        }
    }

    public static boolean QuitarLike(Integer idcomentario, Integer idusuario){
        String sql = "DELETE FROM COMENTARIO_LIKES WHERE comentario_id = ? AND usuario_id = ?";
        try (Connection conn = Connect.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idcomentario);
            stmt.setInt(2, idusuario);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error ComentarioDAO: " + e);
            return false;
        }
    }

    public static List<ComentarioLikes> getLikesByComentario(int idComentario) {
        List<ComentarioLikes> likesList = new ArrayList<>();
        String sql = "SELECT * FROM COMENTARIO_LIKES WHERE comentario_id = ?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idComentario);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    likesList.add(new ComentarioLikes(
                        rs.getInt("comentario_id"),
                        rs.getInt("usuario_id")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error ComentarioDAO.getLikesByComentario: " + e);
        }
        return likesList;
    }
    
    public static List<Comentario> getAll() {
        List<Comentario> comentarios = new ArrayList<>();
        String sql = "SELECT * FROM COMENTARIO ORDER BY f_creacion DESC";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            System.out.println("DEBUG - Ejecutando consulta: " + sql);
            try (ResultSet rs = stmt.executeQuery()) {
                int count = 0;
                while (rs.next()) {
                    count++;
                    comentarios.add(new Comentario(
                        rs.getInt("id"),
                        rs.getInt("autor"),
                        rs.getInt("publicacion"),
                        rs.getString("contenido"),
                        rs.getTimestamp("f_creacion")
                    ));
                }
                System.out.println("DEBUG - ComentarioDAO.getAll() encontró " + count + " registros");
            }
        } catch (SQLException e) {
            System.out.println("Error ComentarioDAO.getAll: " + e);
            e.printStackTrace();
        }
        return comentarios;
    }
    
}
