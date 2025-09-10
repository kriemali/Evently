package com.Evently.main.srv;

import com.Evently.main.bo.Comentario.Comentario;
import com.Evently.main.bo.Evento.Evento;
import com.Evently.main.bo.Publicacion.Publicacion;
import com.Evently.main.bo.Usuario;
import com.Evently.main.bo.Amigos;
import com.Evently.main.bo.SolicitudAmistadDTO;
import com.Evently.main.dao.UsuarioDAO;
import com.Evently.main.srv.PasswordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class UsuarioSrv {
    
    @Autowired
    private PasswordService passwordService;
    public int insert(Usuario usuario) {
        int userid = 0;
        String username = usuario.getUsername();
        boolean existe = UsuarioDAO.usernameExists(username);
        if (!existe) {
            userid = UsuarioDAO.insertUsuario(usuario);
        } else {
            throw new RuntimeException("Usuario ya existe");
        }
        return (userid);
    }

    public Usuario getbyId(int id) {
        Usuario usuario = null;
        // Verificar primero si el usuario existe
        if (!UsuarioDAO.userIdExists(id)) {
            throw new RuntimeException("Nombre de usuario no encontrado");
        }
        else { // Si el usuario existe, recuperarlo
            usuario = UsuarioDAO.getbyId(id);
            return usuario;
        }
    }

    public boolean login (String username, String password){
        // Primero verificar que el usuario existe
        if (!UsuarioDAO.usernameExists(username)) {
            return false;
        }
        
        // Obtener el usuario y verificar la contraseña con BCrypt
        Usuario usuario = UsuarioDAO.getByUsername(username);
        if (usuario != null && usuario.getPassword() != null) {
            return passwordService.verifyPassword(password, usuario.getPassword());
        }
        
        return false;
    }

    public boolean existeusername(String username) {
        boolean valido = false;
        Usuario usuario = UsuarioDAO.getByUsername(username);
        if (usuario != null && usuario.getId() != 0) {
            valido = true;
        }
        return valido;
    }

    public boolean existeid(Integer id) {
        boolean valido = false;
        boolean existe = UsuarioDAO.userIdExists(id);
        if (existe && id !=0){
            valido = true;
        }
        return valido;
    }

    public boolean update(int idUsuario, Map<String, Object> nuevosDatos) {
        try {
            // Verificar que el usuario existe
            if (!UsuarioDAO.userIdExists(idUsuario)) {
                throw new RuntimeException("Usuario no encontrado");
            }

            // Si se va a actualizar el nombre de usuario, verificar que no exista otro usuario con ese nombre
            if (nuevosDatos.containsKey("username")) {
                String nuevoUsername = (String) nuevosDatos.get("username");
                Usuario usuarioActual = getbyId(idUsuario);

                // Si el nuevo username es diferente al actual y ya existe, lanzar excepción
                if (!nuevoUsername.equals(usuarioActual.getUsername()) && UsuarioDAO.usernameExists(nuevoUsername)) {
                    throw new RuntimeException("El nombre de usuario ya está en uso");
                }
            }

            // Si se va a actualizar la contraseña, procesarla correctamente (por ejemplo, como byte[])
            if (nuevosDatos.containsKey("password")) {
                Object nuevaPassword = nuevosDatos.get("password");
                if (nuevaPassword instanceof String) {
                    // Convertir la contraseña a byte[] si es necesario
                    // Encriptar la nueva contraseña con BCrypt
                    String hashedPassword = passwordService.encodePassword((String) nuevaPassword);
                    nuevosDatos.put("password", hashedPassword);
                }
            }

            // Realizar la actualización usando updatebyId
            boolean actualizado = UsuarioDAO.updatebyId(idUsuario, nuevosDatos);

            if (!actualizado) {
                throw new RuntimeException("Error al actualizar el perfil");
            }

            return true;
        } catch (Exception e) {
            throw new RuntimeException("Error al actualizar el perfil: " + e.getMessage());
        }
    }

    public Usuario getbyusername(String username) {
        Usuario usuario = UsuarioDAO.getByUsername(username);
        return usuario;
    }

    public List<Usuario> getSolicitudes(int id) {
        List<Usuario> listaSolicitudes = new ArrayList<>();
        List<Integer> ids;
        // Verificar primero si el usuario existe
        if (!UsuarioDAO.userIdExists(id)) {
            throw new RuntimeException("Nombre de usuario no encontrado");
        } else {
            ids = UsuarioDAO.getSolicitudes(id);
            for (Integer idSolicitante : ids) {
                Usuario usuario = getbyId(idSolicitante);
                if (usuario != null) {
                    listaSolicitudes.add(usuario);
                }
            }
        }
        return listaSolicitudes;
    }

    public List<SolicitudAmistadDTO> getSolicitudesDetalladas(int usuarioId) {
        List<SolicitudAmistadDTO> listaSolicitudes = new ArrayList<>();
        
        // Verificar primero si el usuario existe
        if (!UsuarioDAO.userIdExists(usuarioId)) {
            throw new RuntimeException("Usuario no encontrado");
        }
        
        // Obtener solicitudes como objetos Amigos
        List<Amigos> solicitudesAmigos = UsuarioDAO.getSolicitudesAmigos(usuarioId);
        
        for (Amigos amistad : solicitudesAmigos) {
            Integer idSolicitante = amistad.getIdsolicitante();
            
            // Obtener datos del usuario solicitante
            Usuario solicitante = getbyId(idSolicitante);
            if (solicitante != null) {
                // Calcular eventos en común
                int eventosEnComun = UsuarioDAO.contarEventosCoincidentes(usuarioId, idSolicitante);
                
                // Crear objeto SolicitudAmistadDTO
                SolicitudAmistadDTO solicitud = new SolicitudAmistadDTO(
                    amistad,
                    solicitante,
                    eventosEnComun
                );
                
                listaSolicitudes.add(solicitud);
            }
        }
        
        return listaSolicitudes;
    }

    public List<Usuario> getAmigos(int id) {
        List<Usuario> listaAmigos = new ArrayList<>();
        List<Integer> ids;
        if (!UsuarioDAO.userIdExists(id)) {
            throw new RuntimeException("Id de usuario no encontrado");
        } else {
            ids = UsuarioDAO.getAmigos(id);
            for (Integer idAmigo : ids) {
                Usuario usuario = getbyId(idAmigo);
                if (usuario != null) {
                    listaAmigos.add(usuario);
                }
            }
        }
        return listaAmigos;
    }

    public List<Usuario> Buscador(String cadena, Integer usuarioBuscador) {
        List<Integer> resultados;
        List<Usuario> usuarios = new ArrayList<>();
        if (cadena.isEmpty()){ //Si la cadena viene vacía se devuelven usuarios que coincidieron en eventos con el actual
            resultados = UsuarioDAO.Buscador("", usuarioBuscador); // Usar la misma lógica de coincidencias
            for (Integer id : resultados) {
                Usuario usuario = getbyId(id);
                if (usuario != null) {
                    usuarios.add(usuario);
                }
            }
        }
        else{
            resultados = UsuarioDAO.Buscador(cadena,usuarioBuscador);
            for (Integer id : resultados) {
                Usuario usuario = getbyId(id);
                if (usuario != null) {
                    usuarios.add(usuario);
                }
            }
        }
        return usuarios;
    }
    
    // Método para obtener todos los usuarios (para administradores)
    public static List<Usuario> getAllUsuarios() {
        List<Integer> resultados = UsuarioDAO.BuscadorAll();
        List<Usuario> usuarios = new ArrayList<>();
        UsuarioSrv usuarioSrv = new UsuarioSrv();
        for (Integer id : resultados) {
            Usuario usuario = usuarioSrv.getbyId(id);
            if (usuario != null) {
                usuarios.add(usuario);
            }
        }
        return usuarios;
    }



    public Integer solicitar(Integer idsolicitante, Integer idreceptor){
        Integer solicitud = UsuarioDAO.solicitar(idsolicitante, idreceptor);
        return solicitud; //1:pendiente de respuesta, 2: Aceptada, null: error
    }

    public boolean rechazar(Integer idsolicitante, Integer idreceptor){
        List<Integer> solicitudes = UsuarioDAO.getSolicitudes(idreceptor);
        boolean existe = false;
        boolean rechazado = false;
        for (Integer id : solicitudes) {
            Usuario usuario = getbyId(id);
            if (id == idsolicitante) {
                existe = true;
            }
        }
        if (existe) { //Si existe una solicitud pendiente del receptor, rechazarla
            rechazado = UsuarioDAO.rechazaramistad(idsolicitante, idreceptor);
            return rechazado; //rechazado o no
        }
        return rechazado; //
    }

    public static boolean delete (Integer id){
        //Primero borramos todos los comentarios donde el usuario es autor
        ComentarioSrv comentarioSrv = new ComentarioSrv();
        List<Comentario> listacomentarios = comentarioSrv.getbyAutor(id);
        for (Comentario comentario : listacomentarios){
            comentarioSrv.delete(comentario.getId());
        }
        //Posteriormente borramos las publicaciones donde el usuario es autor
        PublicacionSrv publicacionSrv = new PublicacionSrv();
        List<Publicacion> listapublicaciones = publicacionSrv.getbyAutor(id);
        for (Publicacion publicacion : listapublicaciones){
            publicacionSrv.delete(publicacion.getId());
        }
        //Posteriormente borramos todos los eventos donde este usuario es organizador
        EventoSrv eventoSrv = new EventoSrv();
        List<Evento> listaeventos = eventoSrv.getEventosByOrganizador(id);
        for (Evento evento : listaeventos){
            eventoSrv.delete(evento.getId());
        }
        //Posteriormente borramos todas las conversaciones realizadas por el usuario
        MensajeSrv mensajeSrv = new MensajeSrv();
        mensajeSrv.borrarTodo(id);
        //Finalmente borramos todos los datos relacionados restantes al usuario
        return UsuarioDAO.deletebyId(id);
    }
    
    public Usuario getByEmail(String email) {
        return UsuarioDAO.getByEmail(email);
    }
    
    //todo borrar, lista de amigos
}
