package com.Evently.main.ctrl;

import com.Evently.main.bo.Categoria;
import com.Evently.main.bo.Evento.Evento;
import com.Evently.main.bo.Evento.EventoImagen;
import com.Evently.main.bo.Publicacion.Publicacion;
import com.Evently.main.bo.Usuario;
import com.Evently.main.srv.CategoriaSrv;
import com.Evently.main.srv.EventoSrv;
import com.Evently.main.srv.ImagenSrv;
import com.Evently.main.srv.PublicacionSrv;
import com.Evently.main.srv.UsuarioSrv;
import com.Evently.main.srv.ConfirmacionParticipacionSrv;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Clase interna para manejar el orden de imágenes
class OrdenImagen {
    private Integer imagenId;
    private Integer ordenNuevo;
    private Integer ordenOriginal;
    
    public OrdenImagen() {}
    
    public OrdenImagen(Integer imagenId, Integer ordenNuevo, Integer ordenOriginal) {
        this.imagenId = imagenId;
        this.ordenNuevo = ordenNuevo;
        this.ordenOriginal = ordenOriginal;
    }
    
    public Integer getImagenId() { return imagenId; }
    public void setImagenId(Integer imagenId) { this.imagenId = imagenId; }
    
    public Integer getOrdenNuevo() { return ordenNuevo; }
    public void setOrdenNuevo(Integer ordenNuevo) { this.ordenNuevo = ordenNuevo; }
    
    public Integer getOrdenOriginal() { return ordenOriginal; }
    public void setOrdenOriginal(Integer ordenOriginal) { this.ordenOriginal = ordenOriginal; }
}

@Controller
@RequestMapping("/evento")
public class EventoCtrl {

    @Autowired
    private ConfirmacionParticipacionSrv confirmacionParticipacionSrv;

    @GetMapping("/{eventoId}")
    public String mostrarEvento(@PathVariable Integer eventoId, HttpSession session, Model model) {
        // Verificar si el usuario está logueado
        if (session.getAttribute("UsuarioActual") == null) {
            return "redirect:/";
        }
        
        try {
            // Obtener usuario actual
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            
            // Obtener el evento
            Evento evento = EventoSrv.getbyid(eventoId);
            if (evento == null) {
                model.addAttribute("error", "Evento no encontrado");
                return "error";
            }
            
            // Incrementar visualizaciones cada vez que se accede a la página
            EventoSrv.incrementarVisualizaciones(eventoId);
            
            // Recargar el evento para obtener las visualizaciones actualizadas
            evento = EventoSrv.getbyid(eventoId);
            
            // Obtener información del organizador
            UsuarioSrv usuarioSrv = new UsuarioSrv();
            Usuario organizador = usuarioSrv.getbyId(evento.getOrganizador());
            
            // Obtener las imágenes del evento
            List<EventoImagen> imagenes = EventoSrv.getImagenes(eventoId);
            
            // Obtener las categorías del evento
            List<Categoria> categorias = CategoriaSrv.getbyEvento(eventoId);
            
            // Obtener todas las categorías disponibles para el popup de edición
            List<Categoria> todasLasCategorias = CategoriaSrv.getAll();
            System.out.println("DEBUG: Categorías del evento: " + categorias.size());
            System.out.println("DEBUG: Todas las categorías disponibles: " + todasLasCategorias.size());
            
            // Obtener lista completa de participantes
            List<Usuario> participantes = EventoSrv.getParticipantesCompletos(eventoId);

            // Verificar si el evento ya ha pasado
            LocalDateTime fechaEvento = evento.getFecha().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
            boolean eventoRealizado = fechaEvento.isBefore(LocalDateTime.now());
            
            // Verificar si el usuario actual participa en el evento
            boolean usuarioParticipa = EventoSrv.isUserParticipant(eventoId, usuarioActual.getId());
            
            // Verificar si el usuario tiene participación pendiente de confirmación
            boolean usuarioParticipacionPendiente = EventoSrv.isUserPendingParticipant(eventoId, usuarioActual.getId());
            
            // Obtener publicaciones del evento solo si el usuario es participante
            List<Publicacion> publicacionesEvento = new ArrayList<>();
            Map<Integer, Integer> primeraImagenPorPublicacion = new HashMap<>();
            Map<Integer, Usuario> autoresPublicaciones = new HashMap<>();
            if (usuarioParticipa) {
                publicacionesEvento = PublicacionSrv.getbyEvento(eventoId);
                System.out.println("DEBUG: Cargadas " + publicacionesEvento.size() + " publicaciones para evento " + eventoId);
                
                // Crear un mapa con el ID de la primera imagen de cada publicación (igual que en perfil)
                for (Publicacion publicacion : publicacionesEvento) {
                    List <Integer> publicacionimagenes = PublicacionSrv.getImagenes(publicacion.getId());
                    if (publicacionimagenes != null && !publicacionimagenes.isEmpty()) {
                        // Guardar solo el ID de la primera imagen
                        primeraImagenPorPublicacion.put(publicacion.getId(), publicacionimagenes.get(0));
                    }
                    
                    // Cargar información del autor de la publicación
                    if (!autoresPublicaciones.containsKey(publicacion.getAutor())) {
                        Usuario autor = usuarioSrv.getbyId(publicacion.getAutor());
                        if (autor != null) {
                            autoresPublicaciones.put(publicacion.getAutor(), autor);
                            System.out.println("DEBUG: Autor cargado - ID: " + autor.getId() + ", Nombre: " + autor.getFullname());
                        } else {
                            System.err.println("ERROR: No se pudo cargar el autor con ID: " + publicacion.getAutor());
                        }
                    }
                }
            }
            System.out.println("DEBUG: Mapa de autores tiene " + autoresPublicaciones.size() + " entradas");
            
            // Verificar si el usuario puede editar (es organizador o admin)
            boolean puedeEditar = usuarioActual.isAdmin() ||
                                 (organizador != null && usuarioActual.getId().equals(organizador.getId()));
            
            // Pasar todos los datos al modelo
            model.addAttribute("evento", evento);
            model.addAttribute("organizador", organizador);
            model.addAttribute("imagenes", imagenes);
            model.addAttribute("categorias", categorias);
            model.addAttribute("todasLasCategorias", todasLasCategorias);
            model.addAttribute("participantes", participantes);
            model.addAttribute("publicacionesEvento", publicacionesEvento);
            model.addAttribute("primeraImagenPorPublicacion", primeraImagenPorPublicacion);
            model.addAttribute("autoresPublicaciones", autoresPublicaciones);
            model.addAttribute("usuarioParticipa", usuarioParticipa);
            model.addAttribute("usuarioParticipacionPendiente", usuarioParticipacionPendiente);
            model.addAttribute("eventoRealizado", eventoRealizado);
            model.addAttribute("puedeEditar", puedeEditar);
            model.addAttribute("usuarioActual", usuarioActual);
            model.addAttribute("numParticipantes", participantes.size());
            

            
        } catch (Exception e) {
            System.err.println("Error cargando evento " + eventoId + ": " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Error cargando el evento");
            return "error";
        }
        
        return "evento";
    }
    
    @PostMapping("/{eventoId}/participar")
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
            
            // Verificar si el evento existe
            Evento evento = EventoSrv.getbyid(eventoId);
            if (evento == null) {
                response.put("error", "Evento no encontrado");
                response.put("success", false);
                return response;
            }
            
            // Verificar si el evento ya ha pasado
            LocalDateTime fechaEvento = evento.getFecha().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
            if (fechaEvento.isBefore(LocalDateTime.now())) {
                response.put("error", "No se puede participar en un evento que ya ha transcurrido");
                response.put("success", false);
                return response;
            }
            
            // Verificar si el usuario ya participa
            boolean yaParticipa = EventoSrv.isUserParticipant(eventoId, usuarioId);
            
            boolean resultado;
            String mensaje;
            
            if (yaParticipa) {
                // Cancelar participación
                resultado = EventoSrv.noparticipar(eventoId, usuarioId);
                mensaje = resultado ? "Participación cancelada" : "Error cancelando participación";
            } else {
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
            
            // Obtener número actualizado de participantes
            List<Usuario> participantes = EventoSrv.getParticipantesCompletos(eventoId);
            response.put("numParticipantes", participantes.size());
            
            System.out.println("Usuario " + usuarioId + " " + (yaParticipa ? "canceló" : "confirmó") + " participación en evento " + eventoId);
            
        } catch (Exception e) {
            System.err.println("Error gestionando participación: " + e.getMessage());
            response.put("error", "Error interno del servidor");
            response.put("success", false);
        }
        
        return response;
    }
    
    @GetMapping("/{eventoId}/participantes")
    @ResponseBody
    public Map<String, Object> obtenerParticipantes(@PathVariable Integer eventoId, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar si el usuario está logueado
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("error", "Usuario no autenticado");
                response.put("success", false);
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            
            // Verificar si el evento existe
            Evento evento = EventoSrv.getbyid(eventoId);
            if (evento == null) {
                response.put("error", "Evento no encontrado");
                response.put("success", false);
                return response;
            }
            
            // Verificar si el usuario es participante del evento
            boolean usuarioParticipa = EventoSrv.isUserParticipant(eventoId, usuarioActual.getId());
            if (!usuarioParticipa) {
                response.put("error", "Solo los participantes pueden ver la lista de participantes");
                response.put("success", false);
                return response;
            }
            
            // Obtener lista de participantes
            List<Usuario> participantes = EventoSrv.getParticipantesCompletos(eventoId);
            
            response.put("participantes", participantes);
            response.put("numParticipantes", participantes.size());
            response.put("success", true);
            
            System.out.println("API: Devolviendo " + participantes.size() + " participantes para evento " + eventoId);
            
        } catch (Exception e) {
            System.err.println("Error obteniendo participantes del evento " + eventoId + ": " + e.getMessage());
            response.put("error", "Error obteniendo participantes del evento");
            response.put("success", false);
        }
        
        return response;
    }

    @PostMapping("/{eventoId}/editar")
    @ResponseBody
    public Map<String, Object> editarEvento(@PathVariable Integer eventoId,
                                          @RequestParam("nombre") String nombre,
                                          @RequestParam("descripcion") String descripcion,
                                          @RequestParam("precio") Double precio,
                                          @RequestParam(value = "imagenes", required = false) List<MultipartFile> imagenes,
                                          @RequestParam(value = "imagenesABorrar", required = false) List<Integer> imagenesABorrar,
                                          @RequestParam(value = "ordenImagenesJson", required = false) String ordenImagenesJson,
                                          @RequestParam(value = "categorias", required = false) List<String> categoriasNombres,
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
            
            // Verificar si el evento existe
            Evento evento = EventoSrv.getbyid(eventoId);
            if (evento == null) {
                response.put("error", "Evento no encontrado");
                response.put("success", false);
                return response;
            }
            
            // Verificar si el evento ya ha transcurrido
            LocalDateTime fechaEvento = evento.getFecha().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
            if (fechaEvento.isBefore(LocalDateTime.now())) {
                response.put("error", "No se puede editar un evento que ya ha transcurrido");
                response.put("success", false);
                return response;
            }
            
            // Verificar permisos (solo organizador o admin)
            UsuarioSrv usuarioSrv = new UsuarioSrv();
            Usuario organizador = usuarioSrv.getbyId(evento.getOrganizador());
            boolean puedeEditar = usuarioActual.isAdmin() ||
                                 (organizador != null && usuarioActual.getId().equals(organizador.getId()));
            
            if (!puedeEditar) {
                response.put("error", "No tienes permisos para editar este evento");
                response.put("success", false);
                return response;
            }
            
            // Validar datos
            if (nombre == null || nombre.trim().isEmpty()) {
                response.put("error", "El nombre del evento es obligatorio");
                response.put("success", false);
                return response;
            }
            
            if (descripcion == null || descripcion.trim().isEmpty()) {
                response.put("error", "La descripción del evento es obligatoria");
                response.put("success", false);
                return response;
            }
            
            if (precio == null || precio < 0) {
                response.put("error", "El precio debe ser mayor o igual a 0");
                response.put("success", false);
                return response;
            }
            
            // Actualizar datos básicos del evento
            Map<String, Object> camposActualizar = new HashMap<>();
            camposActualizar.put("nombre", nombre.trim());
            camposActualizar.put("descripcion", descripcion.trim());
            camposActualizar.put("precio", precio);
            
            boolean eventoActualizado = EventoSrv.update(eventoId, camposActualizar);
            if (!eventoActualizado) {
                response.put("error", "Error actualizando los datos del evento");
                response.put("success", false);
                return response;
            }
            
            // Procesar eliminación de imágenes
            if (imagenesABorrar != null && !imagenesABorrar.isEmpty()) {
                for (Integer imagenId : imagenesABorrar) {
                    try {
                        EventoSrv.deleteImagen(eventoId, imagenId);
                    } catch (Exception e) {
                        System.err.println("Error borrando imagen " + imagenId + ": " + e.getMessage());
                        // Continuar con las siguientes imágenes
                    }
                }
            }
            
            // Procesar nuevas imágenes
            if (imagenes != null && !imagenes.isEmpty()) {
                List<MultipartFile> imagenesValidas = new ArrayList<>();
                for (MultipartFile imagen : imagenes) {
                    if (imagen != null && !imagen.isEmpty()) {
                        imagenesValidas.add(imagen);
                    }
                }
                
                // Obtener el orden máximo actual para calcular el siguiente orden
                List<EventoImagen> imagenesActuales = EventoSrv.getImagenes(eventoId);
                int ordenMaximo = 0;
                for (EventoImagen img : imagenesActuales) {
                    if (img.getOrden() > ordenMaximo) {
                        ordenMaximo = img.getOrden();
                    }
                }
                
                // Procesar y guardar las nuevas imágenes con orden secuencial
                for (int i = 0; i < imagenesValidas.size(); i++) {
                    MultipartFile imagen = imagenesValidas.get(i);
                    try {
                        // Convertir imagen a bytes
                        byte[] imagenBytes = imagen.getBytes();
                        
                        // Insertar imagen y obtener ID
                        int imagenId = ImagenSrv.insert(imagenBytes);
                        
                        if (imagenId > 0) {
                            // Calcular orden para nueva imagen
                            int ordenNuevo = ordenMaximo + i + 1;
                            
                            // Relacionar imagen con evento con orden específico
                            EventoSrv.addimagen(eventoId, imagenId, ordenNuevo);
                            
                            System.out.println("Nueva imagen " + imagenId + " añadida con orden " + ordenNuevo);
                        }
                        
                    } catch (Exception e) {
                        System.err.println("Error procesando nueva imagen: " + e.getMessage());
                        // Continuar con las siguientes imágenes
                    }
                }
            }
            
            // Procesar reordenación de imágenes
            if (ordenImagenesJson != null && !ordenImagenesJson.trim().isEmpty()) {
                try {
                    ObjectMapper mapper = new ObjectMapper();
                    List<OrdenImagen> nuevosOrdenes = mapper.readValue(ordenImagenesJson, new TypeReference<List<OrdenImagen>>(){});
                    
                    System.out.println("Procesando reordenación de " + nuevosOrdenes.size() + " imágenes");
                    
                    // Actualizar el orden de cada imagen
                    for (OrdenImagen orden : nuevosOrdenes) {
                        System.out.println("Reordenando imagen " + orden.getImagenId() + 
                                         " de orden " + orden.getOrdenOriginal() + 
                                         " a orden " + orden.getOrdenNuevo());
                        
                        boolean actualizado = EventoSrv.actualizarOrdenImagen(eventoId, orden.getImagenId(), orden.getOrdenNuevo());
                        if (actualizado) {
                            System.out.println("✓ Imagen " + orden.getImagenId() + " reordenada exitosamente");
                        } else {
                            System.err.println("✗ Error reordenando imagen " + orden.getImagenId());
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Error procesando orden de imágenes: " + e.getMessage());
                    // No es crítico, continuar con la operación
                }
            }
            
            // Procesar categorías del evento
            if (categoriasNombres != null && !categoriasNombres.isEmpty()) {
                System.out.println("Procesando " + categoriasNombres.size() + " categorías para el evento " + eventoId);
                
                // Obtener categorías actuales del evento
                List<Categoria> categoriasActuales = CategoriaSrv.getbyEvento(eventoId);
                List<String> nombresCategoriasActuales = new ArrayList<>();
                for (Categoria cat : categoriasActuales) {
                    nombresCategoriasActuales.add(cat.getNombre().toLowerCase());
                }
                
                // Procesar cada categoría seleccionada
                for (String nombreCategoria : categoriasNombres) {
                    if (nombreCategoria != null && !nombreCategoria.trim().isEmpty()) {
                        try {
                            String nombreTrimmed = nombreCategoria.trim();
                            
                            // Buscar la categoría por nombre (case-insensitive)
                            List<Categoria> categoriasEncontradas = CategoriaSrv.buscador(nombreTrimmed);
                            Categoria categoria = null;
                            
                            // Buscar coincidencia exacta (case-insensitive)
                            for (Categoria cat : categoriasEncontradas) {
                                if (cat.getNombre().equalsIgnoreCase(nombreTrimmed)) {
                                    categoria = cat;
                                    break;
                                }
                            }
                            
                            if (categoria != null) {
                                // Solo añadir si no está ya relacionada
                                if (!nombresCategoriasActuales.contains(categoria.getNombre().toLowerCase())) {
                                    boolean relacionada = EventoSrv.addCategoria(eventoId, categoria.getId());
                                    if (relacionada) {
                                        System.out.println("✓ Categoría '" + categoria.getNombre() + "' añadida al evento " + eventoId);
                                    } else {
                                        System.err.println("✗ Error añadiendo categoría '" + categoria.getNombre() + "' al evento " + eventoId);
                                    }
                                } else {
                                    System.out.println("ℹ Categoría '" + categoria.getNombre() + "' ya estaba en el evento");
                                }
                            } else {
                                System.err.println("✗ Categoría '" + nombreTrimmed + "' no encontrada en la base de datos");
                            }
                            
                        } catch (Exception e) {
                            System.err.println("Error procesando categoría '" + nombreCategoria + "': " + e.getMessage());
                        }
                    }
                }
                
                // Eliminar categorías que ya no están seleccionadas
                for (Categoria categoriaActual : categoriasActuales) {
                    boolean sigueSeleccionada = false;
                    for (String nombreSeleccionado : categoriasNombres) {
                        if (nombreSeleccionado != null && 
                            categoriaActual.getNombre().equalsIgnoreCase(nombreSeleccionado.trim())) {
                            sigueSeleccionada = true;
                            break;
                        }
                    }
                    
                    if (!sigueSeleccionada) {
                        boolean eliminada = EventoSrv.removeCategoria(eventoId, categoriaActual.getId());
                        if (eliminada) {
                            System.out.println("✓ Categoría '" + categoriaActual.getNombre() + "' eliminada del evento " + eventoId);
                        } else {
                            System.err.println("✗ Error eliminando categoría '" + categoriaActual.getNombre() + "' del evento " + eventoId);
                        }
                    }
                }
            }

            response.put("success", true);
            response.put("message", "Evento actualizado exitosamente");
            
        } catch (Exception e) {
            System.err.println("Error editando evento " + eventoId + ": " + e.getMessage());
            e.printStackTrace();
            response.put("error", "Error interno del servidor");
            response.put("success", false);
        }
        
        return response;
    }
    
    @GetMapping("/{eventoId}/datos")
    @ResponseBody
    public Map<String, Object> obtenerDatosEvento(@PathVariable Integer eventoId, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar si el usuario está logueado
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("error", "Usuario no autenticado");
                response.put("success", false);
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            
            // Verificar si el evento existe
            Evento evento = EventoSrv.getbyid(eventoId);
            if (evento == null) {
                response.put("error", "Evento no encontrado");
                response.put("success", false);
                return response;
            }
            
            // Verificar permisos (solo organizador o admin)
            UsuarioSrv usuarioSrv = new UsuarioSrv();
            Usuario organizador = usuarioSrv.getbyId(evento.getOrganizador());
            boolean puedeEditar = usuarioActual.isAdmin() ||
                                 (organizador != null && usuarioActual.getId().equals(organizador.getId()));
            
            if (!puedeEditar) {
                response.put("error", "No tienes permisos para editar este evento");
                response.put("success", false);
                return response;
            }
            
            // Verificar si el evento ya ha transcurrido
            LocalDateTime fechaEvento = evento.getFecha().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
            boolean yaTranscurrido = fechaEvento.isBefore(LocalDateTime.now());
            
            if (yaTranscurrido) {
                response.put("error", "No se puede editar un evento que ya ha transcurrido");
                response.put("success", false);
                return response;
            }
            
            // Obtener imágenes del evento
            List<EventoImagen> imagenes = EventoSrv.getImagenes(eventoId);
            
            // Preparar datos del evento
            Map<String, Object> eventoData = new HashMap<>();
            eventoData.put("id", evento.getId());
            eventoData.put("nombre", evento.getNombre());
            eventoData.put("descripcion", evento.getDescripcion());
            eventoData.put("precio", evento.getPrecio());
            eventoData.put("imagenes", imagenes);
            
            response.put("evento", eventoData);
            response.put("success", true);
            
        } catch (Exception e) {
            System.err.println("Error obteniendo datos del evento " + eventoId + ": " + e.getMessage());
            response.put("error", "Error obteniendo datos del evento");
            response.put("success", false);
        }
        
        return response;
    }
    
    @PostMapping("/verificar-password")
    @ResponseBody
    public Map<String, Object> verificarPassword(@RequestParam("password") String password, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar si el usuario está logueado
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("error", "Usuario no autenticado");
                response.put("success", false);
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            
            // Verificar la contraseña usando el sistema de login existente
            boolean passwordCorrecta = UsuarioSrv.login(usuarioActual.getUsername(), password.getBytes());
            
            if (passwordCorrecta) {
                response.put("success", true);
                response.put("message", "Contraseña verificada correctamente");
            } else {
                response.put("success", false);
                response.put("error", "Contraseña incorrecta");
            }
            
        } catch (Exception e) {
            System.err.println("Error verificando contraseña: " + e.getMessage());
            response.put("error", "Error interno del servidor");
            response.put("success", false);
        }
        
        return response;
    }
    
    @DeleteMapping("/{eventoId}/borrar")
    @ResponseBody
    public Map<String, Object> borrarEvento(@PathVariable Integer eventoId, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        

        
        try {
            // Verificar si el usuario está logueado
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("error", "Usuario no autenticado");
                response.put("success", false);
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            
            // Verificar si el evento existe
            Evento evento = EventoSrv.getbyid(eventoId);
            if (evento == null) {
                response.put("error", "Evento no encontrado");
                response.put("success", false);
                return response;
            }
            
            // Verificar permisos (solo organizador o admin)
            UsuarioSrv usuarioSrv = new UsuarioSrv();
            Usuario organizador = usuarioSrv.getbyId(evento.getOrganizador());
            boolean puedeEliminar = usuarioActual.isAdmin() ||
                                   (organizador != null && usuarioActual.getId().equals(organizador.getId()));
            
            if (!puedeEliminar) {
                response.put("error", "No tienes permisos para eliminar este evento");
                response.put("success", false);
                return response;
            }
            
            // Borrar el evento usando el servicio existente
            boolean eventoEliminado = EventoSrv.delete(eventoId);
            
            if (eventoEliminado) {
                response.put("success", true);
                response.put("message", "Evento eliminado exitosamente");
            } else {
                response.put("error", "Error eliminando el evento");
                response.put("success", false);
            }
            
        } catch (Exception e) {
            System.err.println("Error borrando evento " + eventoId + ": " + e.getMessage());
            e.printStackTrace();
            response.put("error", "Error interno del servidor");
            response.put("success", false);
        }
        
        return response;
    }
    
    @PostMapping("/nueva-categoria")
    @ResponseBody
    public Map<String, Object> crearNuevaCategoria(@RequestParam("nombre") String nombre, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar si el usuario está logueado
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("error", "Usuario no autenticado");
                response.put("success", false);
                return response;
            }
            
            // Validar nombre de categoría
            if (nombre == null || nombre.trim().isEmpty()) {
                response.put("error", "El nombre de la categoría es obligatorio");
                response.put("success", false);
                return response;
            }
            
            String nombreTrimmed = nombre.trim();
            
            // Verificar si la categoría ya existe
            List<Categoria> categoriasExistentes = CategoriaSrv.buscador(nombreTrimmed);
            for (Categoria cat : categoriasExistentes) {
                if (cat.getNombre().equalsIgnoreCase(nombreTrimmed)) {
                    response.put("error", "Ya existe una categoría con ese nombre");
                    response.put("success", false);
                    return response;
                }
            }
            
            // Crear nueva categoría
            Categoria nuevaCategoria = new Categoria();
            nuevaCategoria.setNombre(nombreTrimmed);
            
            Integer categoriaId = CategoriaSrv.insert(nuevaCategoria);
            
            if (categoriaId > 0) {
                response.put("success", true);
                response.put("message", "Categoría creada exitosamente");
                response.put("categoria", nuevaCategoria);
                System.out.println("✓ Nueva categoría creada: " + nombreTrimmed + " (ID: " + categoriaId + ")");
            } else {
                response.put("error", "Error creando la categoría");
                response.put("success", false);
            }
            
        } catch (Exception e) {
            System.err.println("Error creando categoría: " + e.getMessage());
            response.put("error", "Error interno del servidor");
            response.put("success", false);
        }
        
        return response;
    }
    
    @GetMapping("/confirmarparticipacion")
    public String confirmarParticipacion(@RequestParam String token, Model model) {
        System.out.println("🔍 DEBUG: Endpoint /confirmarparticipacion llamado con token: " + token);
        
        try {
            if (confirmacionParticipacionSrv == null) {
                System.err.println("❌ ERROR: confirmacionParticipacionSrv es null");
                model.addAttribute("success", false);
                model.addAttribute("error", "Servicio no disponible");
                return "confirmacion-participacion";
            }
            
            System.out.println("✅ DEBUG: Servicio disponible, procesando confirmación...");
            Map<String, Object> resultado = confirmacionParticipacionSrv.confirmarParticipacion(token);
            
            if ((Boolean) resultado.get("success")) {
                System.out.println("✅ DEBUG: Confirmación exitosa");
                model.addAttribute("success", true);
                model.addAttribute("message", resultado.get("message"));
                model.addAttribute("eventoId", resultado.get("eventoId"));
                model.addAttribute("eventoNombre", resultado.get("eventoNombre"));
            } else {
                System.out.println("❌ DEBUG: Error en confirmación: " + resultado.get("error"));
                model.addAttribute("success", false);
                model.addAttribute("error", resultado.get("error"));
            }
            
        } catch (Exception e) {
            System.err.println("❌ ERROR en confirmación de participación: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("success", false);
            model.addAttribute("error", "Error interno del servidor: " + e.getMessage());
        }
        
        return "confirmacion-participacion";
    }
    
    @PostMapping("/{eventoId}/reenviar-confirmacion")
    @ResponseBody
    public Map<String, Object> reenviarConfirmacion(@PathVariable Integer eventoId, HttpSession session) {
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
            
            // Verificar si el evento existe
            Evento evento = EventoSrv.getbyid(eventoId);
            if (evento == null) {
                response.put("error", "Evento no encontrado");
                response.put("success", false);
                return response;
            }
            
            // Verificar si el usuario tiene participación pendiente
            if (!EventoSrv.isUserPendingParticipant(eventoId, usuarioId)) {
                response.put("error", "No tienes una solicitud de participación pendiente para este evento");
                response.put("success", false);
                return response;
            }
            
            // Reenviar confirmación
            Map<String, Object> resultado = confirmacionParticipacionSrv.reenviarConfirmacion(eventoId, usuarioId);
            
            response.put("success", resultado.get("success"));
            response.put("message", resultado.get("message"));
            if (resultado.get("error") != null) {
                response.put("error", resultado.get("error"));
            }
            
        } catch (Exception e) {
            System.err.println("Error reenviando confirmación: " + e.getMessage());
            response.put("error", "Error interno del servidor");
            response.put("success", false);
        }
        
        return response;
    }
}
