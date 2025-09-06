package com.Evently.main.srv;

import com.Evently.main.bo.Comentario.Comentario;
import com.Evently.main.bo.Publicacion.Publicacion;
import com.Evently.main.bo.Publicacion.PublicacionImagen;
import com.Evently.main.dao.PublicacionDAO;
import com.Evently.main.dao.UsuarioDAO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PublicacionSrv {
    public int insert(Publicacion publicacion) {
        Integer publicacionid = 0;
        boolean existe = UsuarioDAO.userIdExists(publicacion.getAutor());
        if (!existe) {
            throw new RuntimeException("ID del usuario no reconocido");
        }
        
        // Verificar que el usuario no tenga ya una publicación para este evento
        boolean yaExistePublicacion = PublicacionDAO.existePublicacionUsuarioEvento(publicacion.getAutor(), publicacion.getEvento());
        if (yaExistePublicacion) {
            throw new RuntimeException("El usuario ya tiene una publicación para este evento");
        }
        
        publicacionid = PublicacionDAO.insert(publicacion);
        return (publicacionid);
    }

    public static Publicacion getbyId(int idpublicacion){
        Publicacion publicacion = PublicacionDAO.getbyId(idpublicacion);
        return publicacion;
    }

    public boolean update(int idPublicacion, String nuevoContenido) {
        try {
            // Verificar que la publicación existe
            Publicacion publicacion = getbyId(idPublicacion);
            if (publicacion == null) {
                throw new RuntimeException("La publicación no existe");
            }

            // Verificar que el contenido no esté vacío
            if (nuevoContenido == null || nuevoContenido.trim().isEmpty()) {
                throw new RuntimeException("El contenido no puede estar vacío");
            }

            // Crear mapa con el campo a actualizar
            Map<String, Object> camposActualizar = new HashMap<>();
            camposActualizar.put("contenido", nuevoContenido.trim());

            // Actualizar la publicación utilizando updatebyId
            boolean actualizado = PublicacionDAO.updatebyId(idPublicacion, camposActualizar);

            if (!actualizado) {
                throw new RuntimeException("Error al actualizar la publicación");
            }

            return true;
        } catch (Exception e) {
            throw new RuntimeException("Error al actualizar la publicación: " + e.getMessage());
        }
    }

    public static List<Publicacion> getbyAutor(int id){
        boolean UsuarioExiste = UsuarioDAO.userIdExists(id);
        if (!UsuarioExiste){
            throw new RuntimeException("Usuario no existe");
        }
        List<Publicacion> listaDevolver = new ArrayList<>();
        List <Integer>listaIdPublicaciones = PublicacionDAO.getbyAutor(id);
        for (int idPublicacion : listaIdPublicaciones){
            Publicacion publicacionActual = PublicacionDAO.getbyId(idPublicacion);
            listaDevolver.add(publicacionActual);
        }
        return listaDevolver;
    }

    public static boolean Like (Integer publicacionId, Integer usuarioId){
        boolean hecho = PublicacionDAO.DarLike(publicacionId, usuarioId);
        return hecho;
    }

    public static boolean Unlike (Integer publicacionId, Integer usuarioId){
        boolean hecho = PublicacionDAO.QuitarLike(publicacionId, usuarioId);
        return hecho;
    }

    public static List<Publicacion> getbyEvento(int id){
        List<Integer> listaId = PublicacionDAO.getbyEvento(id);
        List<Publicacion> listaDevolver = new ArrayList<Publicacion>();
        for (int idactual : listaId){
            Publicacion publicacionActual = PublicacionDAO.getbyId(idactual);
            listaDevolver.add(publicacionActual);
        }
        return listaDevolver;
    }

    public static List<Publicacion> Feed (Integer usuarioid){
        List<Integer> Amigos = UsuarioDAO.getAmigos(usuarioid);
        List<Publicacion> feed = new ArrayList<>();
        for (Integer id : Amigos){
            List<Integer> idpublicaciones = PublicacionDAO.getMostRecentPublicaciones(id);
            for (Integer idpubli : idpublicaciones){
                Publicacion publicacion = getbyId(idpubli);
                feed.add(publicacion);
            }
        }
        feed.sort((p1, p2) -> {
            if (p1.getfcreacion() == null && p2.getfcreacion() == null) return 0;
            if (p1.getfcreacion() == null) return 1;
            if (p2.getfcreacion() == null) return -1;
            return p2.getfcreacion().compareTo(p1.getfcreacion());
        });
        return feed;
    }

    public static List<Publicacion> MostRecent (Integer usuarioid){
        List<Integer> publicacionesid = PublicacionDAO.getMostRecentPublicaciones(usuarioid);
        List<Publicacion> publicaciones = new ArrayList<Publicacion>();
        for (Integer id : publicacionesid){
            publicaciones.add(getbyId(id));
        }
        return publicaciones;
    }

    public static List<Comentario> getComentarios (Integer id){
        List<Comentario> listacomentarios = ComentarioSrv.getbyPublicacion(id);
        return listacomentarios;
    }

    public static boolean delete (Integer id){
        //Obtener primero todos los comentarios relacionados con la publicacion para borrarlos
        List<Comentario> listacomentarios = getComentarios(id);
        for (Comentario comentario : listacomentarios){
            ComentarioSrv.delete(comentario.getId()); //se borran todos los comentarios de la publicacion
        }
        //Una vez borradas las dependencias ya se puede borrar la publicacion en cuestion
        return PublicacionDAO.deletebyId(id);
    }

    public static List<Integer> getImagenes (Integer id){
        List<PublicacionImagen> listaimagenesid = PublicacionDAO.getImagenes(id);
        List<Integer> idimagenes = new ArrayList<Integer>();
        for (PublicacionImagen idimagen : listaimagenesid){
            idimagenes.add(idimagen.getImagenId());
        }
        return idimagenes;
    }

    public static boolean addImagen(Integer publicacionId, Integer imagenId, Integer orden) {
        return PublicacionDAO.addImagen(publicacionId, imagenId, orden);
    }

    public static boolean existePublicacionUsuarioEvento(Integer autorId, Integer eventoId) {
        return PublicacionDAO.existePublicacionUsuarioEvento(autorId, eventoId);
    }

    public static boolean likeado(Integer publicacionId, Integer usuarioId) {
        return PublicacionDAO.likeado(publicacionId, usuarioId);
    }

    public static List<com.Evently.main.bo.Publicacion.PublicacionLikes> getLikesByPublicacion(Integer publicacionId) {
        return PublicacionDAO.getLikesByPublicacion(publicacionId);
    }

    // Método para obtener las imágenes de una publicación como objetos PublicacionImagen
    public static List<PublicacionImagen> getImagenesCompletas(Integer publicacionId) {
        return PublicacionDAO.getImagenes(publicacionId);
    }

    // Método para obtener los 2 comentarios más recientes de una publicación
    public static List<Comentario> getComentariosRecientes(Integer publicacionId, int limite) {
        List<Comentario> todosComentarios = getComentarios(publicacionId);
        // Ordenar por fecha de creación descendente (más recientes primero)
        todosComentarios.sort((c1, c2) -> {
            if (c1.getFcreacion() == null && c2.getFcreacion() == null) return 0;
            if (c1.getFcreacion() == null) return 1;
            if (c2.getFcreacion() == null) return -1;
            return c2.getFcreacion().compareTo(c1.getFcreacion());
        });
        
        // Limitar a los más recientes
        return todosComentarios.size() > limite ? 
               todosComentarios.subList(0, limite) : 
               todosComentarios;
    }

    // Método para contar los likes de una publicación
    public static int contarLikes(Integer publicacionId) {
        return getLikesByPublicacion(publicacionId).size();
    }
    
    // Método para obtener todas las publicaciones
    public static List<Publicacion> getAll() {
        return PublicacionDAO.getAll();
    }
}

