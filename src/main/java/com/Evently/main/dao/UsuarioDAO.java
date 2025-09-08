package com.Evently.main.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.Evently.main.Connect;
import com.Evently.main.bo.Usuario;
import com.Evently.main.bo.Amigos;

public class UsuarioDAO {
    public static int insertUsuario(Usuario usuario) {
        int idcreado = 0;
        String sql = "INSERT INTO USUARIO(username, password, fullname, correo, foto_id, organizador, admin) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, usuario.getUsername());
            stmt.setBytes(2, usuario.getPassword());
            stmt.setString(3, usuario.getFullname());
            stmt.setString(4, usuario.getCorreo());
            
            // Usar el fotoId del usuario si existe, sino usar 1 como imagen por defecto
            if (usuario.getFotoId() != null && usuario.getFotoId() > 0) {
                stmt.setInt(5, usuario.getFotoId());
            } else {
                stmt.setInt(5, 1); // Foto de perfil por defecto
            }
            
            stmt.setBoolean(6, false); // No organizador por defecto
            stmt.setBoolean(7, false); // No admin por defecto

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("No se ha insertado el usuario, no se ha añadido ninguna fila");
            }
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    idcreado = generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
        return (idcreado);
    }

    public static boolean login (String username, byte[] password){
        boolean loginExitoso = false;
        String sql = "SELECT password FROM USUARIO WHERE username = ?";
        
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // Obtener la contraseña almacenada en la base de datos
                    byte[] passwordDB = rs.getBytes("password");
                    
                    // Comparar las contraseñas (ambas están encriptadas)
                    if (password != null && passwordDB != null) {
                        // Usar Arrays.equals para comparar arrays de bytes
                        loginExitoso = java.util.Arrays.equals(password, passwordDB);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error UsuarioDAO.login: " + e);
        }
        
        return loginExitoso;
    }

    public static boolean usernameExists(String username) {
        boolean exists = false;
        String sql = "SELECT COUNT(*) FROM USUARIO WHERE username = ?";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    exists = rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
        return exists;
    }

    public static boolean userIdExists(int id) {
        boolean exists = false;
        String sql = "SELECT COUNT(*) FROM Usuario WHERE id = ?";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    exists = rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
        return exists;
    }

    public static Usuario getbyId(int id) { //PARA OBTENER USUARIO
        Usuario usuario = null;
        String sql = "SELECT id,username,password,fullname,correo,foto_id,organizador,admin FROM Usuario WHERE id=?";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {

                    // Crear el objeto Usuario con todos los datos
                    usuario = new Usuario(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getBytes("password"),
                            rs.getString("fullname"),
                            rs.getString("correo"),
                            rs.getInt("foto_id"),
                            rs.getBoolean("organizador"),
                            rs.getBoolean("admin")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
        return usuario;
    }

    public static boolean deletebyId(int id) {
        try (Connection conn = Connect.getConnection()) {
            // Borrar todas las relaciones de amistad
            String sqlDeleteAmigosSolicitante = "DELETE FROM AMIGOS WHERE idsolicitante = ? OR idreceptor = ?";
            try (PreparedStatement stmtDeleteAmigosSolicitante = conn.prepareStatement(sqlDeleteAmigosSolicitante)) {
                stmtDeleteAmigosSolicitante.setInt(1, id);
                stmtDeleteAmigosSolicitante.setInt(2,id);
                stmtDeleteAmigosSolicitante.executeUpdate();
            }

            String sqlDeleteParticipaciones = "DELETE FROM EVENTO_PARTICIPANTE WHERE usuario_id = ?";
            try (PreparedStatement stmtdeletparticipaciones = conn.prepareStatement(sqlDeleteParticipaciones)) {
                stmtdeletparticipaciones.setInt(1,id);
                stmtdeletparticipaciones.executeUpdate();
            }

            String sqldeletecomentariolikes = "DELETE FROM COMENTARIO_LIKES WHERE usuario_id = ?";
            try (PreparedStatement stmtdeletecomentariolikes = conn.prepareStatement(sqlDeleteParticipaciones)) {
                stmtdeletecomentariolikes.setInt(1,id);
                stmtdeletecomentariolikes.executeUpdate();
            }

            String sqldeletepublicacionlikes = "DELETE FROM PUBLICACION_LIKES WHERE usuario_id = ?";
            try (PreparedStatement stmtdeletecomentariolikes = conn.prepareStatement(sqlDeleteParticipaciones)) {
                stmtdeletecomentariolikes.setInt(1,id);
                stmtdeletecomentariolikes.executeUpdate();
            }
            
            // Finalmente borrar el usuario
            String sqlDeleteUsuario = "DELETE FROM USUARIO WHERE id = ?";
            try (PreparedStatement stmtDeleteUsuario = conn.prepareStatement(sqlDeleteUsuario)) {
                stmtDeleteUsuario.setInt(1, id);
                int affectedRows = stmtDeleteUsuario.executeUpdate();
                return affectedRows > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error UsuarioDAO.deletebyId: " + e);
            return false;
        }
    }

    public static boolean updatebyId(int id, Map<String, Object> CamposActualizar) {
        if (CamposActualizar.isEmpty()) {
            return false; // No hay campos para actualizar
        }

        StringBuilder query = new StringBuilder("UPDATE USUARIO SET ");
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
            System.out.println("Error UsuarioDAO: " + e);
            return false;
        }
    }

    public static Usuario getByUsername(String username) {
        Usuario usuario = null;
        String sql = "SELECT id,username,password,fullname,correo,foto_id,organizador,admin FROM Usuario WHERE username=?";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {

                    // Crear el objeto Usuario con todos los datos
                    usuario = new Usuario(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getBytes("password"),
                            rs.getString("fullname"),
                            rs.getString("correo"),
                            rs.getInt("foto_id"),
                            rs.getBoolean("organizador"),
                            rs.getBoolean("admin")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
        return usuario;
    }

    public static List<Integer> Buscador(String usuario, Integer usuarioBuscador) {
        List<Integer> resultados = new ArrayList<>();
        
        // Si no se proporciona el usuario que busca, devolver lista vacía
        if (usuarioBuscador == null) {
            return resultados;
        }

        // Si el parámetro está vacío o es nulo, devolver todos los usuarios que coincidieron en eventos con el usuario buscador
        if (usuario == null || usuario.trim().isEmpty()) {
            // Consulta SQL que encuentra todos los usuarios que coincidieron en eventos con el usuario buscador
            String sql = "SELECT DISTINCT u.id, u.username FROM USUARIO u " +
                         "INNER JOIN EVENTO_PARTICIPANTE ep1 ON u.id = ep1.usuario_id " +
                         "INNER JOIN EVENTO_PARTICIPANTE ep2 ON ep1.evento_id = ep2.evento_id " +
                         "WHERE ep2.usuario_id = ? " +
                         "AND u.id != ? " +
                         "ORDER BY u.username";

            try (Connection conn = Connect.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                // Configurar los parámetros para la búsqueda
                stmt.setInt(1, usuarioBuscador);    // ID del usuario que está buscando
                stmt.setInt(2, usuarioBuscador);    // Excluir al usuario que busca de los resultados

                // Ejecutar la consulta
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        resultados.add(rs.getInt("id"));
                    }
                }
            } catch (SQLException e) {
                System.err.println("Error en la búsqueda de usuarios: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
                                      // Preparar el patrón de búsqueda para usar con LIKE
             String patron = "%" + usuario + "%";

             // Consulta SQL que encuentra usuarios que coincidieron en eventos con el usuario buscador
             String sql = "SELECT DISTINCT u.id, u.username FROM USUARIO u " +
                          "INNER JOIN EVENTO_PARTICIPANTE ep1 ON u.id = ep1.usuario_id " +
                          "INNER JOIN EVENTO_PARTICIPANTE ep2 ON ep1.evento_id = ep2.evento_id " +
                          "WHERE ep2.usuario_id = ? " +
                          "AND u.id != ? " +
                          "AND (u.username ILIKE ? OR u.fullname ILIKE ?) " +
                          "ORDER BY u.username";

             try (Connection conn = Connect.getConnection();
                  PreparedStatement stmt = conn.prepareStatement(sql)) {

                // Configurar los parámetros para la búsqueda
                stmt.setInt(1, usuarioBuscador);    // ID del usuario que está buscando
                stmt.setInt(2, usuarioBuscador);    // Excluir al usuario que busca de los resultados
                stmt.setString(3, patron);          // Patrón para username
                stmt.setString(4, patron);          // Patrón para fullname

                // Ejecutar la consulta
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        resultados.add(rs.getInt("id"));
                    }
                }
            } catch (SQLException e) {
                System.err.println("Error en la búsqueda de usuarios: " + e.getMessage());
                e.printStackTrace();
            }
        }

        return resultados;
    }

    public static List<Integer> BuscadorAll() {
        List<Integer> resultados = new ArrayList<>();
        
        // Consulta SQL que devuelve todos los usuarios ordenados por ID (más antiguos primero)
        String sql = "SELECT id FROM USUARIO ORDER BY id ASC";
                     
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Ejecutar la consulta
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resultados.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en la búsqueda de usuarios: " + e.getMessage());
            e.printStackTrace();
        }

        return resultados;
    }

    public static int contarEventosCoincidentes(Integer usuarioBuscador, Integer usuarioEncontrado) {
        int coincidencias = 0;
        
        // Consulta SQL que cuenta los eventos en los que ambos usuarios participan
        String sql = "SELECT COUNT(DISTINCT ep1.evento_id) as coincidencias " +
                     "FROM EVENTO_PARTICIPANTE ep1 " +
                     "INNER JOIN EVENTO_PARTICIPANTE ep2 ON ep1.evento_id = ep2.evento_id " +
                     "WHERE ep1.usuario_id = ? AND ep2.usuario_id = ?";
        
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, usuarioBuscador);
            stmt.setInt(2, usuarioEncontrado);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    coincidencias = rs.getInt("coincidencias");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error contando eventos coincidentes: " + e.getMessage());
            e.printStackTrace();
        }
        
        return coincidencias;
    }

    public static Integer solicitar(Integer solicitante, Integer receptor){
        // 1. Eliminar cualquier registro de rechazo previo del solicitante hacia el receptor
        String deleteRejectedSql = "DELETE FROM AMIGOS WHERE idsolicitante = ? AND idreceptor = ? AND estado = 3";
        
        // 2. Comprobar si ya existe una solicitud pendiente inversa
        String checkSql = "SELECT estado FROM AMIGOS WHERE idsolicitante = ? AND idreceptor = ?";
        String updateSql = "UPDATE AMIGOS SET estado = 2 WHERE idsolicitante = ? AND idreceptor = ?";
        String insertSql = "INSERT INTO AMIGOS(idsolicitante, idreceptor, estado) VALUES (?, ?, ?)";
        
        try (Connection conn = Connect.getConnection()) {
            // Paso 1: Eliminar registros de rechazo previos del receptor hacia el solicitante
            // Esto permite "desbloquear" al usuario que fue rechazado previamente
            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteRejectedSql)) {
                deleteStmt.setInt(1, receptor);
                deleteStmt.setInt(2, solicitante);
                int deletedRows = deleteStmt.executeUpdate();
                if (deletedRows > 0) {
                    System.out.println("Eliminado registro de rechazo previo: receptor=" + receptor + " -> solicitante=" + solicitante);
                }
            }
            
            // Paso 2: Comprobar si el receptor ya envió una solicitud pendiente al solicitante
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, receptor);
                checkStmt.setInt(2, solicitante);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt("estado") == 1) {
                        // Existe una solicitud pendiente inversa: aceptar ambas
                        // 1. Actualizar la solicitud existente a estado=2
                        try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                            updateStmt.setInt(1, receptor);
                            updateStmt.setInt(2, solicitante);
                            updateStmt.executeUpdate();
                        }
                        // 2. Insertar la nueva solicitud como aceptada (estado=2)
                        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                            insertStmt.setInt(1, solicitante);
                            insertStmt.setInt(2, receptor);
                            insertStmt.setInt(3, 2);
                            insertStmt.executeUpdate();
                        }
                        System.out.println("Solicitudes mutuas aceptadas: " + solicitante + " <-> " + receptor);
                        return 2;
                    } else {
                        // Paso 3: Verificar si ya existe una solicitud del solicitante al receptor
                        try (PreparedStatement checkExistingStmt = conn.prepareStatement(checkSql)) {
                            checkExistingStmt.setInt(1, solicitante);
                            checkExistingStmt.setInt(2, receptor);
                            try (ResultSet existingRs = checkExistingStmt.executeQuery()) {
                                if (existingRs.next()) {
                                    int estadoExistente = existingRs.getInt("estado");
                                    if (estadoExistente == 1) {
                                        // Ya existe una solicitud pendiente
                                        System.out.println("Ya existe una solicitud pendiente de " + solicitante + " a " + receptor);
                                        return 1;
                                    } else if (estadoExistente == 3) {
                                        // Existe un rechazo, no se puede enviar nueva solicitud
                                        System.out.println("Solicitud bloqueada por rechazo previo de " + receptor + " a " + solicitante);
                                        return null;
                                    }
                                }
                            }
                        }
                        
                        // No existe solicitud previa o conflicto: insertar como pendiente (estado=1)
                        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                            insertStmt.setInt(1, solicitante);
                            insertStmt.setInt(2, receptor);
                            insertStmt.setInt(3, 1);
                            insertStmt.executeUpdate();
                        }
                        System.out.println("Nueva solicitud enviada de " + solicitante + " a " + receptor);
                        return 1;
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error UsuarioDAO.solicitar: " + e);
            return null;
        }
    }

    // Rechaza una solicitud de amistad (estado = 3)
    public static boolean rechazaramistad(Integer solicitante, Integer receptor) {
        String sql = "UPDATE AMIGOS SET estado = 3 WHERE idsolicitante = ? AND idreceptor = ? AND estado = 1";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, solicitante);
            stmt.setInt(2, receptor);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error UsuarioDAO.rechazaramistad: " + e);
            return false;
        }
    }
    
    // Devuelve IDs de usuarios que han enviado una solicitud pendiente al usuario dado
    public static List<Integer> getSolicitudes(Integer usuario_id) {
        List<Integer> solicitudes = new ArrayList<>();
        String sql = "SELECT idsolicitante FROM AMIGOS WHERE idreceptor = ? AND estado = 1";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, usuario_id);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    solicitudes.add(rs.getInt("idsolicitante"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error UsuarioDAO.getSolicitudes: " + e);
        }
        return solicitudes;
    }

    // Devuelve objetos Amigos de solicitudes pendientes
    public static List<Amigos> getSolicitudesAmigos(Integer usuario_id) {
        List<Amigos> solicitudes = new ArrayList<>();
        String sql = "SELECT idsolicitante, idreceptor, fecha, estado FROM AMIGOS WHERE idreceptor = ? AND estado = 1 ORDER BY fecha DESC";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, usuario_id);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Amigos amistad = new Amigos(
                        rs.getInt("idsolicitante"),
                        rs.getInt("idreceptor"),
                        rs.getTimestamp("fecha"),
                        rs.getInt("estado")
                    );
                    solicitudes.add(amistad);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error UsuarioDAO.getSolicitudesAmigos: " + e);
        }
        return solicitudes;
    }

    // Devuelve IDs de amigos confirmados (ambas solicitudes aceptadas)
    public static List<Integer> getAmigos(Integer usuario_id) {
        List<Integer> amigos = new ArrayList<>();
        String sql = "SELECT a.idreceptor FROM AMIGOS a " +
                     "JOIN AMIGOS b ON a.idreceptor = b.idsolicitante AND a.idsolicitante = b.idreceptor " +
                     "WHERE a.idsolicitante = ? AND a.estado = 2 AND b.estado = 2";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, usuario_id);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    amigos.add(rs.getInt("idreceptor"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error UsuarioDAO.getAmigos: " + e);
        }
        return amigos;
    }

    // Borra la relación de amistad en ambos sentidos
    public static boolean borraramigo(Integer idborrador, Integer idborrado) {
        String sql = "DELETE FROM AMIGOS WHERE (idsolicitante = ? AND idreceptor = ?) OR (idsolicitante = ? AND idreceptor = ?)";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idborrador);
            stmt.setInt(2, idborrado);
            stmt.setInt(3, idborrado);
            stmt.setInt(4, idborrador);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error UsuarioDAO.borraramigo: " + e);
            return false;
        }
    }

    // Verifica si existe un rechazo que impida al solicitante enviar solicitudes al receptor
    public static boolean existeRechazo(Integer solicitante, Integer receptor) {
        String sql = "SELECT COUNT(*) FROM AMIGOS WHERE idsolicitante = ? AND idreceptor = ? AND estado = 3";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, solicitante);
            stmt.setInt(2, receptor);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error UsuarioDAO.existeRechazo: " + e);
        }
        return false;
    }
    
    public static Usuario getByEmail(String email) {
        Usuario usuario = null;
        String sql = "SELECT id,username,password,fullname,correo,foto_id,organizador,admin FROM Usuario WHERE correo=?";
        
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    usuario = new Usuario();
                    usuario.setId(rs.getInt("id"));
                    usuario.setUsername(rs.getString("username"));
                    usuario.setPassword(rs.getBytes("password"));
                    usuario.setFullname(rs.getString("fullname"));
                    usuario.setCorreo(rs.getString("correo"));
                    usuario.setFotoId(rs.getInt("foto_id"));
                    usuario.setOrganizador(rs.getBoolean("organizador"));
                    usuario.setAdmin(rs.getBoolean("admin"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo usuario por email: " + e.getMessage());
        }
        
        return usuario;
    }

}

