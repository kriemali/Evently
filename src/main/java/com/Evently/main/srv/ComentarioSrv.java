package com.Evently.main.srv;

import com.Evently.main.bo.Comentario.Comentario;
import com.Evently.main.bo.Comentario.ComentarioLikes;
import com.Evently.main.bo.Publicacion.Publicacion;
import com.Evently.main.dao.ComentarioDAO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ComentarioSrv {
    public static Integer insert(Integer publicacionId, Integer usuarioId, Comentario comentario) {
        Integer id = 0;
        UsuarioSrv usuariosrv = new UsuarioSrv();
        boolean existe = usuariosrv.existeid(usuarioId);
        if (existe){
            id = ComentarioDAO.insertComentario(comentario);
        }
        return id;
    }

    public static Comentario getbyId(Integer id){
        Comentario comentario = ComentarioDAO.getbyId(id);
        return comentario;
    }

    public static boolean update (Integer id, String nuevoContenido){
        try {
            // Verificar que el comentario existe
            Comentario comentario = getbyId(id);
            if (comentario == null) {
                throw new RuntimeException("El comentario no existe");
            }

            // Verificar que el contenido no esté vacío
            if (nuevoContenido == null || nuevoContenido.trim().isEmpty()) {
                throw new RuntimeException("El contenido no puede estar vacío");
            }

            // Crear mapa con el campo a actualizar
            Map<String, Object> camposActualizar = new HashMap<>();
            camposActualizar.put("contenido", nuevoContenido.trim());

            // Actualizar el comentario utilizando updatebyId
            boolean actualizado = ComentarioDAO.updatebyId(id, camposActualizar);

            if (!actualizado) {
                throw new RuntimeException("Error al actualizar el comentario");
            }

            return true;
        } catch (Exception e) {
            throw new RuntimeException("Error al actualizar el comentario: " + e.getMessage());
        }
    }

    public static List<Comentario> getbyPublicacion (Integer id){
        Publicacion publicacion = PublicacionSrv.getbyId(id);
        List<Comentario> listaComentarios = new ArrayList<Comentario>();
        if (!publicacion.getContenido().isEmpty()){
            List<Integer> listaid = ComentarioDAO.getbyPublicacion(publicacion.getId());
            for (Integer idcomentario : listaid){
                listaComentarios.add(getbyId(idcomentario));
            }
        }
        return listaComentarios;
    }

    public static List<Comentario> getbyAutor (Integer id){
        List<Integer> listaid = ComentarioDAO.getbyAutor(id);
        List<Comentario> listaComentarios = new ArrayList<Comentario>();
        for (Integer idComentario : listaid){
            listaComentarios.add(getbyId(idComentario));
        }
        return listaComentarios;
    }

    public static boolean Like (Integer comentarioid, Integer usuarioId){
        boolean hecho = ComentarioDAO.DarLike(comentarioid, usuarioId);
        return hecho;
    }

    public static boolean Unlike (Integer comentarioid, Integer usuarioId){
        boolean hecho = ComentarioDAO.QuitarLike(comentarioid, usuarioId);
        return hecho;
    }

    public static boolean delete (Integer id){
        return ComentarioDAO.deletebyId(id); //borra primero los likes despues el comentario
    }

    public static boolean likeado(Integer comentarioId, Integer usuarioId) {
        return ComentarioDAO.likeado(comentarioId, usuarioId);
    }

    public static List<ComentarioLikes> getLikesByComentario(Integer comentarioId) {
        return ComentarioDAO.getLikesByComentario(comentarioId);
    }
    
    // Método para obtener todos los comentarios
    public static List<Comentario> getAll() {
        return ComentarioDAO.getAll();
    }
}
