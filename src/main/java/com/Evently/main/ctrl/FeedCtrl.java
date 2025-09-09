package com.Evently.main.ctrl;

import com.Evently.main.bo.Comentario.Comentario;
import com.Evently.main.bo.Evento.Evento;
import com.Evently.main.bo.Evento.EventoImagen;
import com.Evently.main.bo.Publicacion.Publicacion;
import com.Evently.main.bo.Publicacion.PublicacionImagen;
import com.Evently.main.bo.Usuario;
import com.Evently.main.srv.EventoSrv;
import com.Evently.main.srv.PublicacionSrv;
import com.Evently.main.srv.UsuarioSrv;
import com.Evently.main.srv.ConfirmacionParticipacionSrv;
import com.Evently.main.srv.SimpleTimezoneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/feed")
public class FeedCtrl {

    @Autowired
    private ConfirmacionParticipacionSrv confirmacionParticipacionSrv;
    
    @Autowired
    private SimpleTimezoneService timezoneService;

    @GetMapping("")
    public String mostrarFeed(@RequestParam(value = "tipo", defaultValue = "eventos") String tipo, 
                              HttpSession session, Model model) {
        // Verificar si el usuario está logueado
        if (session.getAttribute("UsuarioActual") == null) {
            return "redirect:/";
        }
        
        try {
            // Obtener usuario actual
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            
            // Recargar usuario desde la base de datos para obtener datos actualizados
            UsuarioSrv usuarioSrv = new UsuarioSrv();
            usuarioActual = usuarioSrv.getbyId(usuarioActual.getId());
            
            // Determinar qué tipo de feed mostrar
            model.addAttribute("tipoFeed", tipo);
            model.addAttribute("usuarioActual", usuarioActual);
            
            if ("publicaciones".equals(tipo)) {
                cargarFeedPublicaciones(usuarioActual, model);
            } else {
                cargarFeedEventos(usuarioActual, model);
            }
            
        } catch (Exception e) {
            model.addAttribute("error", "Error cargando el feed");
        }
        
        return "feed";
    }
    
    private void cargarFeedEventos(Usuario usuarioActual, Model model) {
        try {
            // Cargar eventos futuros para el feed
            List<Evento> todosLosEventos = EventoSrv.getFeed(); // Solo eventos que aún no han ocurrido
            
            // Detectar zona horaria del usuario (por defecto Europe/Madrid)
            String userTimezone = timezoneService.detectUserTimezone("Europe/Madrid");
            
            // Crear mapas para almacenar las imágenes, organizadores y participación de cada evento
            Map<Integer, List<EventoImagen>> imagenesEventos = new HashMap<>();
            Map<Integer, String> organizadoresEventos = new HashMap<>();
            Map<Integer, Boolean> participacionEventos = new HashMap<>();
            Map<Integer, Boolean> participacionPendienteEventos = new HashMap<>();
            
            // Agregar información adicional para cada evento
            UsuarioSrv usuarioSrv = new UsuarioSrv();
            for (Evento evento : todosLosEventos) {
                // Convertir fecha UTC a zona horaria del usuario
                LocalDateTime fechaLocal = timezoneService.fromUTC(evento.getFecha(), userTimezone);
                evento.setFecha(fechaLocal);
                
                // Obtener información del organizador
                Usuario organizador = usuarioSrv.getbyId(evento.getOrganizador());
                if (organizador != null) {
                    organizadoresEventos.put(evento.getId(), organizador.getUsername());
                } else {
                    organizadoresEventos.put(evento.getId(), "Usuario desconocido");
                }
                
                // Obtener las imágenes del evento (ya ordenadas por el DAO)
                List<EventoImagen> imagenes = EventoSrv.getImagenes(evento.getId());
                imagenesEventos.put(evento.getId(), imagenes);
                
                // Verificar si el usuario actual participa en el evento
                boolean participa = EventoSrv.isUserParticipant(evento.getId(), usuarioActual.getId());
                participacionEventos.put(evento.getId(), participa);
                
                // Verificar si el usuario tiene participación pendiente de confirmación
                boolean participacionPendiente = EventoSrv.isUserPendingParticipant(evento.getId(), usuarioActual.getId());
                participacionPendienteEventos.put(evento.getId(), participacionPendiente);
            }
            
            // Pasar los eventos, sus imágenes, organizadores y participación al modelo
            model.addAttribute("eventos", todosLosEventos);
            model.addAttribute("imagenesEventos", imagenesEventos);
            model.addAttribute("organizadoresEventos", organizadoresEventos);
            model.addAttribute("participacionEventos", participacionEventos);
            model.addAttribute("participacionPendienteEventos", participacionPendienteEventos);
        } catch (Exception e) {
            model.addAttribute("error", "Error cargando eventos del feed");
        }
    }
    
    private void cargarFeedPublicaciones(Usuario usuarioActual, Model model) {
        // Obtener publicaciones de amigos
        List<Publicacion> publicaciones = PublicacionSrv.Feed(usuarioActual.getId());
        
        // Crear mapas para almacenar información adicional de cada publicación
        Map<Integer, String> autoresPublicaciones = new HashMap<>();
        Map<Integer, String> eventosPublicaciones = new HashMap<>();
        Map<Integer, List<PublicacionImagen>> imagenesPublicaciones = new HashMap<>();
        Map<Integer, List<Comentario>> comentariosPublicaciones = new HashMap<>();
        Map<Integer, Map<Integer, String>> autoresComentarios = new HashMap<>();
        Map<Integer, Integer> likesPublicaciones = new HashMap<>();
        Map<Integer, Boolean> likeadoPublicaciones = new HashMap<>();
        
        UsuarioSrv usuarioSrv = new UsuarioSrv();
        
        for (Publicacion publicacion : publicaciones) {
            // Obtener información del autor
            Usuario autor = usuarioSrv.getbyId(publicacion.getAutor());
            if (autor != null) {
                autoresPublicaciones.put(publicacion.getId(), autor.getUsername());
            } else {
                autoresPublicaciones.put(publicacion.getId(), "Usuario desconocido");
            }
            
            // Obtener información del evento relacionado
            if (publicacion.getEvento() != null) {
                Evento evento = EventoSrv.getbyid(publicacion.getEvento());
                if (evento != null) {
                    eventosPublicaciones.put(publicacion.getId(), evento.getNombre());
                } else {
                    eventosPublicaciones.put(publicacion.getId(), "Evento no disponible");
                }
            }
            
            // Obtener imágenes de la publicación
            List<PublicacionImagen> imagenes = PublicacionSrv.getImagenesCompletas(publicacion.getId());
            imagenesPublicaciones.put(publicacion.getId(), imagenes);
            
            // Obtener los 2 comentarios más recientes
            List<Comentario> comentarios = PublicacionSrv.getComentariosRecientes(publicacion.getId(), 2);
            comentariosPublicaciones.put(publicacion.getId(), comentarios);
            
            // Obtener nombres de autores de comentarios
            Map<Integer, String> autoresComentarioPublicacion = new HashMap<>();
            for (Comentario comentario : comentarios) {
                Usuario autorComentario = usuarioSrv.getbyId(comentario.getAutor());
                if (autorComentario != null) {
                    autoresComentarioPublicacion.put(comentario.getId(), autorComentario.getUsername());
                } else {
                    autoresComentarioPublicacion.put(comentario.getId(), "Usuario desconocido");
                }
            }
            autoresComentarios.put(publicacion.getId(), autoresComentarioPublicacion);
            
            // Contar likes y verificar si el usuario actual ha dado like
            int cantidadLikes = PublicacionSrv.contarLikes(publicacion.getId());
            likesPublicaciones.put(publicacion.getId(), cantidadLikes);
            
            boolean yaLikeado = PublicacionSrv.likeado(publicacion.getId(), usuarioActual.getId());
            likeadoPublicaciones.put(publicacion.getId(), yaLikeado);
        }
        
        // Pasar las publicaciones y toda la información adicional al modelo
        model.addAttribute("publicaciones", publicaciones);
        model.addAttribute("autoresPublicaciones", autoresPublicaciones);
        model.addAttribute("eventosPublicaciones", eventosPublicaciones);
        model.addAttribute("imagenesPublicaciones", imagenesPublicaciones);
        model.addAttribute("comentariosPublicaciones", comentariosPublicaciones);
        model.addAttribute("autoresComentarios", autoresComentarios);
        model.addAttribute("likesPublicaciones", likesPublicaciones);
        model.addAttribute("likeadoPublicaciones", likeadoPublicaciones);
    }
    
    @GetMapping("/evento/{eventoId}/imagenes")
    @ResponseBody
    public Map<String, Object> obtenerImagenesEvento(@PathVariable Integer eventoId, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar si el usuario está logueado
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("error", "Usuario no autenticado");
                return response;
            }
            
            // Obtener las imágenes del evento
            List<EventoImagen> imagenes = EventoSrv.getImagenes(eventoId);
            response.put("imagenes", imagenes);
            response.put("success", true);
            
        } catch (Exception e) {
            response.put("error", "Error obteniendo imágenes del evento");
            response.put("success", false);
        }
        
        return response;
    }
    
    @PostMapping("/evento/{eventoId}/participar")
    @ResponseBody
    public Map<String, Object> toggleParticipacion(@PathVariable Integer eventoId, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar si el usuario está logueado
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("error", "Usuario no autenticado");
                response.put("success", false);
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            Integer usuarioId = usuarioActual.getId();
            
            // Verificar si el usuario ya participa
            boolean yaParticipa = EventoSrv.isUserParticipant(eventoId, usuarioId);
            
            boolean resultado;
            String mensaje;
            
            if (yaParticipa) {
                // Cancelar participación
                resultado = EventoSrv.noparticipar(eventoId, usuarioId);
                mensaje = resultado ? "Participación cancelada" : "Error cancelando participación";
            } else {
                // Verificar si ya tiene participación pendiente
                boolean participacionPendiente = EventoSrv.isUserPendingParticipant(eventoId, usuarioId);
                if (participacionPendiente) {
                    response.put("success", false);
                    response.put("error", "Ya tienes una solicitud de participación pendiente. Revisa tu correo para confirmar.");
                    return response;
                }
                
                // Solicitar participación (enviar email de confirmación)
                Map<String, Object> solicitudResult = confirmacionParticipacionSrv.solicitarParticipacion(eventoId, usuarioId);
                resultado = (Boolean) solicitudResult.get("success");
                mensaje = resultado ? (String) solicitudResult.get("message") : (String) solicitudResult.get("error");
            }
            
            response.put("success", resultado);
            response.put("message", mensaje);
            
            // Si se solicitó participación exitosamente, indicar que está pendiente
            if (resultado && !yaParticipa) {
                response.put("participa", false); // No está participando aún, está pendiente
                response.put("pendiente", true);
            } else if (resultado && yaParticipa) {
                response.put("participa", false); // Ya no participa (se canceló)
                response.put("pendiente", false);
            } else {
                response.put("participa", yaParticipa); // Estado actual
                response.put("pendiente", false);
            }
            
        } catch (Exception e) {
            response.put("error", "Error interno del servidor");
            response.put("success", false);
        }
        
        return response;
    }
    
    @PostMapping("/publicacion/{publicacionId}/like")
    @ResponseBody
    public Map<String, Object> toggleLikePublicacion(@PathVariable Integer publicacionId, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar si el usuario está logueado
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("error", "Usuario no autenticado");
                response.put("success", false);
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            Integer usuarioId = usuarioActual.getId();
            
            // Verificar si el usuario ya ha dado like
            boolean yaLikeado = PublicacionSrv.likeado(publicacionId, usuarioId);
            
            boolean resultado;
            String mensaje;
            
            if (yaLikeado) {
                // Quitar like
                resultado = PublicacionSrv.Unlike(publicacionId, usuarioId);
                mensaje = resultado ? "Like eliminado" : "Error eliminando like";
            } else {
                // Dar like
                resultado = PublicacionSrv.Like(publicacionId, usuarioId);
                mensaje = resultado ? "Like agregado" : "Error agregando like";
            }
            
            // Obtener el nuevo conteo de likes
            int nuevoCantidadLikes = PublicacionSrv.contarLikes(publicacionId);
            
            response.put("success", resultado);
            response.put("message", mensaje);
            response.put("likeado", !yaLikeado);
            response.put("cantidadLikes", nuevoCantidadLikes);
            
        } catch (Exception e) {
            response.put("error", "Error interno del servidor");
            response.put("success", false);
        }
        
        return response;
    }
    //todo  Agrandar imagenes a tamaño completo pero manteniendo un límite cuadrado modificable al crear el evento. Añadir las categorias
}
