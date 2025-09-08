package com.Evently.main.srv;

import com.Evently.main.bo.Categoria;
import com.Evently.main.bo.Evento.Evento;
import com.Evently.main.bo.Evento.EventoImagen;
import com.Evently.main.bo.Publicacion.Publicacion;
import com.Evently.main.bo.Usuario;
import com.Evently.main.dao.EventoDAO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class EventoSrv {
    public static Integer insert(Evento evento){
        Integer idevento = 0;
        UsuarioSrv usuariosrv = new UsuarioSrv();
        Integer idusuario = evento.getOrganizador();
        Usuario usuario = usuariosrv.getbyId(idusuario);
        boolean existeOrganizador = usuariosrv.existeid(usuario.getId());
        if (existeOrganizador){
            idevento = EventoDAO.insert(evento);
        }
        return idevento;
    }

    public static Evento getbyid(Integer id){
        Evento evento = EventoDAO.getById(id);
        return evento;
    }

    public static boolean update (Integer idevento, Map<String, Object> CamposActualizar){
        boolean modificado = EventoDAO.updatebyId(idevento,CamposActualizar);
        return modificado;
    }

    public static boolean participar(Integer idevento, Integer idusuario, Integer rol, boolean confirmado){
        boolean participa = EventoDAO.addParticipante(idevento,idusuario,rol,confirmado);
        return participa;
    }

    public static boolean noparticipar(Integer idevento, Integer idusuario){
        boolean realizado = EventoDAO.deleteParticipante(idevento,idusuario);
        return realizado;
    }

    public static boolean addCategoria(Integer idevento, Integer idcategoria){
        boolean realizado = EventoDAO.addCategoria(idevento, idcategoria);
        return realizado;
    }

    public static boolean removeCategoria(Integer idevento, Integer idcategoria){
        boolean realizado =  EventoDAO.deleteCategoria(idevento,idcategoria);
        return realizado;
    }

    public static boolean addimagen(Integer idevento, Integer idimagen,Integer orden){
        boolean realizado = EventoDAO.addImagen(idevento,idimagen,orden);
        return realizado;
    }

    public static boolean deleteImagen(Integer idevento, Integer imagenId){
        boolean realizado = EventoDAO.deleteImagen(idevento, imagenId);
        return realizado;
    }

	public static List<Categoria> getCategorias (Integer id) {
		List<Categoria> listacategorias = CategoriaSrv.getbyEvento(id);
		return listacategorias;
	}

    public static List<Evento> buscador (String cadena){
        List<Integer> ids = EventoDAO.buscador(cadena);
        List<Evento> eventos = new java.util.ArrayList<>();
        for (Integer id : ids){
            Evento ev = getbyid(id);
            if (ev != null){
                eventos.add(ev);
            }
        }
        return eventos;
    }

    public static List<Evento> getEventosByOrganizador(Integer organizadorId) {
        List<Integer> ids = EventoDAO.getByOrganizador(organizadorId);
        List<Evento> eventos = new java.util.ArrayList<>();
        for (Integer id : ids) {
            Evento ev = getbyid(id);
            if (ev != null) {
                eventos.add(ev);
            }
        }
        return eventos;
    }

    public static List<EventoImagen> getImagenes(Integer eventoId) {
        return EventoDAO.getImagenes(eventoId);
    }

    public static List<Evento> getFeed() {
        List<Integer> ids = EventoDAO.getFeedEventos();
        List<Evento> eventos = new java.util.ArrayList<>();
        for (Integer id : ids) {
            Evento ev = getbyid(id);
            if (ev != null) {
                eventos.add(ev);
            }
        }
        return eventos;
    }

    public static boolean isUserParticipant(Integer eventoId, Integer usuarioId) {
        return EventoDAO.isUserParticipant(eventoId, usuarioId);
    }

    public static boolean isUserPendingParticipant(Integer eventoId, Integer usuarioId) {
        return EventoDAO.isUserPendingParticipant(eventoId, usuarioId);
    }

    public static boolean delete(Integer id){
        //se borran primero todas las publicaciones (y sus relaciones) con el evento
        List<Publicacion> listapublicaciones = PublicacionSrv.getbyEvento(id);
        for (Publicacion publicacion : listapublicaciones){
            PublicacionSrv.delete(publicacion.getId());
        }
        //Una vez borradas todas las relaciones al evento se procede a borrar este (junto a sus relaciones conjuntas)
        return EventoDAO.delete(id);
    }

    public static boolean incrementarVisualizaciones(Integer eventoId) {
        return EventoDAO.incrementarVisualizaciones(eventoId);
    }

    public static List<Usuario> getParticipantesCompletos(Integer eventoId) {
        return EventoDAO.getParticipantesCompletos(eventoId);
    }

    public static List<Evento> getEventosParaPublicar(Integer usuarioId) {
        return EventoDAO.getEventosParaPublicar(usuarioId);
    }
    
    public static boolean actualizarOrdenImagen(Integer eventoId, Integer imagenId, Integer nuevoOrden) {
        return EventoDAO.actualizarOrdenImagen(eventoId, imagenId, nuevoOrden);
    }

    public static boolean confirmarParticipacion(Integer eventoId, Integer usuarioId){
        return EventoDAO.confirmarParticipacion(eventoId, usuarioId);
    }
}
