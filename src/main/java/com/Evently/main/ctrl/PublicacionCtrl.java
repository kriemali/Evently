package com.Evently.main.ctrl;

import com.Evently.main.bo.Comentario.Comentario;
import com.Evently.main.bo.Evento.Evento;
import com.Evently.main.bo.Publicacion.Publicacion;
import com.Evently.main.bo.Usuario;
import com.Evently.main.srv.ComentarioSrv;
import com.Evently.main.srv.EventoSrv;
import com.Evently.main.srv.PublicacionSrv;
import com.Evently.main.srv.UsuarioSrv;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/publicacion")
public class PublicacionCtrl {

    @GetMapping("/{publicacionId}")
    public String mostrarPublicacion(@PathVariable Integer publicacionId, HttpSession session, Model model) {
        try {
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                return "redirect:/login";
            }

            // Obtener la publicación
            Publicacion publicacion = PublicacionSrv.getbyId(publicacionId);
            System.out.println("DEBUG: Cargando publicación con ID = " + publicacionId);
            System.out.println("DEBUG: Publicación encontrada = " + (publicacion != null ? publicacion.getId() : "null"));
            if (publicacion == null) {
                return "redirect:/feed?error=Publicación no encontrada";
            }

            // Obtener información del autor
            UsuarioSrv usuarioSrv = new UsuarioSrv();
            Usuario autor = usuarioSrv.getbyId(publicacion.getAutor());
            
            // Obtener información del evento
            Evento evento = EventoSrv.getbyid(publicacion.getEvento());
            
            // Obtener imágenes de la publicación
            List<Integer> imagenesIds = PublicacionSrv.getImagenes(publicacionId);
            
            // Obtener comentarios
            List<Comentario> comentarios = PublicacionSrv.getComentarios(publicacionId);
            
            // Verificar si el usuario actual ha dado like a la publicación
            boolean usuarioHaDadoLike = PublicacionSrv.likeado(publicacionId, usuarioActual.getId());
            
            // Contar likes de la publicación
            int totalLikes = PublicacionSrv.getLikesByPublicacion(publicacionId).size();
            
            // Verificar si el usuario puede editar la publicación (autor o admin)
            boolean puedeEditar = publicacion.getAutor().equals(usuarioActual.getId()) || usuarioActual.isAdmin();

            // Preparar información de comentarios con sus autores y likes
            Map<Integer, Usuario> autoresComentarios = new HashMap<>();
            Map<Integer, Boolean> comentariosLikeados = new HashMap<>();
            Map<Integer, Integer> likesComentarios = new HashMap<>();
            Map<Integer, Boolean> comentariosPuedenEditar = new HashMap<>();
            
            for (Comentario comentario : comentarios) {
                // Obtener autor del comentario
                Usuario autorComentario = usuarioSrv.getbyId(comentario.getAutor());
                autoresComentarios.put(comentario.getId(), autorComentario);
                
                // Verificar si el usuario actual ha dado like al comentario
                boolean comentarioLikeado = ComentarioSrv.likeado(comentario.getId(), usuarioActual.getId());
                comentariosLikeados.put(comentario.getId(), comentarioLikeado);
                
                // Contar likes del comentario
                int likesComentario = ComentarioSrv.getLikesByComentario(comentario.getId()).size();
                likesComentarios.put(comentario.getId(), likesComentario);
                
                // Verificar si el usuario puede editar este comentario (autor del comentario o admin)
                boolean puedeEditarComentario = comentario.getAutor().equals(usuarioActual.getId()) || usuarioActual.isAdmin();
                comentariosPuedenEditar.put(comentario.getId(), puedeEditarComentario);
            }

            // Añadir atributos al modelo
            model.addAttribute("usuario", usuarioActual);
            model.addAttribute("publicacion", publicacion);
            model.addAttribute("autor", autor);
            model.addAttribute("evento", evento);
            model.addAttribute("imagenesIds", imagenesIds);
            model.addAttribute("comentarios", comentarios);
            model.addAttribute("usuarioHaDadoLike", usuarioHaDadoLike);
            model.addAttribute("totalLikes", totalLikes);
            model.addAttribute("puedeEditar", puedeEditar);
            model.addAttribute("autoresComentarios", autoresComentarios);
            model.addAttribute("comentariosLikeados", comentariosLikeados);
            model.addAttribute("likesComentarios", likesComentarios);
            model.addAttribute("comentariosPuedenEditar", comentariosPuedenEditar);

            return "publicacion";
        } catch (Exception e) {
            System.out.println("Error en PublicacionCtrl.mostrarPublicacion: " + e);
            e.printStackTrace();
            return "redirect:/feed?error=Error al cargar la publicación";
        }
    }

    @PostMapping("/{publicacionId}/like")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> toggleLike(@PathVariable Integer publicacionId, HttpSession session) {
        System.out.println("DEBUG: toggleLike recibido con publicacionId = " + publicacionId);
        Map<String, Object> response = new HashMap<>();
        try {
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                response.put("error", "Usuario no autenticado");
                return ResponseEntity.status(401).body(response);
            }

            boolean yaLikeado = PublicacionSrv.likeado(publicacionId, usuarioActual.getId());
            boolean resultado;
            
            if (yaLikeado) {
                resultado = PublicacionSrv.Unlike(publicacionId, usuarioActual.getId());
                response.put("accion", "unlike");
            } else {
                resultado = PublicacionSrv.Like(publicacionId, usuarioActual.getId());
                response.put("accion", "like");
            }

            if (resultado) {
                int totalLikes = PublicacionSrv.getLikesByPublicacion(publicacionId).size();
                response.put("success", true);
                response.put("totalLikes", totalLikes);
                response.put("likeado", !yaLikeado);
            } else {
                response.put("error", "Error al procesar el like");
                return ResponseEntity.status(500).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("Error en PublicacionCtrl.toggleLike: " + e);
            response.put("error", "Error interno del servidor");
            return ResponseEntity.status(500).body(response);
        }
    }

    @PostMapping("/{publicacionId}/comentario")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> crearComentario(
            @PathVariable Integer publicacionId,
            @RequestParam("contenido") String contenido,
            HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        try {
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                response.put("error", "Usuario no autenticado");
                return ResponseEntity.status(401).body(response);
            }

            if (contenido == null || contenido.trim().isEmpty()) {
                response.put("error", "El contenido del comentario no puede estar vacío");
                return ResponseEntity.status(400).body(response);
            }

            if (contenido.length() > 500) {
                response.put("error", "El comentario no puede exceder los 500 caracteres");
                return ResponseEntity.status(400).body(response);
            }

            // Crear el comentario
            Comentario nuevoComentario = new Comentario();
            nuevoComentario.setAutor(usuarioActual.getId());
            nuevoComentario.setPublicacion(publicacionId);
            nuevoComentario.setContenido(contenido.trim());
            nuevoComentario.setFcreacion(new Timestamp(System.currentTimeMillis()));

            int comentarioId = ComentarioSrv.insert(publicacionId, usuarioActual.getId(), nuevoComentario);

            if (comentarioId > 0) {
                // Obtener el comentario creado con toda la información
                Comentario comentarioCreado = ComentarioSrv.getbyId(comentarioId);
                UsuarioSrv usuarioSrv = new UsuarioSrv();
                Usuario autorComentario = usuarioSrv.getbyId(comentarioCreado.getAutor());

                Map<String, Object> comentarioData = new HashMap<>();
                comentarioData.put("id", comentarioCreado.getId());
                comentarioData.put("contenido", comentarioCreado.getContenido());
                comentarioData.put("fecha", comentarioCreado.getFcreacion());
                comentarioData.put("autorId", autorComentario.getId());
                comentarioData.put("autorNombre", autorComentario.getFullname());
                comentarioData.put("autorUsername", autorComentario.getUsername());
                comentarioData.put("autorFotoId", autorComentario.getFotoId());
                comentarioData.put("likes", 0);
                comentarioData.put("likeado", false);

                response.put("success", true);
                response.put("comentario", comentarioData);
            } else {
                response.put("error", "Error al crear el comentario");
                return ResponseEntity.status(500).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("Error en PublicacionCtrl.crearComentario: " + e);
            response.put("error", "Error interno del servidor");
            return ResponseEntity.status(500).body(response);
        }
    }

    @PostMapping("/comentario/{comentarioId}/like")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> toggleComentarioLike(@PathVariable Integer comentarioId, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                response.put("error", "Usuario no autenticado");
                return ResponseEntity.status(401).body(response);
            }

            boolean yaLikeado = ComentarioSrv.likeado(comentarioId, usuarioActual.getId());
            boolean resultado;
            
            if (yaLikeado) {
                resultado = ComentarioSrv.Unlike(comentarioId, usuarioActual.getId());
                response.put("accion", "unlike");
            } else {
                resultado = ComentarioSrv.Like(comentarioId, usuarioActual.getId());
                response.put("accion", "like");
            }

            if (resultado) {
                int totalLikes = ComentarioSrv.getLikesByComentario(comentarioId).size();
                response.put("success", true);
                response.put("totalLikes", totalLikes);
                response.put("likeado", !yaLikeado);
            } else {
                response.put("error", "Error al procesar el like");
                return ResponseEntity.status(500).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("Error en PublicacionCtrl.toggleComentarioLike: " + e);
            response.put("error", "Error interno del servidor");
            return ResponseEntity.status(500).body(response);
        }
    }

    @PostMapping("/{publicacionId}/editar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> editarPublicacion(
            @PathVariable Integer publicacionId,
            @RequestParam("contenido") String contenido,
            HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        try {
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                response.put("error", "Usuario no autenticado");
                return ResponseEntity.status(401).body(response);
            }

            Publicacion publicacion = PublicacionSrv.getbyId(publicacionId);
            if (publicacion == null) {
                response.put("error", "Publicación no encontrada");
                return ResponseEntity.status(404).body(response);
            }

            // Verificar permisos
            boolean puedeEditar = publicacion.getAutor().equals(usuarioActual.getId()) || usuarioActual.isAdmin();
            if (!puedeEditar) {
                response.put("error", "No tienes permisos para editar esta publicación");
                return ResponseEntity.status(403).body(response);
            }

            if (contenido == null || contenido.trim().isEmpty()) {
                response.put("error", "El contenido no puede estar vacío");
                return ResponseEntity.status(400).body(response);
            }

            if (contenido.length() > 255) {
                response.put("error", "El contenido no puede exceder los 255 caracteres");
                return ResponseEntity.status(400).body(response);
            }

            PublicacionSrv publicacionSrv = new PublicacionSrv();
            boolean resultado = publicacionSrv.update(publicacionId, contenido.trim());

            if (resultado) {
                response.put("success", true);
                response.put("nuevoContenido", contenido.trim());
            } else {
                response.put("error", "Error al actualizar la publicación");
                return ResponseEntity.status(500).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("Error en PublicacionCtrl.editarPublicacion: " + e);
            response.put("error", "Error interno del servidor");
            return ResponseEntity.status(500).body(response);
        }
    }

    @PostMapping("/comentario/{comentarioId}/editar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> editarComentario(
            @PathVariable Integer comentarioId,
            @RequestParam("contenido") String contenido,
            HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        try {
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                response.put("error", "Usuario no autenticado");
                return ResponseEntity.status(401).body(response);
            }

            Comentario comentario = ComentarioSrv.getbyId(comentarioId);
            if (comentario == null) {
                response.put("error", "Comentario no encontrado");
                return ResponseEntity.status(404).body(response);
            }

            // Verificar permisos
            boolean puedeEditar = comentario.getAutor().equals(usuarioActual.getId()) || usuarioActual.isAdmin();
            if (!puedeEditar) {
                response.put("error", "No tienes permisos para editar este comentario");
                return ResponseEntity.status(403).body(response);
            }

            if (contenido == null || contenido.trim().isEmpty()) {
                response.put("error", "El contenido no puede estar vacío");
                return ResponseEntity.status(400).body(response);
            }

            if (contenido.length() > 500) {
                response.put("error", "El contenido no puede exceder los 500 caracteres");
                return ResponseEntity.status(400).body(response);
            }

            boolean resultado = ComentarioSrv.update(comentarioId, contenido.trim());

            if (resultado) {
                response.put("success", true);
                response.put("nuevoContenido", contenido.trim());
            } else {
                response.put("error", "Error al actualizar el comentario");
                return ResponseEntity.status(500).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("Error en PublicacionCtrl.editarComentario: " + e);
            response.put("error", "Error interno del servidor");
            return ResponseEntity.status(500).body(response);
        }
    }

    @DeleteMapping("/comentario/{comentarioId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> eliminarComentario(@PathVariable Integer comentarioId, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                response.put("error", "Usuario no autenticado");
                return ResponseEntity.status(401).body(response);
            }

            Comentario comentario = ComentarioSrv.getbyId(comentarioId);
            if (comentario == null) {
                response.put("error", "Comentario no encontrado");
                return ResponseEntity.status(404).body(response);
            }

            // Verificar permisos
            boolean puedeEliminar = comentario.getAutor().equals(usuarioActual.getId()) || usuarioActual.isAdmin();
            if (!puedeEliminar) {
                response.put("error", "No tienes permisos para eliminar este comentario");
                return ResponseEntity.status(403).body(response);
            }

            boolean resultado = ComentarioSrv.delete(comentarioId);

            if (resultado) {
                response.put("success", true);
                response.put("message", "Comentario eliminado correctamente");
            } else {
                response.put("error", "Error al eliminar el comentario");
                return ResponseEntity.status(500).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("Error en PublicacionCtrl.eliminarComentario: " + e);
            response.put("error", "Error interno del servidor");
            return ResponseEntity.status(500).body(response);
        }
    }

    @DeleteMapping("/{publicacionId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> eliminarPublicacion(@PathVariable Integer publicacionId, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                response.put("error", "Usuario no autenticado");
                return ResponseEntity.status(401).body(response);
            }

            Publicacion publicacion = PublicacionSrv.getbyId(publicacionId);
            if (publicacion == null) {
                response.put("error", "Publicación no encontrada");
                return ResponseEntity.status(404).body(response);
            }

            // Verificar permisos
            boolean puedeEliminar = publicacion.getAutor().equals(usuarioActual.getId()) || usuarioActual.isAdmin();
            if (!puedeEliminar) {
                response.put("error", "No tienes permisos para eliminar esta publicación");
                return ResponseEntity.status(403).body(response);
            }

            boolean resultado = PublicacionSrv.delete(publicacionId);

            if (resultado) {
                response.put("success", true);
                response.put("message", "Publicación eliminada correctamente");
            } else {
                response.put("error", "Error al eliminar la publicación");
                return ResponseEntity.status(500).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("Error en PublicacionCtrl.eliminarPublicacion: " + e);
            response.put("error", "Error interno del servidor");
            return ResponseEntity.status(500).body(response);
        }
    }
}
