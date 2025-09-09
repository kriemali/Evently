package com.Evently.main.ctrl;

import com.Evently.main.bo.Categoria;
import com.Evently.main.bo.Evento.Evento;
import com.Evently.main.bo.Usuario;
import com.Evently.main.srv.CategoriaSrv;
import com.Evently.main.srv.EventoSrv;
import com.Evently.main.srv.ImagenSrv;
import com.Evently.main.srv.UniversalTimezoneService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CrearEventoCtrl {
    
    // ID constante para el usuario administrador "evently"
    private static final int EVENTLY_ADMIN_ID = 1; // Cambiar por el ID real cuando lo crees
    
    private final UniversalTimezoneService timezoneService;
    
    public CrearEventoCtrl(UniversalTimezoneService timezoneService) {
        this.timezoneService = timezoneService;
    }
    
    @GetMapping("/crearevento")
    public String mostrarCrearEvento(HttpSession session, Model model) {
        // Verificar si el usuario está logueado
        if (session.getAttribute("UsuarioActual") == null) {
            return "redirect:/";
        }
        
        return "crearevento";
    }
    
    @GetMapping("/crearevento/categorias")
    @ResponseBody
    public List<Categoria> obtenerCategorias(HttpSession session) {
        // Verificar si el usuario está logueado
        if (session.getAttribute("UsuarioActual") == null) {
            return Arrays.asList();
        }
        
        try {
            return CategoriaSrv.getAll();
        } catch (Exception e) {
            return Arrays.asList();
        }
    }
    
    @PostMapping("/crearevento/nueva-categoria")
    @ResponseBody
    public Map<String, Object> crearNuevaCategoria(
            @RequestParam String nombreCategoria,
            HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar si el usuario está logueado
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("success", false);
                response.put("error", "Usuario no autenticado");
                return response;
            }
            
            // Validar nombre de categoría
            if (nombreCategoria == null || nombreCategoria.trim().isEmpty()) {
                response.put("success", false);
                response.put("error", "El nombre de la categoría es obligatorio");
                return response;
            }
            
            if (nombreCategoria.trim().length() > 25) {
                response.put("success", false);
                response.put("error", "El nombre de la categoría no puede exceder 25 caracteres");
                return response;
            }
            
            // Verificar si la categoría ya existe
            List<Categoria> categoriasExistentes = CategoriaSrv.buscador(nombreCategoria.trim());
            for (Categoria cat : categoriasExistentes) {
                if (cat.getNombre().equalsIgnoreCase(nombreCategoria.trim())) {
                    response.put("success", true);
                    response.put("message", "La categoría ya existe");
                    response.put("categoria", cat);
                    return response;
                }
            }
            
            // Crear nueva categoría
            Categoria nuevaCategoria = new Categoria();
            nuevaCategoria.setNombre(nombreCategoria.trim());
            
            Integer categoriaId = CategoriaSrv.insert(nuevaCategoria);
            
            if (categoriaId > 0) {
                nuevaCategoria.setId(categoriaId);
                response.put("success", true);
                response.put("message", "Categoría creada exitosamente");
                response.put("categoria", nuevaCategoria);
            } else {
                response.put("success", false);
                response.put("error", "Error al crear la categoría");
            }
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Error interno del servidor");
        }
        
        return response;
    }
    
    @PostMapping("/crearevento")
    public String crearEvento(
            @RequestParam String nombre,
            @RequestParam String descripcion,
            @RequestParam LocalDateTime fecha,
            @RequestParam int precio,
            @RequestParam("eventImages") MultipartFile[] eventImages,
            @RequestParam(value = "categorias", required = false) String[] categorias,
            @RequestParam(value = "userTimezone", required = false) String userTimezone,
            HttpSession session,
            Model model
    ) {
        try {
            
            // Obtener usuario de la sesión
            Usuario usuario = (Usuario) session.getAttribute("UsuarioActual");

            // Validar datos del evento
            if (nombre == null || nombre.trim().isEmpty()) {
                model.addAttribute("error", "El nombre del evento es obligatorio");
                return "crearevento";
            }
            
            if (descripcion == null || descripcion.trim().isEmpty()) {
                model.addAttribute("error", "La descripción del evento es obligatoria");
                return "crearevento";
            }
            
            if (fecha == null) {
                model.addAttribute("error", "La fecha del evento es obligatoria");
                return "crearevento";
            }
            
            if (fecha.isBefore(LocalDateTime.now())) {
                model.addAttribute("error", "La fecha del evento no puede ser anterior a la fecha actual");
                return "crearevento";
            }
            
            if (precio < 0) {
                model.addAttribute("error", "El precio no puede ser negativo");
                return "crearevento";
            }
            
            // Validar que se hayan subido imágenes
            if (eventImages == null || eventImages.length == 0) {
                model.addAttribute("error", "Debes subir al menos una imagen para el evento");
                return "crearevento";
            }
            
            // Filtrar archivos válidos
            List<MultipartFile> imagenesValidas = Arrays.stream(eventImages)
                    .filter(file -> file != null && !file.isEmpty())
                    .toList();
            
            if (imagenesValidas.isEmpty()) {
                model.addAttribute("error", "No se encontraron imágenes válidas");
                return "crearevento";
            }
            
            if (imagenesValidas.size() > 10) {
                model.addAttribute("error", "Máximo 10 imágenes permitidas");
                return "crearevento";
            }
            
            // Determinar el organizador del evento
            int organizadorId;
            if (usuario.isAdmin()) {
                // Si es admin, asignar "evently" como organizador
                organizadorId = 13;
            } else {
                // Si no es admin, asignar el usuario actual como organizador
                organizadorId = usuario.getId();
            }
            
            // Detectar zona horaria del usuario (por defecto Europe/Madrid)
            String detectedTimezone = timezoneService.detectUserTimezone(userTimezone);
            
            // Crear el evento
            Evento evento = new Evento();
            evento.setNombre(nombre.trim());
            evento.setOrganizador(organizadorId);
            // La fecha viene en UTC desde el frontend, crear ZonedDateTime en UTC
            evento.setFecha(timezoneService.toUTCZoned(fecha, detectedTimezone));
            evento.setDescripcion(descripcion.trim());
            evento.setPrecio(precio);
            evento.setVisualizaciones(0);
            
            // Insertar el evento y obtener su ID
            int eventoId = EventoSrv.insert(evento);
            
            if (eventoId <= 0) {
                model.addAttribute("error", "Error al crear el evento");
                return "crearevento";
            }
            
            // Procesar y guardar las imágenes
            for (int i = 0; i < imagenesValidas.size(); i++) {
                MultipartFile imagen = imagenesValidas.get(i);
                
                try {
                    // Convertir imagen a bytes
                    byte[] imagenBytes = imagen.getBytes();
                    
                    // Insertar imagen y obtener ID
                    int imagenId = ImagenSrv.insert(imagenBytes);
                    
                    if (imagenId > 0) {
                        // Relacionar imagen con evento (orden = i + 1)
                        EventoSrv.addimagen(eventoId, imagenId, i + 1);
                    }
                    
                } catch (Exception e) {
                    // Continuar con las siguientes imágenes
                }
            }
            
            // Procesar categorías del evento
            if (categorias != null && categorias.length > 0) {
                
                for (String nombreCategoria : categorias) {
                    if (nombreCategoria != null && !nombreCategoria.trim().isEmpty()) {
                        try {
                            // Buscar la categoría por nombre
                            List<Categoria> categoriasEncontradas = CategoriaSrv.buscador(nombreCategoria.trim());
                            Categoria categoria = null;
                            
                            // Buscar coincidencia exacta (case-insensitive)
                            for (Categoria cat : categoriasEncontradas) {
                                if (cat.getNombre().equalsIgnoreCase(nombreCategoria.trim())) {
                                    categoria = cat;
                                    break;
                                }
                            }
                            
                            if (categoria != null) {
                                // Relacionar categoría con evento
                                EventoSrv.addCategoria(eventoId, categoria.getId());
                            }
                            
                        } catch (Exception e) {
                            // Continuar con las siguientes categorías
                        }
                    }
                }
            }
            
            // Añadir automáticamente al organizador como participante
            try {
                EventoSrv.participar(eventoId, organizadorId, 1, true); // rol 1 = organizador participante
            } catch (Exception e) {
                // No es crítico, el evento ya se creó correctamente
            }
            
            // Éxito
            model.addAttribute("success", "Evento creado exitosamente");
            return "redirect:/feed";
            
        } catch (Exception e) {
            model.addAttribute("error", "Error interno del servidor");
            return "crearevento";
        }
    }
}
