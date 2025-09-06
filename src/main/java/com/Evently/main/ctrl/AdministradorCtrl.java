package com.Evently.main.ctrl;

import com.Evently.main.bo.Usuario;
import com.Evently.main.bo.Evento.Evento;
import com.Evently.main.bo.Publicacion.Publicacion;
import com.Evently.main.bo.Comentario.Comentario;
import com.Evently.main.bo.Categoria;
import com.Evently.main.srv.UsuarioSrv;
import com.Evently.main.srv.EventoSrv;
import com.Evently.main.srv.PublicacionSrv;
import com.Evently.main.srv.ComentarioSrv;
import com.Evently.main.srv.CategoriaSrv;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdministradorCtrl {
    
    @GetMapping("")
    public String panelAdministrador(HttpSession session, Model model) {
        // Verificar si el usuario está logueado y es administrador
        if (session.getAttribute("UsuarioActual") == null) {
            return "redirect:/";
        }
        
        Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
        if (!usuarioActual.isAdmin()) {
            return "redirect:/feed";
        }
        
        try {
            // Cargar todos los datos
            cargarDatosAdministrador(model);
            
            // Pasar el usuario actual a la vista
            model.addAttribute("usuarioActual", usuarioActual);
            
        } catch (Exception e) {
            System.err.println("Error cargando panel de administrador: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Error cargando el panel de administrador");
        }
        
        return "administrador";
    }
    
    private void cargarDatosAdministrador(Model model) {
        UsuarioSrv usuarioSrv = new UsuarioSrv();
        
        // Obtener todos los usuarios
        List<Usuario> todosUsuarios = obtenerTodosUsuarios();
        System.out.println("DEBUG - Usuarios obtenidos: " + todosUsuarios.size());
        model.addAttribute("usuarios", todosUsuarios);
        
        // Obtener todos los eventos
        List<Evento> todosEventos = obtenerTodosEventos();
        System.out.println("DEBUG - Eventos obtenidos: " + todosEventos.size());
        model.addAttribute("eventos", todosEventos);
        
        // Obtener todas las publicaciones
        List<Publicacion> todasPublicaciones = obtenerTodasPublicaciones();
        System.out.println("DEBUG - Publicaciones obtenidas: " + todasPublicaciones.size());
        model.addAttribute("publicaciones", todasPublicaciones);
        
        // Obtener todos los comentarios
        List<Comentario> todosComentarios = obtenerTodosComentarios();
        System.out.println("DEBUG - Comentarios obtenidos: " + todosComentarios.size());
        model.addAttribute("comentarios", todosComentarios);
        
        // Obtener todas las categorías
        List<Categoria> todasCategorias = obtenerTodasCategorias();
        System.out.println("DEBUG - Categorías obtenidas: " + todasCategorias.size());
        model.addAttribute("categorias", todasCategorias);
        
        // Crear mapas para información adicional
        Map<Integer, String> organizadoresEventos = new HashMap<>();
        Map<Integer, String> autoresPublicaciones = new HashMap<>();
        Map<Integer, String> autoresComentarios = new HashMap<>();
        Map<Integer, String> eventosPublicaciones = new HashMap<>();
        Map<Integer, Integer> eventosPorCategoria = new HashMap<>();
        
        // Mapear organizadores de eventos
        for (Evento evento : todosEventos) {
            Usuario organizador = usuarioSrv.getbyId(evento.getOrganizador());
            if (organizador != null) {
                organizadoresEventos.put(evento.getId(), organizador.getUsername());
            } else {
                organizadoresEventos.put(evento.getId(), "Usuario no encontrado");
            }
        }
        
        // Mapear autores de publicaciones
        for (Publicacion publicacion : todasPublicaciones) {
            Usuario autor = usuarioSrv.getbyId(publicacion.getAutor());
            if (autor != null) {
                autoresPublicaciones.put(publicacion.getId(), autor.getUsername());
            } else {
                autoresPublicaciones.put(publicacion.getId(), "Usuario no encontrado");
            }
            
            // Mapear eventos de publicaciones
            if (publicacion.getEvento() != null) {
                Evento evento = EventoSrv.getbyid(publicacion.getEvento());
                if (evento != null) {
                    eventosPublicaciones.put(publicacion.getId(), evento.getNombre());
                } else {
                    eventosPublicaciones.put(publicacion.getId(), "Evento no encontrado");
                }
            }
        }
        
        // Mapear autores de comentarios
        for (Comentario comentario : todosComentarios) {
            Usuario autor = usuarioSrv.getbyId(comentario.getAutor());
            if (autor != null) {
                autoresComentarios.put(comentario.getId(), autor.getUsername());
            } else {
                autoresComentarios.put(comentario.getId(), "Usuario no encontrado");
            }
        }
        
        // Contar eventos por categoría
        for (Categoria categoria : todasCategorias) {
            int contador = 0;
            for (Evento evento : todosEventos) {
                List<Categoria> categoriasEvento = CategoriaSrv.getbyEvento(evento.getId());
                for (Categoria catEvento : categoriasEvento) {
                    if (catEvento.getId().equals(categoria.getId())) {
                        contador++;
                        break; // Solo contar una vez por evento
                    }
                }
            }
            eventosPorCategoria.put(categoria.getId(), contador);
        }
        
        model.addAttribute("organizadoresEventos", organizadoresEventos);
        model.addAttribute("autoresPublicaciones", autoresPublicaciones);
        model.addAttribute("autoresComentarios", autoresComentarios);
        model.addAttribute("eventosPublicaciones", eventosPublicaciones);
        model.addAttribute("eventosPorCategoria", eventosPorCategoria);
    }
    
    private List<Usuario> obtenerTodosUsuarios() {
        // Usar el método específico para administradores que obtiene todos los usuarios
        return UsuarioSrv.getAllUsuarios();
    }
    
    private List<Evento> obtenerTodosEventos() {
        // Usar el método de búsqueda vacía que devuelve todos los eventos
        return EventoSrv.buscador("");
    }
    
    private List<Publicacion> obtenerTodasPublicaciones() {
        List<Publicacion> publicaciones = PublicacionSrv.getAll();
        System.out.println("DEBUG - PublicacionSrv.getAll() devolvió: " + publicaciones.size() + " publicaciones");
        return publicaciones;
    }
    
    private List<Comentario> obtenerTodosComentarios() {
        List<Comentario> comentarios = ComentarioSrv.getAll();
        System.out.println("DEBUG - ComentarioSrv.getAll() devolvió: " + comentarios.size() + " comentarios");
        return comentarios;
    }
    
    private List<Categoria> obtenerTodasCategorias() {
        List<Categoria> categorias = CategoriaSrv.getAll();
        System.out.println("DEBUG - CategoriaSrv.getAll() devolvió: " + categorias.size() + " categorías");
        return categorias;
    }
    
    @PostMapping("/usuario/{id}/eliminar")
    @ResponseBody
    public Map<String, Object> eliminarUsuario(@PathVariable Integer id, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar permisos de administrador
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("success", false);
                response.put("error", "Usuario no autenticado");
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (!usuarioActual.isAdmin()) {
                response.put("success", false);
                response.put("error", "No tienes permisos de administrador");
                return response;
            }
            
            // Eliminar usuario
            boolean eliminado = UsuarioSrv.delete(id);
            
            if (eliminado) {
                response.put("success", true);
                response.put("message", "Usuario eliminado exitosamente");
            } else {
                response.put("success", false);
                response.put("error", "Error eliminando el usuario");
            }
            
        } catch (Exception e) {
            System.err.println("Error eliminando usuario: " + e.getMessage());
            response.put("success", false);
            response.put("error", "Error interno del servidor");
        }
        
        return response;
    }
    
    @PostMapping("/evento/{id}/eliminar")
    @ResponseBody
    public Map<String, Object> eliminarEvento(@PathVariable Integer id, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar permisos de administrador
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("success", false);
                response.put("error", "Usuario no autenticado");
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (!usuarioActual.isAdmin()) {
                response.put("success", false);
                response.put("error", "No tienes permisos de administrador");
                return response;
            }
            
            // Eliminar evento
            boolean eliminado = EventoSrv.delete(id);
            
            if (eliminado) {
                response.put("success", true);
                response.put("message", "Evento eliminado exitosamente");
            } else {
                response.put("success", false);
                response.put("error", "Error eliminando el evento");
            }
            
        } catch (Exception e) {
            System.err.println("Error eliminando evento: " + e.getMessage());
            response.put("success", false);
            response.put("error", "Error interno del servidor");
        }
        
        return response;
    }
    
    @PostMapping("/publicacion/{id}/eliminar")
    @ResponseBody
    public Map<String, Object> eliminarPublicacion(@PathVariable Integer id, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar permisos de administrador
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("success", false);
                response.put("error", "Usuario no autenticado");
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (!usuarioActual.isAdmin()) {
                response.put("success", false);
                response.put("error", "No tienes permisos de administrador");
                return response;
            }
            
            // Eliminar publicación
            boolean eliminado = PublicacionSrv.delete(id);
            
            if (eliminado) {
                response.put("success", true);
                response.put("message", "Publicación eliminada exitosamente");
            } else {
                response.put("success", false);
                response.put("error", "Error eliminando la publicación");
            }
            
        } catch (Exception e) {
            System.err.println("Error eliminando publicación: " + e.getMessage());
            response.put("success", false);
            response.put("error", "Error interno del servidor");
        }
        
        return response;
    }
    
    @PostMapping("/comentario/{id}/eliminar")
    @ResponseBody
    public Map<String, Object> eliminarComentario(@PathVariable Integer id, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar permisos de administrador
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("success", false);
                response.put("error", "Usuario no autenticado");
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (!usuarioActual.isAdmin()) {
                response.put("success", false);
                response.put("error", "No tienes permisos de administrador");
                return response;
            }
            
            // Eliminar comentario
            boolean eliminado = ComentarioSrv.delete(id);
            
            if (eliminado) {
                response.put("success", true);
                response.put("message", "Comentario eliminado exitosamente");
            } else {
                response.put("success", false);
                response.put("error", "Error eliminando el comentario");
            }
            
        } catch (Exception e) {
            System.err.println("Error eliminando comentario: " + e.getMessage());
            response.put("success", false);
            response.put("error", "Error interno del servidor");
        }
        
        return response;
    }
    
    @PostMapping("/usuario/editar")
    @ResponseBody
    public Map<String, Object> editarUsuario(@RequestBody Map<String, Object> data, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar permisos de administrador
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("success", false);
                response.put("error", "Usuario no autenticado");
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (!usuarioActual.isAdmin()) {
                response.put("success", false);
                response.put("error", "No tienes permisos de administrador");
                return response;
            }
            
            // Obtener datos del formulario
            Integer id = Integer.parseInt(data.get("id").toString());
            String username = data.get("username").toString();
            String fullname = data.get("fullname").toString();
            String correo = data.get("correo").toString();
            Boolean organizador = Boolean.parseBoolean(data.get("organizador").toString());
            Boolean admin = Boolean.parseBoolean(data.get("admin").toString());
            
            // Actualizar usuario
            UsuarioSrv usuarioSrv = new UsuarioSrv();
            Usuario usuario = usuarioSrv.getbyId(id);
            if (usuario != null) {
                Map<String, Object> nuevosDatos = new HashMap<>();
                nuevosDatos.put("username", username);
                nuevosDatos.put("fullname", fullname);
                nuevosDatos.put("correo", correo);
                nuevosDatos.put("organizador", organizador);
                nuevosDatos.put("admin", admin);
                
                boolean actualizado = usuarioSrv.update(id, nuevosDatos);
                
                if (actualizado) {
                    response.put("success", true);
                    response.put("message", "Usuario actualizado exitosamente");
                } else {
                    response.put("success", false);
                    response.put("error", "Error actualizando el usuario");
                }
            } else {
                response.put("success", false);
                response.put("error", "Usuario no encontrado");
            }
            
        } catch (Exception e) {
            System.err.println("Error actualizando usuario: " + e.getMessage());
            response.put("success", false);
            response.put("error", "Error interno del servidor");
        }
        
        return response;
    }
    
    @PostMapping("/evento/editar")
    @ResponseBody
    public Map<String, Object> editarEvento(@RequestBody Map<String, Object> data, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar permisos de administrador
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("success", false);
                response.put("error", "Usuario no autenticado");
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (!usuarioActual.isAdmin()) {
                response.put("success", false);
                response.put("error", "No tienes permisos de administrador");
                return response;
            }
            
            // Obtener datos del formulario
            Integer id = Integer.parseInt(data.get("id").toString());
            String nombre = data.get("nombre").toString();
            String descripcion = data.get("descripcion").toString();
            String fechaStr = data.get("fecha").toString();
            Double precio = Double.parseDouble(data.get("precio").toString());
            String ubicacion = data.get("ubicacion").toString();
            
            // Actualizar evento
            Evento evento = EventoSrv.getbyid(id);
            if (evento != null) {
                Map<String, Object> camposActualizar = new HashMap<>();
                camposActualizar.put("nombre", nombre);
                camposActualizar.put("descripcion", descripcion);
                // Convertir fecha string a Timestamp
                java.sql.Timestamp fecha = java.sql.Timestamp.valueOf(fechaStr.replace("T", " ") + ":00");
                camposActualizar.put("fecha", fecha);
                camposActualizar.put("precio", precio);
                camposActualizar.put("ubicacion", ubicacion);
                
                boolean actualizado = EventoSrv.update(id, camposActualizar);
                
                if (actualizado) {
                    response.put("success", true);
                    response.put("message", "Evento actualizado exitosamente");
                } else {
                    response.put("success", false);
                    response.put("error", "Error actualizando el evento");
                }
            } else {
                response.put("success", false);
                response.put("error", "Evento no encontrado");
            }
            
        } catch (Exception e) {
            System.err.println("Error actualizando evento: " + e.getMessage());
            response.put("success", false);
            response.put("error", "Error interno del servidor");
        }
        
        return response;
    }
    
    @PostMapping("/publicacion/editar")
    @ResponseBody
    public Map<String, Object> editarPublicacion(@RequestBody Map<String, Object> data, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar permisos de administrador
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("success", false);
                response.put("error", "Usuario no autenticado");
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (!usuarioActual.isAdmin()) {
                response.put("success", false);
                response.put("error", "No tienes permisos de administrador");
                return response;
            }
            
            // Obtener datos del formulario
            Integer id = Integer.parseInt(data.get("id").toString());
            String contenido = data.get("contenido").toString();
            
            // Actualizar publicación
            PublicacionSrv publicacionSrv = new PublicacionSrv();
            Publicacion publicacion = PublicacionSrv.getbyId(id);
            if (publicacion != null) {
                boolean actualizado = publicacionSrv.update(id, contenido);
                
                if (actualizado) {
                    response.put("success", true);
                    response.put("message", "Publicación actualizada exitosamente");
                } else {
                    response.put("success", false);
                    response.put("error", "Error actualizando la publicación");
                }
            } else {
                response.put("success", false);
                response.put("error", "Publicación no encontrada");
            }
            
        } catch (Exception e) {
            System.err.println("Error actualizando publicación: " + e.getMessage());
            response.put("success", false);
            response.put("error", "Error interno del servidor");
        }
        
        return response;
    }
    
    @PostMapping("/comentario/editar")
    @ResponseBody
    public Map<String, Object> editarComentario(@RequestBody Map<String, Object> data, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar permisos de administrador
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("success", false);
                response.put("error", "Usuario no autenticado");
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (!usuarioActual.isAdmin()) {
                response.put("success", false);
                response.put("error", "No tienes permisos de administrador");
                return response;
            }
            
            // Obtener datos del formulario
            Integer id = Integer.parseInt(data.get("id").toString());
            String contenido = data.get("contenido").toString();
            
            // Actualizar comentario
            Comentario comentario = ComentarioSrv.getbyId(id);
            if (comentario != null) {
                boolean actualizado = ComentarioSrv.update(id, contenido);
                
                if (actualizado) {
                    response.put("success", true);
                    response.put("message", "Comentario actualizado exitosamente");
                } else {
                    response.put("success", false);
                    response.put("error", "Error actualizando el comentario");
                }
            } else {
                response.put("success", false);
                response.put("error", "Comentario no encontrado");
            }
            
        } catch (Exception e) {
            System.err.println("Error actualizando comentario: " + e.getMessage());
            response.put("success", false);
            response.put("error", "Error interno del servidor");
        }
        
        return response;
    }
    
    // Endpoints para categorías
    @PostMapping("/categoria/crear")
    @ResponseBody
    public Map<String, Object> crearCategoria(@RequestParam String nombre, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar permisos de administrador
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("success", false);
                response.put("error", "Usuario no autenticado");
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (!usuarioActual.isAdmin()) {
                response.put("success", false);
                response.put("error", "No tienes permisos de administrador");
                return response;
            }
            
            // Validar nombre
            if (nombre == null || nombre.trim().isEmpty()) {
                response.put("success", false);
                response.put("error", "El nombre de la categoría es obligatorio");
                return response;
            }
            
            if (nombre.trim().length() > 50) {
                response.put("success", false);
                response.put("error", "El nombre de la categoría no puede exceder 50 caracteres");
                return response;
            }
            
            // Verificar si la categoría ya existe
            List<Categoria> categoriasExistentes = CategoriaSrv.buscador(nombre.trim());
            for (Categoria cat : categoriasExistentes) {
                if (cat.getNombre().equalsIgnoreCase(nombre.trim())) {
                    response.put("success", false);
                    response.put("error", "Ya existe una categoría con ese nombre");
                    return response;
                }
            }
            
            // Crear nueva categoría
            Categoria nuevaCategoria = new Categoria();
            nuevaCategoria.setNombre(nombre.trim());
            
            Integer categoriaId = CategoriaSrv.insert(nuevaCategoria);
            
            if (categoriaId > 0) {
                response.put("success", true);
                response.put("message", "Categoría creada exitosamente");
            } else {
                response.put("success", false);
                response.put("error", "Error al crear la categoría");
            }
            
        } catch (Exception e) {
            System.err.println("Error creando categoría: " + e.getMessage());
            response.put("success", false);
            response.put("error", "Error interno del servidor");
        }
        
        return response;
    }
    
    @PostMapping("/categoria/editar")
    @ResponseBody
    public Map<String, Object> editarCategoria(@RequestParam Integer id, @RequestParam String nombre, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar permisos de administrador
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("success", false);
                response.put("error", "Usuario no autenticado");
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (!usuarioActual.isAdmin()) {
                response.put("success", false);
                response.put("error", "No tienes permisos de administrador");
                return response;
            }
            
            // Validar nombre
            if (nombre == null || nombre.trim().isEmpty()) {
                response.put("success", false);
                response.put("error", "El nombre de la categoría es obligatorio");
                return response;
            }
            
            if (nombre.trim().length() > 50) {
                response.put("success", false);
                response.put("error", "El nombre de la categoría no puede exceder 50 caracteres");
                return response;
            }
            
            // Verificar si la categoría existe
            Categoria categoria = CategoriaSrv.getbyId(id);
            if (categoria == null) {
                response.put("success", false);
                response.put("error", "Categoría no encontrada");
                return response;
            }
            
            // Verificar si ya existe otra categoría con ese nombre
            List<Categoria> categoriasExistentes = CategoriaSrv.buscador(nombre.trim());
            for (Categoria cat : categoriasExistentes) {
                if (!cat.getId().equals(id) && cat.getNombre().equalsIgnoreCase(nombre.trim())) {
                    response.put("success", false);
                    response.put("error", "Ya existe otra categoría con ese nombre");
                    return response;
                }
            }
            
            // Actualizar categoría
            categoria.setNombre(nombre.trim());
            boolean actualizado = CategoriaSrv.update(categoria);
            
            if (actualizado) {
                response.put("success", true);
                response.put("message", "Categoría actualizada exitosamente");
            } else {
                response.put("success", false);
                response.put("error", "Error actualizando la categoría");
            }
            
        } catch (Exception e) {
            System.err.println("Error actualizando categoría: " + e.getMessage());
            response.put("success", false);
            response.put("error", "Error interno del servidor");
        }
        
        return response;
    }
    
    @PostMapping("/categoria/{id}/eliminar")
    @ResponseBody
    public Map<String, Object> eliminarCategoria(@PathVariable Integer id, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar permisos de administrador
            if (session.getAttribute("UsuarioActual") == null) {
                response.put("success", false);
                response.put("error", "Usuario no autenticado");
                return response;
            }
            
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (!usuarioActual.isAdmin()) {
                response.put("success", false);
                response.put("error", "No tienes permisos de administrador");
                return response;
            }
            
            // Verificar si la categoría existe
            Categoria categoria = CategoriaSrv.getbyId(id);
            if (categoria == null) {
                response.put("success", false);
                response.put("error", "Categoría no encontrada");
                return response;
            }
            
            // Verificar si hay eventos asociados a esta categoría
            List<Evento> eventosConCategoria = EventoSrv.buscador("");
            for (Evento evento : eventosConCategoria) {
                List<Categoria> categoriasEvento = CategoriaSrv.getbyEvento(evento.getId());
                for (Categoria catEvento : categoriasEvento) {
                    if (catEvento.getId().equals(id)) {
                        response.put("success", false);
                        response.put("error", "No se puede eliminar la categoría porque tiene eventos asociados");
                        return response;
                    }
                }
            }
            
            // Eliminar categoría
            boolean eliminado = CategoriaSrv.delete(id);
            
            if (eliminado) {
                response.put("success", true);
                response.put("message", "Categoría eliminada exitosamente");
            } else {
                response.put("success", false);
                response.put("error", "Error eliminando la categoría");
            }
            
        } catch (Exception e) {
            System.err.println("Error eliminando categoría: " + e.getMessage());
            response.put("success", false);
            response.put("error", "Error interno del servidor");
        }
        
        return response;
    }
}
