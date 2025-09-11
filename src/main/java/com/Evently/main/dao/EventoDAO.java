package com.Evently.main.dao;

import com.Evently.main.Connect;
import com.Evently.main.bo.Evento.Evento;
import com.Evently.main.bo.Evento.EventoCategoria;
import com.Evently.main.bo.Evento.EventoImagen;
import com.Evently.main.bo.Evento.EventoParticipante;
import com.Evently.main.bo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class EventoDAO {
    
    // Méthodo auxiliar para convertir Timestamp a OffsetDateTime (preservando zona horaria)
    private static OffsetDateTime timestampToOffsetDateTime(Timestamp timestamp) {
        if (timestamp == null) return null;
        // El Timestamp almacenado en la BD incluye la zona horaria original
        return timestamp.toInstant().atOffset(ZoneOffset.UTC);
    }
    
    // Méthodo auxiliar para convertir OffsetDateTime a Timestamp (preservando zona horaria)
    private static Timestamp offsetDateTimeToTimestamp(OffsetDateTime offsetDateTime) {
        if (offsetDateTime == null) return null;
        // Almacenar la fecha con su zona horaria original
        return Timestamp.from(offsetDateTime.toInstant());
    }
    
    public static int insert(Evento evento) {
        int idcreado = 0;
        String sql = "INSERT INTO EVENTO(nombre, organizador, fecha, descripcion, precio, visualizaciones) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, evento.getNombre());
            stmt.setInt(2, evento.getOrganizador());
            stmt.setTimestamp(3, offsetDateTimeToTimestamp(evento.getFecha()));
            stmt.setString(4, evento.getDescripcion());
            stmt.setInt(5, evento.getPrecio());
            stmt.setInt(6, evento.getVisualizaciones() != null ? evento.getVisualizaciones() : 0);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("No se ha insertado el evento, no se ha añadido ninguna fila");
            }
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    idcreado = generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.insert: " + e);
        }
        return idcreado;
    }

    public static Evento getById(int id) {
        Evento evento = null;
        String sql = "SELECT * FROM EVENTO WHERE id = ?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Timestamp fecha = rs.getTimestamp("fecha");
                    evento = new Evento(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getInt("organizador"),
                        timestampToOffsetDateTime(rs.getTimestamp("fecha")),
                        rs.getString("descripcion"),
                        rs.getInt("precio"),
                        rs.getInt("visualizaciones")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.getById: " + e);
        }
        return evento;
    }

    public static boolean updatebyId(int id, Map<String, Object> CamposActualizar) {
        if (CamposActualizar.isEmpty()) {
            return false; // No hay campos para actualizar
        }

        StringBuilder query = new StringBuilder("UPDATE EVENTO SET ");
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
            System.err.println("Error EventoDAO: " + e);
            return false;
        }
    }

    public static boolean delete (Integer eventoId){
        try (Connection conn = Connect.getConnection()) {
            // Primero borrar todos los participantes del evento
            String sqlDeleteParticipantes = "DELETE FROM EVENTO_PARTICIPANTE WHERE evento_id = ?";
            try (PreparedStatement stmtDeleteParticipantes = conn.prepareStatement(sqlDeleteParticipantes)) {
                stmtDeleteParticipantes.setInt(1, eventoId);
                stmtDeleteParticipantes.executeUpdate(); // No necesitamos verificar el resultado aquí
            }
            
            // Luego borrar todas las imágenes del evento
            String sqlDeleteImagenes = "DELETE FROM EVENTO_IMAGEN WHERE evento_id = ?";
            try (PreparedStatement stmtDeleteImagenes = conn.prepareStatement(sqlDeleteImagenes)) {
                stmtDeleteImagenes.setInt(1, eventoId);
                stmtDeleteImagenes.executeUpdate(); // No necesitamos verificar el resultado aquí
            }
            
            // Luego borrar todas las categorías del evento
            String sqlDeleteCategorias = "DELETE FROM EVENTO_CATEGORIA WHERE evento_id = ?";
            try (PreparedStatement stmtDeleteCategorias = conn.prepareStatement(sqlDeleteCategorias)) {
                stmtDeleteCategorias.setInt(1, eventoId);
                stmtDeleteCategorias.executeUpdate(); // No necesitamos verificar el resultado aquí
            }
            
            // Finalmente borrar el evento
            String sqlDeleteEvento = "DELETE FROM EVENTO WHERE id = ?";
            try (PreparedStatement stmtDeleteEvento = conn.prepareStatement(sqlDeleteEvento)) {
                stmtDeleteEvento.setInt(1, eventoId);
                int affectedRows = stmtDeleteEvento.executeUpdate();
                return affectedRows > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.delete: " + e);
            return false;
        }
    }

    public static boolean addCategoria(Integer eventoId, Integer categoriaId){
        String sql = "INSERT INTO EVENTO_CATEGORIA(evento_id,categoria_id) VALUES (?,?)";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eventoId);
            stmt.setInt(2, categoriaId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.addCategoria: " + e);
            return false;
        }
    }

    public static boolean deleteCategoria(Integer eventoId, Integer categoriaId){
        String sql = "DELETE FROM EVENTO_CATEGORIA WHERE evento_id = ? AND categoria_id = ?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eventoId);
            stmt.setInt(2, categoriaId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.deleteCategoria: " + e);
            return false;
        }
    }

    public static List<EventoCategoria> getCategorias(Integer evento_id){
        List<EventoCategoria> categorias = new ArrayList<>();
        String sql = "SELECT evento_id, categoria_id FROM EVENTO_CATEGORIA WHERE evento_id = ?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, evento_id);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    categorias.add(new EventoCategoria(
                        rs.getInt("evento_id"),
                        rs.getInt("categoria_id")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.getCategorias: " + e);
        }
        return categorias;
    }

    public static boolean addImagen(Integer eventoId, Integer imagenId, Integer orden){
        try (Connection conn = Connect.getConnection()) {
            // Si no se especifica orden, calcular el siguiente orden disponible
            if (orden == null) {
                String sqlMaxOrden = "SELECT COALESCE(MAX(orden), 0) + 1 FROM EVENTO_IMAGEN WHERE evento_id = ?";
                try (PreparedStatement stmtMaxOrden = conn.prepareStatement(sqlMaxOrden)) {
                    stmtMaxOrden.setInt(1, eventoId);
                    try (ResultSet rs = stmtMaxOrden.executeQuery()) {
                        if (rs.next()) {
                            orden = rs.getInt(1);
                        } else {
                            orden = 1; // Si no hay imágenes, empezar con orden 1
                        }
                    }
                }
            }
            
            String sql = "INSERT INTO EVENTO_IMAGEN(evento_id,imagen_id,orden) VALUES (?,?,?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, eventoId);
                stmt.setInt(2, imagenId);
                stmt.setInt(3, orden);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.addImagen: " + e);
            return false;
        }
    }

    public static boolean deleteImagen(Integer eventoId, Integer imagenId){
        try (Connection conn = Connect.getConnection()) {
            // Primero obtener el orden de la imagen que se va a borrar
            String sqlGetOrden = "SELECT orden FROM EVENTO_IMAGEN WHERE evento_id = ? AND imagen_id = ?";
            Integer ordenBorrado = null;
            
            try (PreparedStatement stmtGetOrden = conn.prepareStatement(sqlGetOrden)) {
                stmtGetOrden.setInt(1, eventoId);
                stmtGetOrden.setInt(2, imagenId);
                try (ResultSet rs = stmtGetOrden.executeQuery()) {
                    if (rs.next()) {
                        ordenBorrado = rs.getInt("orden");
                    } else {
                        return false; // La imagen no existe
                    }
                }
            }
            
            // Borrar la imagen
            String sqlDelete = "DELETE FROM EVENTO_IMAGEN WHERE evento_id = ? AND imagen_id = ?";
            try (PreparedStatement stmtDelete = conn.prepareStatement(sqlDelete)) {
                stmtDelete.setInt(1, eventoId);
                stmtDelete.setInt(2, imagenId);
                if (stmtDelete.executeUpdate() == 0) {
                    return false;
                }
            }
            
            // Reordenar las imágenes que tenían orden mayor al borrado
            String sqlReorder = "UPDATE EVENTO_IMAGEN SET orden = orden - 1 WHERE evento_id = ? AND orden > ?";
            try (PreparedStatement stmtReorder = conn.prepareStatement(sqlReorder)) {
                stmtReorder.setInt(1, eventoId);
                stmtReorder.setInt(2, ordenBorrado);
                stmtReorder.executeUpdate();
            }
            
            return true;
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.deleteImagen: " + e);
            return false;
        }
    }

    public static int getNextOrden(Integer eventoId) {
        String sql = "SELECT COALESCE(MAX(orden), 0) + 1 FROM EVENTO_IMAGEN WHERE evento_id = ?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, eventoId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.getNextOrden: " + e);
        }
        return 1; // Valor por defecto si hay error
    }

    public static List<EventoImagen> getImagenes(Integer evento_id){
        List<EventoImagen> imagenes = new ArrayList<>();
        String sql = "SELECT evento_id, imagen_id, orden FROM EVENTO_IMAGEN WHERE evento_id = ? ORDER BY orden ASC";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, evento_id);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    imagenes.add(new EventoImagen(
                        rs.getInt("evento_id"),
                        rs.getInt("imagen_id"),
                        rs.getInt("orden")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.getImagenes: " + e);
        }
        return imagenes;
    }
    
    public static boolean actualizarOrdenImagen(Integer eventoId, Integer imagenId, Integer nuevoOrden) {
        String sql = "UPDATE EVENTO_IMAGEN SET orden = ? WHERE evento_id = ? AND imagen_id = ?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, nuevoOrden);
            stmt.setInt(2, eventoId);
            stmt.setInt(3, imagenId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.actualizarOrdenImagen: " + e);
            return false;
        }
    }

    public static boolean addParticipante(Integer eventoId, Integer usuarioId, Integer rol, boolean confirmado){
        String sql = "INSERT INTO EVENTO_PARTICIPANTE(evento_id,usuario_id,rol,confirmado) VALUES (?,?,?,?)";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eventoId);
            stmt.setInt(2, usuarioId);
            stmt.setInt(3, rol);
            stmt.setBoolean(4, confirmado);


            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.addParticipante: " + e);
            return false;
        }
    }

    public static boolean deleteParticipante(Integer eventoId, Integer imagenId){
        String sql = "DELETE FROM EVENTO_PARTICIPANTE WHERE evento_id = ? AND usuario_id = ?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eventoId);
            stmt.setInt(2, imagenId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.deleteParticipante: " + e);
            return false;
        }
    }

    public static List<EventoParticipante> getParticipantes(Integer evento_id){
        List<EventoParticipante> participantes = new ArrayList<>();
        String sql = "SELECT evento_id, usuario_id, rol,confirmado FROM EVENTO_PARTICIPANTE WHERE evento_id = ?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, evento_id);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    participantes.add(new EventoParticipante(
                        rs.getInt("evento_id"),
                        rs.getInt("usuario_id"),
                        rs.getInt("rol"),
                        rs.getBoolean("confirmado")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.getParticipantes: " + e);
        }
        return participantes;
    }

    public static List<Integer> buscador(String cadena) {
        List<Integer> ids = new ArrayList<>();
        boolean vacia = (cadena == null || cadena.trim().isEmpty());
        String sql = vacia
            ? "SELECT id FROM EVENTO ORDER BY nombre ASC"
            : "SELECT id FROM EVENTO WHERE UPPER(nombre) LIKE UPPER(?) ORDER BY nombre ASC";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (!vacia) {
                stmt.setString(1, "%" + cadena.trim() + "%");
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.buscador: " + e);
        }
        return ids;
    }

    public static List<Integer> getByOrganizador(Integer organizadorId) {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT id FROM EVENTO WHERE organizador = ? ORDER BY fecha DESC";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, organizadorId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.getEventosByOrganizador: " + e);
        }
        return ids;
    }

    public static List<Integer> getFeedEventos() {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT id FROM EVENTO WHERE fecha > CURRENT_TIMESTAMP ORDER BY fecha ASC";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.getFeedEventos: " + e);
        }
        return ids;
    }

    public static boolean isUserParticipant(Integer eventoId, Integer usuarioId) {
        String sql = "SELECT COUNT(*) FROM EVENTO_PARTICIPANTE WHERE evento_id = ? AND usuario_id = ? AND confirmado = true";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, eventoId);
            stmt.setInt(2, usuarioId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.isUserParticipant: " + e);
        }
        return false;
    }

    public static boolean isUserPendingParticipant(Integer eventoId, Integer usuarioId) {
        String sql = "SELECT COUNT(*) FROM EVENTO_PARTICIPANTE WHERE evento_id = ? AND usuario_id = ? AND confirmado = false";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, eventoId);
            stmt.setInt(2, usuarioId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.isUserPendingParticipant: " + e);
        }
        return false;
    }

    public static boolean confirmarParticipacion(Integer eventoId, Integer usuarioId){ //Confirmar participación al evento
        String sql = "UPDATE EVENTO_PARTICIPANTE SET confirmado = true WHERE evento_id = ? AND usuario_id = ?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eventoId);
            stmt.setInt(2, usuarioId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.confirmarParticipacion: " + e);
        }
        return false;
    }

    public static boolean incrementarVisualizaciones(Integer eventoId) {
        String sql = "UPDATE EVENTO SET visualizaciones = visualizaciones + 1 WHERE id = ?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, eventoId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.incrementarVisualizaciones: " + e);
            return false;
        }
    }

    public static List<Usuario> getParticipantesCompletos(Integer eventoId) {
        List<Usuario> participantes = new ArrayList<>();
        String sql = "SELECT u.id, u.username, u.fullname, u.correo, u.foto_id, u.organizador, u.admin " +
                     "FROM USUARIO u " +
                     "INNER JOIN EVENTO_PARTICIPANTE ep ON u.id = ep.usuario_id " +
                     "WHERE ep.evento_id = ? AND ep.confirmado = true " +
                     "ORDER BY u.username ASC";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, eventoId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Usuario usuario = new Usuario();
                    usuario.setId(rs.getInt("id"));
                    usuario.setUsername(rs.getString("username"));
                    usuario.setFullname(rs.getString("fullname"));
                    usuario.setCorreo(rs.getString("correo"));
                    usuario.setFotoId(rs.getInt("foto_id"));
                    usuario.setOrganizador(rs.getBoolean("organizador"));
                    usuario.setAdmin(rs.getBoolean("admin"));
                    participantes.add(usuario);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.getParticipantesCompletos: " + e);
        }
        return participantes;
    }

    public static List<Evento> getEventosParaPublicar(Integer usuarioId) {
        List<Evento> eventos = new ArrayList<>();
        String sql = "SELECT e.id, e.nombre, e.organizador, e.fecha, e.descripcion, e.precio, e.visualizaciones " +
                     "FROM EVENTO e " +
                     "INNER JOIN EVENTO_PARTICIPANTE ep ON e.id = ep.evento_id " +
                     "WHERE ep.usuario_id = ? AND ep.confirmado = true " +
                     "AND e.fecha < NOW() " +
                     "AND NOT EXISTS (SELECT 1 FROM PUBLICACION p WHERE p.autor = ? AND p.evento = e.id) " +
                     "ORDER BY e.fecha DESC";
        
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, usuarioId);
            stmt.setInt(2, usuarioId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Evento evento = new Evento();
                    evento.setId(rs.getInt("id"));
                    evento.setNombre(rs.getString("nombre"));
                    evento.setOrganizador(rs.getInt("organizador"));
                    evento.setFecha(timestampToOffsetDateTime(rs.getTimestamp("fecha")));
                    evento.setDescripcion(rs.getString("descripcion"));
                    evento.setPrecio(rs.getInt("precio"));
                    evento.setVisualizaciones(rs.getInt("visualizaciones"));
                    eventos.add(evento);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error EventoDAO.getEventosParaPublicar: " + e);
        }
        return eventos;
    }
}
