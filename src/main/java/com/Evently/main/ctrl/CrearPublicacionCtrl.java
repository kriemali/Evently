package com.Evently.main.ctrl;

import com.Evently.main.bo.Evento.Evento;
import com.Evently.main.bo.Publicacion.Publicacion;
import com.Evently.main.bo.Usuario;
import com.Evently.main.srv.EventoSrv;
import com.Evently.main.srv.ImagenSrv;
import com.Evently.main.srv.PublicacionSrv;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CrearPublicacionCtrl {

    @GetMapping("/crearpublicacion")
    public String mostrarCrearPublicacion(HttpSession session, Model model) {
        try {
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                return "redirect:/login";
            }

            // Obtener eventos elegibles para crear publicación
            List<Evento> eventosElegibles = EventoSrv.getEventosParaPublicar(usuarioActual.getId());
            
            model.addAttribute("usuario", usuarioActual);
            model.addAttribute("usuarioActual", usuarioActual);
            model.addAttribute("eventosElegibles", eventosElegibles);
            
            return "crearpublicacion";
        } catch (Exception e) {
            return "redirect:/feed?error=Error al cargar la página";
        }
    }

    @PostMapping("/crearpublicacion/crear")
    public String crearPublicacion(
            @RequestParam("eventoId") Integer eventoId,
            @RequestParam("contenido") String contenido,
            @RequestParam(value = "imagenes", required = false) MultipartFile[] imagenes,
            HttpSession session,
            Model model) {
        
        try {
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                return "redirect:/login";
            }

            // Validaciones
            if (contenido == null || contenido.trim().isEmpty()) {
                model.addAttribute("error", "El contenido de la publicación no puede estar vacío");
                return mostrarCrearPublicacion(session, model);
            }

            if (contenido.length() > 255) {
                model.addAttribute("error", "El contenido no puede exceder los 255 caracteres");
                return mostrarCrearPublicacion(session, model);
            }

            if (imagenes != null && imagenes.length > 5) {
                model.addAttribute("error", "No puedes subir más de 5 imágenes");
                return mostrarCrearPublicacion(session, model);
            }

            // Verificar que el usuario no tenga ya una publicación para este evento
            if (PublicacionSrv.existePublicacionUsuarioEvento(usuarioActual.getId(), eventoId)) {
                model.addAttribute("error", "Ya tienes una publicación para este evento");
                return mostrarCrearPublicacion(session, model);
            }

            // Crear la publicación
            Publicacion nuevaPublicacion = new Publicacion();
            nuevaPublicacion.setAutor(usuarioActual.getId());
            nuevaPublicacion.setEvento(eventoId);
            nuevaPublicacion.setContenido(contenido.trim());
            nuevaPublicacion.setfcreacion(new Timestamp(System.currentTimeMillis()));

            PublicacionSrv publicacionSrv = new PublicacionSrv();
            int publicacionId = publicacionSrv.insert(nuevaPublicacion);

            if (publicacionId <= 0) {
                model.addAttribute("error", "Error al crear la publicación");
                return mostrarCrearPublicacion(session, model);
            }

            // Procesar imágenes si las hay
            if (imagenes != null && imagenes.length > 0) {
                for (int i = 0; i < imagenes.length; i++) {
                    MultipartFile imagen = imagenes[i];
                    if (!imagen.isEmpty()) {
                        try {
                            // Crear la imagen usando el servicio
                            int imagenId = ImagenSrv.insert(imagen.getBytes());
                            if (imagenId > 0) {
                                // Asociar la imagen con la publicación
                                PublicacionSrv.addImagen(publicacionId, imagenId, i + 1);
                            }
                        } catch (Exception e) {
                            // Continuar con las siguientes imágenes
                        }
                    }
                }
            }

            // Redirigir al feed con mensaje de éxito
            return "redirect:/feed?publicacionCreada=true";

        } catch (Exception e) {
            model.addAttribute("error", "Error interno al crear la publicación");
            return mostrarCrearPublicacion(session, model);
        }
    }

    @GetMapping("/api/eventos-elegibles")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getEventosElegibles(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                response.put("error", "Usuario no autenticado");
                return ResponseEntity.status(401).body(response);
            }

            List<Evento> eventosElegibles = EventoSrv.getEventosParaPublicar(usuarioActual.getId());
            response.put("eventos", eventosElegibles);
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", "Error al obtener eventos elegibles");
            return ResponseEntity.status(500).body(response);
        }
    }
}