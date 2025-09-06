package com.Evently.main.ctrl;

import com.Evently.main.bo.Mensaje;
import com.Evently.main.bo.Usuario;
import com.Evently.main.srv.MensajeSrv;
import com.Evently.main.srv.UsuarioSrv;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class MensajeriaCtrl {
    
    @GetMapping("/mensajeria")
    public String mostrarMensajeria(HttpSession session, Model model) {
        // Verificar si el usuario está logueado
        if (session.getAttribute("UsuarioActual") == null) {
            return "redirect:/";
        }
        
        try {
            // Obtener usuario actual
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            
            // Obtener lista de amigos para poder iniciar conversaciones
            UsuarioSrv usuarioSrv = new UsuarioSrv();
            List<Usuario> amigos = usuarioSrv.getAmigos(usuarioActual.getId());
            
            // Obtener conversaciones existentes (últimos mensajes con cada persona)
            Map<Integer, Mensaje> conversaciones = obtenerConversacionesRecientes(usuarioActual.getId());
            
            // Crear mapa de información de conversaciones para la vista (LinkedHashMap mantiene orden)
            Map<Integer, Map<String, Object>> conversacionesInfo = new LinkedHashMap<>();
            
            // Convertir a lista para poder ordenar por fecha
            List<Map.Entry<Integer, Mensaje>> conversacionesList = new ArrayList<>(conversaciones.entrySet());
            
            // Ordenar por fecha del último mensaje (más reciente primero)
            conversacionesList.sort((entry1, entry2) -> 
                entry2.getValue().getFecha().compareTo(entry1.getValue().getFecha())
            );
            
            for (Map.Entry<Integer, Mensaje> entry : conversacionesList) {
                Integer otroUsuarioId = entry.getKey();
                Mensaje ultimoMensaje = entry.getValue();
                
                // Buscar información del otro usuario en la lista de amigos
                Usuario otroUsuario = amigos.stream()
                    .filter(amigo -> amigo.getId().equals(otroUsuarioId))
                    .findFirst()
                    .orElse(null);
                
                if (otroUsuario != null) {
                    Map<String, Object> info = new HashMap<>();
                    info.put("usuario", otroUsuario);
                    info.put("ultimoMensaje", ultimoMensaje);
                    info.put("avatar", otroUsuario.getUsername().substring(0, 1).toUpperCase());
                    
                    // Procesar foto de perfil del amigo (igual que en PerfilCtrl)
                    Integer fotoId = otroUsuario.getFotoId();
                    if (fotoId != null && fotoId > 0) {
                        info.put("fotoPerfilId", fotoId);
                    } else {
                        info.put("fotoPerfilId", null);
                    }
                    
                    conversacionesInfo.put(otroUsuarioId, info);
                }
            }
            
            // Pasar datos al modelo
            model.addAttribute("usuarioActual", usuarioActual);
            model.addAttribute("amigos", amigos);
            model.addAttribute("conversaciones", conversaciones);
            model.addAttribute("conversacionesInfo", conversacionesInfo);
            
        } catch (Exception e) {
            model.addAttribute("error", "Error cargando la mensajería");
        }
        
        return "Mensajeria";
    }
    
    @GetMapping("/mensajeria/conversacion/{amigoId}")
    @ResponseBody
    public Map<String, Object> obtenerConversacion(@PathVariable Integer amigoId, 
                                                   @RequestParam(defaultValue = "0") Integer offset,
                                                   HttpSession session) {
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
            
            // Verificar que el amigo existe y es realmente amigo
            UsuarioSrv usuarioSrv = new UsuarioSrv();
            List<Usuario> amigos = usuarioSrv.getAmigos(usuarioId);
            boolean esAmigo = amigos.stream().anyMatch(amigo -> amigo.getId().equals(amigoId));
            
            if (!esAmigo) {
                response.put("error", "Solo puedes enviar mensajes a tus amigos");
                response.put("success", false);
                return response;
            }
            
            // Obtener conversación con límite de 15 mensajes
            List<Mensaje> mensajes = MensajeSrv.RecuperarConversacion(usuarioId, amigoId);
            
            // Aplicar paginación (15 mensajes por página)
            int limite = 15;
            int inicio = offset * limite;
            int fin = Math.min(inicio + limite, mensajes.size());
            
            List<Mensaje> mensajesPaginados = mensajes.subList(inicio, fin);
            
            // Obtener información del amigo
            Usuario amigo = usuarioSrv.getbyId(amigoId);
            
            if (amigo == null) {
                response.put("error", "Usuario no encontrado");
                response.put("success", false);
                return response;
            }
            
            // Procesar foto de perfil del amigo (igual que en PerfilCtrl)
            Integer fotoPerfilId = amigo.getFotoId();
            if (fotoPerfilId == null || fotoPerfilId <= 0) {
                fotoPerfilId = null;
            }
            
            // Crear un objeto con solo los datos necesarios del amigo
            Map<String, Object> amigoData = new HashMap<>();
            amigoData.put("id", amigo.getId());
            amigoData.put("username", amigo.getUsername());
            amigoData.put("fullname", amigo.getFullname());
            amigoData.put("fotoPerfilId", fotoPerfilId);
            
            response.put("mensajes", mensajesPaginados);
            response.put("amigo", amigoData);
            response.put("hayMasMensajes", fin < mensajes.size());
            response.put("totalMensajes", mensajes.size());
            response.put("success", true);
            
        } catch (Exception e) {
            response.put("error", "Error obteniendo la conversación");
            response.put("success", false);
        }
        
        return response;
    }
    
    @PostMapping("/mensajeria/enviar")
    @ResponseBody
    public Map<String, Object> enviarMensaje(@RequestParam Integer receptorId,
                                           @RequestParam String contenido,
                                           HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar si el usuario está logueado
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("error", "Usuario no autenticado");
                response.put("success", false);
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            Integer emisorId = usuarioActual.getId();
            
            // Validar contenido
            if (contenido == null || contenido.trim().isEmpty()) {
                response.put("error", "El mensaje no puede estar vacío");
                response.put("success", false);
                return response;
            }
            
            if (contenido.length() > 500) {
                response.put("error", "El mensaje es demasiado largo (máximo 500 caracteres)");
                response.put("success", false);
                return response;
            }
            
            // Verificar que el receptor es amigo del emisor
            UsuarioSrv usuarioSrv = new UsuarioSrv();
            List<Usuario> amigos = usuarioSrv.getAmigos(emisorId);
            boolean esAmigo = amigos.stream().anyMatch(amigo -> amigo.getId().equals(receptorId));
            
            if (!esAmigo) {
                response.put("error", "Solo puedes enviar mensajes a tus amigos");
                response.put("success", false);
                return response;
            }
            
            // Crear y enviar mensaje
            Mensaje mensaje = new Mensaje();
            mensaje.setEmisor(emisorId);
            mensaje.setReceptor(receptorId);
            mensaje.setContenido(contenido.trim());
            
            int mensajeId = MensajeSrv.crearMensaje(mensaje);
            
            if (mensajeId > 0) {
                response.put("success", true);
                response.put("message", "Mensaje enviado correctamente");
                response.put("mensajeId", mensajeId);
            } else {
                response.put("error", "Error al enviar el mensaje");
                response.put("success", false);
            }
            
        } catch (Exception e) {
            response.put("error", "Error interno del servidor");
            response.put("success", false);
        }
        
        return response;
    }
    
    @PostMapping("/mensajeria/editar")
    @ResponseBody
    public Map<String, Object> editarMensaje(@RequestParam Integer mensajeId,
                                           @RequestParam String nuevoContenido,
                                           HttpSession session) {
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
            
            // Validar contenido
            if (nuevoContenido == null || nuevoContenido.trim().isEmpty()) {
                response.put("error", "El mensaje no puede estar vacío");
                response.put("success", false);
                return response;
            }
            
            if (nuevoContenido.length() > 500) {
                response.put("error", "El mensaje es demasiado largo (máximo 500 caracteres)");
                response.put("success", false);
                return response;
            }
            
            // Verificar que el mensaje existe y pertenece al usuario actual
            Mensaje mensaje = MensajeSrv.getById(mensajeId);
            if (mensaje == null) {
                response.put("error", "Mensaje no encontrado");
                response.put("success", false);
                return response;
            }
            
            // Verificar que el usuario es el emisor del mensaje
            if (!mensaje.getEmisor().equals(usuarioId)) {
                response.put("error", "Solo puedes editar tus propios mensajes");
                response.put("success", false);
                return response;
            }
            
            // Editar el mensaje
            boolean editado = MensajeSrv.editar(mensajeId, nuevoContenido.trim());
            
            if (editado) {
                response.put("success", true);
                response.put("message", "Mensaje editado correctamente");
                response.put("nuevoContenido", nuevoContenido.trim());
            } else {
                response.put("error", "Error al editar el mensaje");
                response.put("success", false);
            }
            
        } catch (Exception e) {
            response.put("error", "Error interno del servidor");
            response.put("success", false);
        }
        
        return response;
    }
    
    // Método auxiliar para obtener las conversaciones más recientes
    private Map<Integer, Mensaje> obtenerConversacionesRecientes(Integer usuarioId) {
        Map<Integer, Mensaje> conversaciones = new HashMap<>();
        
        try {
            // Obtener todos los mensajes del usuario
            List<Mensaje> todosMensajes = MensajeSrv.Mensajeria(usuarioId);
            
            // Agrupar por conversación (obtener el último mensaje con cada persona)
            for (Mensaje mensaje : todosMensajes) {
                Integer otroUsuario = mensaje.getEmisor().equals(usuarioId) ? mensaje.getReceptor() : mensaje.getEmisor();
                
                // Si no tenemos conversación con esta persona o este mensaje es más reciente
                if (!conversaciones.containsKey(otroUsuario) || 
                    mensaje.getFecha().after(conversaciones.get(otroUsuario).getFecha())) {
                    conversaciones.put(otroUsuario, mensaje);
                }
            }
            
        } catch (Exception e) {
            // Error silencioso - no afecta la funcionalidad principal
        }
        
        return conversaciones;
    }
}
