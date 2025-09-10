package com.Evently.main.ctrl;

import com.Evently.main.bo.Usuario;
import com.Evently.main.bo.SolicitudAmistadDTO;
import com.Evently.main.bo.Evento.EventoParticipante;
import com.Evently.main.bo.Publicacion.Publicacion;
import com.Evently.main.srv.UsuarioSrv;
import com.Evently.main.srv.PublicacionSrv;
import com.Evently.main.srv.ImagenSrv;
import com.Evently.main.dao.EventoDAO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/perfil")
public class PerfilCtrl {
    
    @Autowired
    private UsuarioSrv usuarioSrv;
    
    @GetMapping
    public String mostrarPerfil(HttpSession session, Model model) {
        // Verificar si el usuario está logueado
        if (session.getAttribute("UsuarioActual") == null) {
            return "redirect:/";
        }
        
        try {
            // Obtener usuario actual (es el mismo que el perfil que se muestra)
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            Integer userId = usuarioActual.getId();
            
            // El perfil siempre es del usuario logueado
            Usuario usuarioPerfil = usuarioSrv.getbyId(userId);
            // Esta vista siempre es para el perfil propio
            
            // Obtener estadísticas del usuario
            // Contar eventos en los que participa
            int totalEventos = 0;
            
            // Contar todos los eventos donde participa este usuario
            List<Integer> todosLosEventos = EventoDAO.buscador(""); // Obtener todos los eventos
            for (Integer eventoId : todosLosEventos) {
                List<EventoParticipante> participantesEvento = EventoDAO.getParticipantes(eventoId);
                for (EventoParticipante participante : participantesEvento) {
                    if (participante.getUsuarioId().equals(userId)) {
                        totalEventos++;
                        break;
                    }
                }
            }
            
            // Obtener lista de amigos del usuario

            List<Usuario> listaAmigos = usuarioSrv.getAmigos(userId);
            int numeroAmigos = listaAmigos.size();
            
            // Limitar a 10 amigos para mostrar inicialmente
            List<Usuario> amigosMostrados = listaAmigos;
            if (listaAmigos.size() > 10) {
                amigosMostrados = listaAmigos.subList(0, 10);
            }
            
            // Obtener publicaciones recientes del usuario (máximo 9 para grid 3x3)
            List<Publicacion> publicacionesRecientes = PublicacionSrv.getbyAutor(userId);
            
            // Limitar a 9 publicaciones más recientes
            if (publicacionesRecientes.size() > 9) {
                publicacionesRecientes = publicacionesRecientes.subList(0, 9);
            }
            
            // Crear un mapa con el ID de la primera imagen de cada publicación (igual que foto de perfil)
            Map<Integer, Integer> primeraImagenPorPublicacion = new HashMap<>();
            for (Publicacion publicacion : publicacionesRecientes) {
                List<Integer> imagenes = PublicacionSrv.getImagenes(publicacion.getId());
                if (imagenes != null && !imagenes.isEmpty()) {
                    // Guardar solo el ID de la primera imagen, igual que fotoPerfilId
                    primeraImagenPorPublicacion.put(publicacion.getId(), imagenes.get(0));
                }
            }
            
            // Verificar si el usuario tiene foto de perfil válida
            Integer fotoId = usuarioPerfil.getFotoId();
            if (fotoId == null || fotoId <= 0) {
                fotoId = null;
            }
            
            // Obtener solicitudes pendientes del usuario actual
            List<SolicitudAmistadDTO> solicitudesPendientes = usuarioSrv.getSolicitudesDetalladas(userId);
            
            // Pasar datos al modelo
            model.addAttribute("usuarioActual", usuarioActual);
            model.addAttribute("usuarioPerfil", usuarioPerfil);
            model.addAttribute("totalEventos", totalEventos);
            model.addAttribute("numeroAmigos", numeroAmigos);
            model.addAttribute("listaAmigos", listaAmigos);
            model.addAttribute("amigosMostrados", amigosMostrados);
            model.addAttribute("publicacionesRecientes", publicacionesRecientes);
            model.addAttribute("primeraImagenPorPublicacion", primeraImagenPorPublicacion);
            model.addAttribute("fotoPerfilId", fotoId);
            model.addAttribute("solicitudesPendientes", solicitudesPendientes);
            
            // Pasar valores booleanos específicos
            model.addAttribute("esOrganizador", usuarioPerfil.isOrganizador());
            model.addAttribute("esAdmin", usuarioPerfil.isAdmin());
            
        } catch (Exception e) {
            model.addAttribute("error", "Error cargando el perfil");
            return "error";
        }
        
        return "perfil";
    }

    @PostMapping("/actualizar")
    @ResponseBody
    public Map<String, Object> actualizarPerfil(
            @RequestParam String username,
            @RequestParam String fullname,
            @RequestParam(required = false) String password,
            @RequestParam(required = false) MultipartFile newProfileImage,
            HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar autenticación
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("success", false);
                response.put("error", "Usuario no autenticado");
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            Integer userId = usuarioActual.getId();
            
            // Obtener el usuario actual de la base de datos
            // Usar el servicio inyectado
            Usuario usuarioExistente = usuarioSrv.getbyId(userId);
            
            if (usuarioExistente == null) {
                response.put("success", false);
                response.put("error", "Usuario no encontrado");
                return response;
            }
            
            // Validar que el nuevo username no esté en uso (si cambió)
            if (!usuarioExistente.getUsername().equals(username)) {
                if (usuarioSrv.existeusername(username)) {
                    response.put("success", false);
                    response.put("error", "El nombre de usuario ya está en uso");
                    return response;
                }
            }
            
            // Crear mapa de campos a actualizar
            Map<String, Object> camposActualizar = new HashMap<>();
            
            // Actualizar username si cambió
            if (!usuarioExistente.getUsername().equals(username)) {
                camposActualizar.put("username", username);
            }
            
            // Actualizar nombre completo si cambió
            if (!usuarioExistente.getFullname().equals(fullname)) {
                camposActualizar.put("fullname", fullname);
            }
            
            // Actualizar contraseña si se proporcionó
            if (password != null && !password.trim().isEmpty()) {
                if (password.length() < 6) {
                    response.put("success", false);
                    response.put("error", "La contraseña debe tener al menos 6 caracteres");
                    return response;
                }
                // La contraseña se encriptará en el servicio
                camposActualizar.put("password", password);
            }
            
            // Procesar nueva imagen de perfil si se proporcionó
            Integer nuevaFotoId = null;
            if (newProfileImage != null && !newProfileImage.isEmpty()) {
                try {
                    byte[] imageBytes = newProfileImage.getBytes();
                    
                    // Validar tamaño de imagen (máximo 5MB)
                    if (imageBytes.length > 5 * 1024 * 1024) {
                        response.put("success", false);
                        response.put("error", "La imagen es demasiado grande. Máximo 5MB");
                        return response;
                    }
                    
                    // Insertar nueva imagen
                    nuevaFotoId = ImagenSrv.insert(imageBytes);
                    
                    if (nuevaFotoId > 0) {
                        camposActualizar.put("foto_id", nuevaFotoId);
                    } else {
                        response.put("success", false);
                        response.put("error", "Error al procesar la imagen");
                        return response;
                    }
                } catch (Exception e) {
                    response.put("success", false);
                    response.put("error", "Error procesando la imagen de perfil");
                    return response;
                }
            }
            
            // Actualizar usuario en la base de datos
            boolean actualizado = usuarioSrv.update(userId, camposActualizar);
            
            if (actualizado) {
                // Obtener usuario actualizado
                Usuario usuarioActualizado = usuarioSrv.getbyId(userId);
                
                // Actualizar la sesión
                session.setAttribute("UsuarioActual", usuarioActualizado);
                
                // Preparar respuesta exitosa
                Map<String, Object> usuarioData = new HashMap<>();
                usuarioData.put("id", usuarioActualizado.getId());
                usuarioData.put("username", usuarioActualizado.getUsername());
                usuarioData.put("fullname", usuarioActualizado.getFullname());
                usuarioData.put("fotoId", usuarioActualizado.getFotoId());
                
                response.put("success", true);
                response.put("message", "Perfil actualizado exitosamente");
                response.put("usuario", usuarioData);
                
            } else {
                response.put("success", false);
                response.put("error", "Error actualizando el perfil en la base de datos");
            }
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Error interno del servidor");
        }
        
        return response;
    }
    
    @PostMapping("/borrar-cuenta")
    @ResponseBody
    public Map<String, Object> borrarCuenta(
            @RequestParam String password,
            HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar autenticación
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("success", false);
                response.put("error", "Usuario no autenticado");
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            Integer userId = usuarioActual.getId();
            
            // Obtener el usuario actual de la base de datos
            // Usar el servicio inyectado
            Usuario usuarioExistente = usuarioSrv.getbyId(userId);
            
            if (usuarioExistente == null) {
                response.put("success", false);
                response.put("error", "Usuario no encontrado");
                return response;
            }
            
            // Verificar contraseña
            if (password == null || password.trim().isEmpty()) {
                response.put("success", false);
                response.put("error", "La contraseña es obligatoria para borrar la cuenta");
                return response;
            }
            
            // Verificar que la contraseña sea correcta usando UsuarioSrv
            boolean passwordCorrecta = usuarioSrv.login(usuarioExistente.getUsername(), password);
            if (!passwordCorrecta) {
                response.put("success", false);
                response.put("error", "La contraseña es incorrecta");
                return response;
            }
            
            // Proceder con el borrado de la cuenta
            boolean cuentaBorrada = UsuarioSrv.delete(userId);
            
            if (cuentaBorrada) {
                // Invalidar la sesión
                session.invalidate();
                
                response.put("success", true);
                response.put("message", "Cuenta borrada exitosamente");
                
            } else {
                response.put("success", false);
                response.put("error", "Error al borrar la cuenta en la base de datos");
            }
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Error interno del servidor");
        }
        
        return response;
    }
    
    @PostMapping("/convertir-organizador")
    @ResponseBody
    public Map<String, Object> convertirOrganizador(HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar autenticación
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("success", false);
                response.put("error", "Usuario no autenticado");
                return response;
            }
            // Usar el servicio inyectado
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            Integer userId = usuarioActual.getId();
            usuarioActual = usuarioSrv.getbyId(usuarioActual.getId());
            
            // Verificar que el usuario no sea ya organizador
            if (usuarioActual.isOrganizador()) {
                response.put("success", false);
                response.put("error", "Ya eres organizador");
                return response;
            }
            
            // Obtener el usuario actual de la base de datos
            Usuario usuarioExistente = usuarioSrv.getbyId(userId);
            
            if (usuarioExistente == null) {
                response.put("success", false);
                response.put("error", "Usuario no encontrado");
                return response;
            }
            
            // Crear mapa de campos a actualizar
            Map<String, Object> camposActualizar = new HashMap<>();
            camposActualizar.put("organizador", true);
            
            // Actualizar usuario en la base de datos
            boolean actualizado = usuarioSrv.update(userId, camposActualizar);
            
            if (actualizado) {
                // Obtener usuario actualizado
                Usuario usuarioActualizado = usuarioSrv.getbyId(userId);
                
                // Actualizar la sesión
                session.setAttribute("UsuarioActual", usuarioActualizado);
                
                response.put("success", true);
                response.put("message", "¡Felicidades! Ahora eres organizador de eventos");
                
            } else {
                response.put("success", false);
                response.put("error", "Error al convertir en organizador");
            }
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Error interno del servidor");
        }
        
        return response;
    }
    
    @GetMapping("/verificar-amistad/{usuarioId}")
    @ResponseBody
    public Map<String, Object> verificarAmistad(@PathVariable Integer usuarioId, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar si el usuario está logueado
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("success", false);
                response.put("error", "Usuario no autenticado");
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            Integer usuarioActualId = usuarioActual.getId();
            
            // Verificar si el usuario objetivo existe
            // Usar el servicio inyectado
            Usuario usuarioObjetivo = usuarioSrv.getbyId(usuarioId);
            if (usuarioObjetivo == null) {
                response.put("success", false);
                response.put("error", "Usuario no encontrado");
                return response;
            }
            
            // Verificar si son amigos
            List<Usuario> amigosUsuarioActual = usuarioSrv.getAmigos(usuarioActualId);
            boolean sonAmigos = amigosUsuarioActual.stream()
                .anyMatch(amigo -> amigo.getId().equals(usuarioId));
            
            response.put("success", true);
            response.put("sonAmigos", sonAmigos);
            response.put("usuarioActualId", usuarioActualId);
            response.put("usuarioObjetivoId", usuarioId);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Error interno del servidor");
        }
        
        return response;
    }
}