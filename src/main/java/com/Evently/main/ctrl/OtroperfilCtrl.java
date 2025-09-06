package com.Evently.main.ctrl;

import com.Evently.main.bo.Usuario;
import com.Evently.main.bo.Evento.EventoParticipante;
import com.Evently.main.bo.Publicacion.Publicacion;
import com.Evently.main.srv.UsuarioSrv;
import com.Evently.main.srv.PublicacionSrv;
import com.Evently.main.dao.EventoDAO;
import com.Evently.main.dao.UsuarioDAO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/otroperfil")
public class OtroperfilCtrl {
    
    @GetMapping("/{userId}")
    public String mostrarOtroPerfil(@PathVariable Integer userId, HttpSession session, Model model) {
        // Verificar si el usuario está logueado
        if (session.getAttribute("UsuarioActual") == null) {
            return "redirect:/";
        }
        
        try {
            // Obtener usuario actual (quien está viendo el perfil)
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            Integer currentUserId = usuarioActual.getId();
            
            // No permitir ver el propio perfil en esta vista
            if (userId.equals(currentUserId)) {
                return "redirect:/perfil";
            }
            
            // Obtener el usuario cuyo perfil se va a mostrar
            UsuarioSrv usuarioSrv = new UsuarioSrv();
            Usuario usuarioPerfil = usuarioSrv.getbyId(userId);
            
            if (usuarioPerfil == null) {
                model.addAttribute("error", "Usuario no encontrado");
                return "error";
            }
            
            // Verificar estado de amistad
            String estadoAmistad = obtenerEstadoAmistad(currentUserId, userId);
            
            // Obtener estadísticas del usuario
            // Contar eventos en los que participa
            int totalEventos = 0;
            List<Integer> todosLosEventos = EventoDAO.buscador(""); 
            for (Integer eventoId : todosLosEventos) {
                List<EventoParticipante> participantesEvento = EventoDAO.getParticipantes(eventoId);
                for (EventoParticipante participante : participantesEvento) {
                    if (participante.getUsuarioId().equals(userId)) {
                        totalEventos++;
                        break;
                    }
                }
            }
            
            // Obtener número de amigos
            int numeroAmigos = usuarioSrv.getAmigos(userId).size();
            
            // Obtener publicaciones recientes del usuario (máximo 9 para grid 3x3)
            List<Publicacion> publicacionesRecientes = PublicacionSrv.getbyAutor(userId);
            
            // Limitar a 9 publicaciones más recientes
            if (publicacionesRecientes.size() > 9) {
                publicacionesRecientes = publicacionesRecientes.subList(0, 9);
            }
            
            // Crear un mapa con el ID de la primera imagen de cada publicación
            Map<Integer, Integer> primeraImagenPorPublicacion = new HashMap<>();
            for (Publicacion publicacion : publicacionesRecientes) {
                List<Integer> imagenes = PublicacionSrv.getImagenes(publicacion.getId());
                if (imagenes != null && !imagenes.isEmpty()) {
                    primeraImagenPorPublicacion.put(publicacion.getId(), imagenes.get(0));
                }
            }
            
            // Verificar si el usuario tiene foto de perfil válida
            Integer fotoId = usuarioPerfil.getFotoId();
            if (fotoId == null || fotoId <= 0) {
                fotoId = null;
            }
            
            // Pasar datos al modelo
            model.addAttribute("usuarioActual", usuarioActual);
            model.addAttribute("usuarioPerfil", usuarioPerfil);
            model.addAttribute("totalEventos", totalEventos);
            model.addAttribute("numeroAmigos", numeroAmigos);
            model.addAttribute("publicacionesRecientes", publicacionesRecientes);
            model.addAttribute("primeraImagenPorPublicacion", primeraImagenPorPublicacion);
            model.addAttribute("fotoPerfilId", fotoId);
            model.addAttribute("estadoAmistad", estadoAmistad);
            
        } catch (Exception e) {
            System.err.println("Error cargando otro perfil: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Error cargando el perfil");
            return "error";
        }
        
        return "otroperfil";
    }
    
    @PostMapping("/{userId}/amistad")
    @ResponseBody
    public Map<String, Object> gestionarAmistad(@PathVariable Integer userId, 
                                               @RequestParam(required = false) String accion, 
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
            Integer currentUserId = usuarioActual.getId();
            
            // No permitir operaciones sobre uno mismo
            if (userId.equals(currentUserId)) {
                response.put("success", false);
                response.put("error", "No puedes realizar esta acción sobre ti mismo");
                return response;
            }
            
            // Verificar que el usuario objetivo existe
            UsuarioSrv usuarioSrv = new UsuarioSrv();
            if (!usuarioSrv.existeid(userId)) {
                response.put("success", false);
                response.put("error", "Usuario no encontrado");
                return response;
            }
            
            // Obtener estado actual de la amistad
            String estadoActual = obtenerEstadoAmistad(currentUserId, userId);
            
            // Determinar la acción a realizar
            if (accion == null) {
                accion = "toggle"; // Acción por defecto
            }
            
            switch (accion) {
                case "aceptar":
                    if ("solicitud_recibida".equals(estadoActual)) {
                        // Aceptar la solicitud enviando una solicitud de vuelta (se convierten en amigos)
                        Integer resultado = usuarioSrv.solicitar(currentUserId, userId);
                        if (resultado != null && resultado == 2) {
                            response.put("success", true);
                            response.put("message", "¡Solicitud aceptada! Ahora son amigos");
                            response.put("nuevoEstado", "amigos");
                        } else {
                            response.put("success", false);
                            response.put("error", "Error al aceptar la solicitud");
                        }
                    } else {
                        response.put("success", false);
                        response.put("error", "No hay solicitud para aceptar");
                    }
                    break;
                    
                case "rechazar":
                    if ("solicitud_recibida".equals(estadoActual)) {
                        // Rechazar la solicitud
                        boolean rechazado = usuarioSrv.rechazar(userId, currentUserId);
                        if (rechazado) {
                            response.put("success", true);
                            response.put("message", "Solicitud rechazada");
                            response.put("nuevoEstado", "ninguno");
                        } else {
                            response.put("success", false);
                            response.put("error", "Error al rechazar la solicitud");
                        }
                    } else {
                        response.put("success", false);
                        response.put("error", "No hay solicitud para rechazar");
                    }
                    break;
                    
                case "toggle":
                default:
                    if ("amigos".equals(estadoActual)) {
                        // Si ya son amigos, eliminar la amistad
                        boolean eliminado = UsuarioDAO.borraramigo(currentUserId, userId);
                        if (eliminado) {
                            response.put("success", true);
                            response.put("message", "Amistad eliminada");
                            response.put("nuevoEstado", "ninguno");
                        } else {
                            response.put("success", false);
                            response.put("error", "Error al eliminar la amistad");
                        }
                    } else if ("ninguno".equals(estadoActual)) {
                        // Si no hay relación, enviar solicitud
                        Integer resultado = usuarioSrv.solicitar(currentUserId, userId);
                        if (resultado != null) {
                            if (resultado == 1) {
                                response.put("success", true);
                                response.put("message", "Solicitud de amistad enviada");
                                response.put("nuevoEstado", "solicitud_enviada");
                            } else if (resultado == 2) {
                                response.put("success", true);
                                response.put("message", "¡Ahora son amigos!");
                                response.put("nuevoEstado", "amigos");
                            }
                        } else {
                            response.put("success", false);
                            response.put("error", "Error al enviar la solicitud");
                        }
                    } else {
                        response.put("success", false);
                        response.put("error", "Acción no válida para el estado actual");
                    }
                    break;
            }
            
        } catch (Exception e) {
            System.err.println("Error gestionando amistad: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("error", "Error interno del servidor");
        }
        
        return response;
    }
    
    /**
     * Obtiene el estado de la amistad entre dos usuarios
     * @param usuarioActualId ID del usuario actual (quien está viendo el perfil)
     * @param usuarioPerfilId ID del usuario cuyo perfil se está viendo
     * @return "amigos", "solicitud_enviada", "solicitud_recibida", "rechazado", o "ninguno"
     */
    private String obtenerEstadoAmistad(Integer usuarioActualId, Integer usuarioPerfilId) {
        try {
            UsuarioSrv usuarioSrv = new UsuarioSrv();
            
            // Verificar si ya son amigos
            List<Usuario> amigos = usuarioSrv.getAmigos(usuarioActualId);
            for (Usuario amigo : amigos) {
                if (amigo.getId().equals(usuarioPerfilId)) {
                    return "amigos";
                }
            }
            
            // Verificar si el usuario actual envió una solicitud al usuario del perfil
            List<Usuario> solicitudesRecibidas = usuarioSrv.getSolicitudes(usuarioPerfilId);
            for (Usuario solicitante : solicitudesRecibidas) {
                if (solicitante.getId().equals(usuarioActualId)) {
                    return "solicitud_enviada";
                }
            }
            
            // Verificar si el usuario del perfil envió una solicitud al usuario actual
            List<Usuario> solicitudesDelActual = usuarioSrv.getSolicitudes(usuarioActualId);
            for (Usuario solicitante : solicitudesDelActual) {
                if (solicitante.getId().equals(usuarioPerfilId)) {
                    return "solicitud_recibida";
                }
            }
            
            // Verificar si hay un rechazo que impida enviar solicitudes
            if (verificarRechazo(usuarioActualId, usuarioPerfilId)) {
                return "rechazado";
            }
            
            return "ninguno";
            
        } catch (Exception e) {
            System.err.println("Error obteniendo estado de amistad: " + e.getMessage());
            return "ninguno";
        }
    }
    
    /**
     * Verifica si existe un rechazo que impida al usuario actual enviar solicitudes
     * @param usuarioActualId ID del usuario actual
     * @param usuarioPerfilId ID del usuario del perfil
     * @return true si existe un rechazo que bloquee las solicitudes
     */
    private boolean verificarRechazo(Integer usuarioActualId, Integer usuarioPerfilId) {
        try {
            // Verificar directamente en la base de datos si existe un registro de rechazo
            // que impida al usuario actual enviar solicitudes al usuario del perfil
            return UsuarioDAO.existeRechazo(usuarioActualId, usuarioPerfilId);
        } catch (Exception e) {
            System.err.println("Error verificando rechazo: " + e.getMessage());
            return false;
        }
    }
    
    @PostMapping("/{userId}/actualizar")
    @ResponseBody
    public Map<String, Object> actualizarPerfil(@PathVariable Integer userId, 
                                               @RequestParam String username,
                                               @RequestParam String fullname,
                                               @RequestParam String correo,
                                               @RequestParam Boolean organizador,
                                               @RequestParam Boolean admin,
                                               @RequestParam(required = false) String password,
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
            
            // Solo permitir a administradores editar otros perfiles
            if (!usuarioActual.isAdmin()) {
                response.put("success", false);
                response.put("error", "No tienes permisos de administrador");
                return response;
            }
            
            // Verificar que el usuario objetivo existe
            UsuarioSrv usuarioSrv = new UsuarioSrv();
            Usuario usuarioPerfil = usuarioSrv.getbyId(userId);
            if (usuarioPerfil == null) {
                response.put("success", false);
                response.put("error", "Usuario no encontrado");
                return response;
            }
            
            // Actualizar datos del usuario
            Map<String, Object> nuevosDatos = new HashMap<>();
            nuevosDatos.put("username", username);
            nuevosDatos.put("fullname", fullname);
            nuevosDatos.put("correo", correo);
            nuevosDatos.put("organizador", organizador);
            nuevosDatos.put("admin", admin);
            
            if (password != null && !password.trim().isEmpty()) {
                nuevosDatos.put("password", password);
            }
            
            boolean actualizado = usuarioSrv.update(userId, nuevosDatos);
            
            if (actualizado) {
                response.put("success", true);
                response.put("message", "Perfil actualizado exitosamente");
            } else {
                response.put("success", false);
                response.put("error", "Error al actualizar el perfil");
            }
            
        } catch (Exception e) {
            System.err.println("Error actualizando perfil: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("error", "Error interno del servidor");
        }
        
        return response;
    }
}
