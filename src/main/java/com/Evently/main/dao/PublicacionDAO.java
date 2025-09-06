package com.Evently.main.dao;

import com.Evently.main.Connect;
import com.Evently.main.bo.Publicacion.Publicacion;
import com.Evently.main.bo.Publicacion.PublicacionLikes;
import com.Evently.main.bo.Publicacion.PublicacionImagen;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PublicacionDAO {
    public static int insert(Publicacion publicacion) {
        int idcreado = 0;
        String sql = "INSERT INTO PUBLICACION(autor,evento,contenido,f_creacion) VALUES (?,?,?,?)";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, publicacion.getAutor());
            stmt.setInt(2, publicacion.getEvento());
            stmt.setString(3, publicacion.getContenido());
            stmt.setObject(4, publicacion.getfcreacion());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("No se ha insertado la publicacion, no se ha devuelto una fila nueva");
            }
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    idcreado = generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error: PublicacionDAO: " + e);
        }
        return (idcreado);
    }

    public static Publicacion getbyId(int id) {
        Publicacion publicacion = null;
        String sql = "SELECT * FROM PUBLICACION WHERE id=?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    publicacion = new Publicacion(
                            rs.getInt("id"),
                            rs.getInt("autor"),
                            rs.getInt("evento"),
                            rs.getString("contenido"),
                            rs.getTimestamp("f_creacion")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO:" + e);
        }
        return publicacion;
    }

    public static boolean updatebyId(int id, Map<String, Object> CamposActualizar) {
        if (CamposActualizar.isEmpty()) {
            return false; // No hay campos para actualizar
        }

        StringBuilder query = new StringBuilder("UPDATE PUBLICACION SET ");
        List<Object> values = new ArrayList<>();

        for (Map.Entry<String, Object> entry : CamposActualizar.entrySet()) {
            query.append(entry.getKey()).append(" = ?, ");
            values.add(entry.getValue());
        }

        // Eliminar la última coma y agregar la condición WHERE
        query.setLength(query.length() - 2);
        query.append(" WHERE id = ?");
        values.add(id);

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query.toString())) {

            // Asignar valores dinámicos al `PreparedStatement`
            for (int i = 0; i < values.size(); i++) {
                stmt.setObject(i + 1, values.get(i));
            }

            return stmt.executeUpdate() > 0; // Retorna `true` si la actualización fue exitosa
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO: " + e);
            return false;
        }
    }

    public static boolean deletebyId(int id) {
        try (Connection conn = Connect.getConnection()) {
            // Primero borrar todos los likes de la publicación
            String sqlDeleteLikes = "DELETE FROM PUBLICACION_LIKES WHERE publicacion_id = ?";
            try (PreparedStatement stmtDeleteLikes = conn.prepareStatement(sqlDeleteLikes)) {
                stmtDeleteLikes.setInt(1, id);
                stmtDeleteLikes.executeUpdate(); // No necesitamos verificar el resultado aquí
            }
            
            // Luego borrar todas las imágenes de la publicación
            String sqlDeleteImagenes = "DELETE FROM PUBLICACION_IMAGEN WHERE publicacion_id = ?";
            try (PreparedStatement stmtDeleteImagenes = conn.prepareStatement(sqlDeleteImagenes)) {
                stmtDeleteImagenes.setInt(1, id);
                stmtDeleteImagenes.executeUpdate(); // No necesitamos verificar el resultado aquí
            }
            
            // Finalmente borrar la publicación
            String sqlDeletePublicacion = "DELETE FROM PUBLICACION WHERE id = ?";
            try (PreparedStatement stmtDeletePublicacion = conn.prepareStatement(sqlDeletePublicacion)) {
                stmtDeletePublicacion.setInt(1, id);
                int affectedRows = stmtDeletePublicacion.executeUpdate();
                return affectedRows > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO.deletebyId: " + e);
            return false;
        }
    }

    public static List<Integer> getbyAutor(int idAutor) {
        List<Integer> publicacionesList = new ArrayList<>();
        String sql = "SELECT id FROM PUBLICACION WHERE autor = ?";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idAutor);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    publicacionesList.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO: " + e);
        }

        return publicacionesList;
    }

    public static List<Integer> getMostRecentPublicaciones(Integer id) {
        List<Integer> publicacionesList = new ArrayList<>();
        String sql = "SELECT id FROM PUBLICACION WHERE autor=? ORDER BY f_creacion DESC";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    publicacionesList.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO: " + e);
        }
        return publicacionesList;

    }

    public static List<Integer> getbyEvento(int idevento) {
        List<Integer> publicacionesList = new ArrayList<>();
        String sql = "SELECT id FROM PUBLICACION WHERE evento = ?";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idevento);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    publicacionesList.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO: " + e);
        }

        return publicacionesList;
    }

    public static boolean likeado(Integer idpublicacion, Integer idusuario){
        boolean likeado = false;
        String sql = "SELECT * FROM PUBLICACION_LIKES WHERE publicacion_id = ? AND usuario_id = ?";
        try (Connection conn = Connect.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idpublicacion);
            stmt.setInt(2, idusuario);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    likeado = true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO: " + e);
        }
        return likeado;
    }

    public static boolean DarLike(Integer idpublicacion, Integer idusuario){
        String sql = "INSERT INTO PUBLICACION_LIKES (publicacion_id, usuario_id) VALUES (?, ?)";
        try (Connection conn = Connect.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idpublicacion);
            stmt.setInt(2, idusuario);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO: " + e);
            return false;
        }
    }

    public static boolean QuitarLike(Integer idpublicacion, Integer idusuario){
        String sql = "DELETE FROM PUBLICACION_LIKES WHERE publicacion_id = ? AND usuario_id = ?";
        try (Connection conn = Connect.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idpublicacion);
            stmt.setInt(2, idusuario);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO: " + e);
            return false;
        }
    }

    public static List<PublicacionLikes> getLikesByPublicacion(int idPublicacion) {
        List<PublicacionLikes> likesList = new ArrayList<>();
        String sql = "SELECT * FROM PUBLICACION_LIKES WHERE publicacion_id = ?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idPublicacion);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    likesList.add(new PublicacionLikes(
                        rs.getInt("publicacion_id"),
                        rs.getInt("usuario_id"),
                        rs.getTimestamp("fecha_like")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO.getLikesByPublicacion: " + e);
        }
        return likesList;
    }

    public static boolean addImagen(Integer publicacionId, Integer imagenId, Integer orden){
        String sql = "INSERT INTO PUBLICACION_IMAGEN(publicacion_id,imagen_id,orden) VALUES (?,?,?)";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, publicacionId);
            stmt.setInt(2, imagenId);
            stmt.setInt(3, orden);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO.addImagen: " + e);
            return false;
        }
    }

    public static boolean deleteImagen(Integer publicacionId, Integer imagenId){
        String sql = "DELETE FROM PUBLICACION_IMAGEN WHERE publicacion_id = ? AND imagen_id = ?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, publicacionId);
            stmt.setInt(2, imagenId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO.deleteImagen: " + e);
            return false;
        }
    }

    public static List<PublicacionImagen> getImagenes(Integer publicacion_id){
        List<PublicacionImagen> imagenes = new ArrayList<>();
        String sql = "SELECT publicacion_id, imagen_id, orden FROM PUBLICACION_IMAGEN WHERE publicacion_id = ? ORDER BY orden ASC";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, publicacion_id);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    imagenes.add(new PublicacionImagen(
                        rs.getInt("publicacion_id"),
                        rs.getInt("imagen_id"),
                        rs.getInt("orden")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO.getImagenes: " + e);
        }
        return imagenes;
    }

    public static boolean existePublicacionUsuarioEvento(Integer autorId, Integer eventoId) {
        String sql = "SELECT COUNT(*) FROM PUBLICACION WHERE autor = ? AND evento = ?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, autorId);
            stmt.setInt(2, eventoId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO.existePublicacionUsuarioEvento: " + e);
        }
        return false;
    }
    
    public static List<Publicacion> getAll() {
        List<Publicacion> publicaciones = new ArrayList<>();
        String sql = "SELECT * FROM PUBLICACION ORDER BY f_creacion DESC";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            System.out.println("DEBUG - Ejecutando consulta: " + sql);
            try (ResultSet rs = stmt.executeQuery()) {
                int count = 0;
                while (rs.next()) {
                    count++;
                    publicaciones.add(new Publicacion(
                        rs.getInt("id"),
                        rs.getInt("autor"),
                        rs.getInt("evento"),
                        rs.getString("contenido"),
                        rs.getTimestamp("f_creacion")
                    ));
                }
                System.out.println("DEBUG - PublicacionDAO.getAll() encontró " + count + " registros");
            }
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO.getAll: " + e);
            e.printStackTrace();
        }
        return publicaciones;
    }
}
