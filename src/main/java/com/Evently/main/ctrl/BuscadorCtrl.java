package com.Evently.main.ctrl;

import com.Evently.main.bo.Categoria;
import com.Evently.main.bo.Evento.Evento;
import com.Evently.main.bo.Usuario;
import com.Evently.main.srv.CategoriaSrv;
import com.Evently.main.srv.EventoSrv;
import com.Evently.main.srv.UsuarioSrv;
import com.Evently.main.srv.SimpleTimezoneService;
import com.Evently.main.dao.UsuarioDAO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;

@Controller
@RequestMapping("/buscador")
public class BuscadorCtrl {

    @Autowired
    private SimpleTimezoneService timezoneService;

    @GetMapping("")
    public String mostrarBuscador(@RequestParam(defaultValue = "eventos") String tipo, 
                                 @RequestParam(defaultValue = "") String query,
                                 @RequestParam(defaultValue = "") String categoria,
                                 @RequestParam(defaultValue = "") String fechaDesde,
                                 @RequestParam(defaultValue = "") String fechaHasta,
                                 HttpSession session, Model model) {
        
        // Verificar si el usuario está logueado
        if (session.getAttribute("UsuarioActual") == null) {
            return "redirect:/";
        }
        
        try {
            // Obtener usuario actual
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            
            List<?> resultados = null;
            
            if ("usuarios".equals(tipo)) {
                // Búsqueda de usuarios
                UsuarioSrv usuarioSrv = new UsuarioSrv();
                resultados = usuarioSrv.Buscador(query, usuarioActual.getId());
                
                // Calcular coincidencias para cada usuario encontrado
                Map<Integer, Integer> coincidencias = new HashMap<>();
                if (resultados != null) {
                    for (Object obj : resultados) {
                        Usuario usuario = (Usuario) obj;
                        int eventosComunes = UsuarioDAO.contarEventosCoincidentes(usuarioActual.getId(), usuario.getId());
                        coincidencias.put(usuario.getId(), eventosComunes);
                    }
                }
                model.addAttribute("coincidencias", coincidencias);
            } else {
                // Búsqueda de eventos (por defecto)
                resultados = EventoSrv.buscador(query);
                
                // Convertir fechas UTC a zona horaria del usuario
                if (resultados != null) {
                    String userTimezone = timezoneService.detectUserTimezone("Europe/Madrid");
                    for (Object obj : resultados) {
                        if (obj instanceof Evento) {
                            Evento evento = (Evento) obj;
                            LocalDateTime fechaLocal = timezoneService.fromUTC(evento.getFecha(), userTimezone);
                            evento.setFecha(fechaLocal);
                        }
                    }
                }
                
                // Si hay filtros aplicados, filtrar los resultados
                if (resultados != null && (!categoria.isEmpty() || !fechaDesde.isEmpty() || !fechaHasta.isEmpty())) {
                    resultados = filtrarEventos(resultados, categoria, fechaDesde, fechaHasta);
                }
            }
            
            // Cargar todas las categorías disponibles para el filtro
            List<Categoria> categoriasDisponibles = CategoriaSrv.getAll();
            
            // Pasar datos al modelo
            model.addAttribute("usuarioActual", usuarioActual);
            model.addAttribute("tipoBusqueda", tipo);
            model.addAttribute("query", query);
            model.addAttribute("categoria", categoria);
            model.addAttribute("fechaDesde", fechaDesde);
            model.addAttribute("fechaHasta", fechaHasta);
            model.addAttribute("categoriasDisponibles", categoriasDisponibles);
            model.addAttribute("resultados", resultados);
            model.addAttribute("totalResultados", resultados != null ? resultados.size() : 0);
            
        } catch (Exception e) {
            model.addAttribute("error", "Error realizando la búsqueda");
        }
        
        return "buscador";
    }
    
    /**
     * Filtra la lista de eventos según los criterios especificados
     */
    private List<Evento> filtrarEventos(List<?> eventos, String categoria, String fechaDesde, String fechaHasta) {
        List<Evento> eventosFiltrados = new ArrayList<>();
        
        // Detectar zona horaria del usuario (por defecto Europe/Madrid)
        String userTimezone = timezoneService.detectUserTimezone("Europe/Madrid");
        
        for (Object obj : eventos) {
            if (obj instanceof Evento) {
                Evento evento = (Evento) obj;
                
                // Convertir fecha UTC a zona horaria del usuario
                LocalDateTime fechaLocal = timezoneService.fromUTC(evento.getFecha(), userTimezone);
                evento.setFecha(fechaLocal);
                
                boolean cumpleFiltros = true;
                
                // Filtro por categoría
                if (!categoria.isEmpty()) {
                    List<Categoria> categoriasEvento = CategoriaSrv.getbyEvento(evento.getId());
                    boolean tieneCategoria = false;
                    for (Categoria cat : categoriasEvento) {
                        if (cat.getNombre().equalsIgnoreCase(categoria)) {
                            tieneCategoria = true;
                            break;
                        }
                    }
                    if (!tieneCategoria) {
                        cumpleFiltros = false;
                    }
                }
                
                // Filtro por fecha desde
                if (cumpleFiltros && !fechaDesde.isEmpty()) {
                    try {
                        LocalDateTime fechaDesdeFiltro = LocalDateTime.parse(fechaDesde + "T00:00:00");
                        if (evento.getFecha().isBefore(fechaDesdeFiltro)) {
                            cumpleFiltros = false;
                        }
                    } catch (DateTimeParseException e) {
                        // Ignorar fecha inválida
                    }
                }
                
                // Filtro por fecha hasta
                if (cumpleFiltros && !fechaHasta.isEmpty()) {
                    try {
                        LocalDateTime fechaHastaFiltro = LocalDateTime.parse(fechaHasta + "T23:59:59");
                        if (evento.getFecha().isAfter(fechaHastaFiltro)) {
                            cumpleFiltros = false;
                        }
                    } catch (DateTimeParseException e) {
                        // Ignorar fecha inválida
                    }
                }
                
                if (cumpleFiltros) {
                    eventosFiltrados.add(evento);
                }
            }
        }
        
        return eventosFiltrados;
    }
}
