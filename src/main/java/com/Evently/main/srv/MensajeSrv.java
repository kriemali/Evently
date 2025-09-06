package com.Evently.main.srv;

import com.Evently.main.bo.Mensaje;
import com.Evently.main.dao.MensajeDAO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MensajeSrv {
    public static int crearMensaje (Mensaje mensaje){
        int idMensaje = MensajeDAO.insertMensaje(mensaje);
        return idMensaje;
    }

    public static List<Mensaje> RecuperarConversacion(int emisor, int receptor){
        List<Mensaje> Conversacion = MensajeDAO.getConversacion(emisor,receptor);
        return Conversacion;
    }

    public static List<Mensaje> Mensajeria(Integer idusuario) {
        // Obtenemos primero la lista de IDs de mensajes
        List<Integer> listamensajes = MensajeDAO.Mensajeria(idusuario);

        // Creamos la lista que vamos a devolver
        List<Mensaje> mensajes = new ArrayList<>();

        // Para cada ID de mensaje, recuperamos el mensaje completo y lo añadimos a la lista
        for (Integer idMensaje : listamensajes) {
            Mensaje mensaje = MensajeDAO.getbyId(idMensaje);
            // Solo añadimos mensajes válidos (no nulos)
            if (mensaje != null && mensaje.getId() != 0) {
                mensajes.add(mensaje);
            }
        }

        // Devolvemos la lista de mensajes completos
        return mensajes;
    }

    public static boolean borrarTodo(Integer idusuario){
        boolean borrartodo = MensajeDAO.deleteAll(idusuario);
        return borrartodo;
    }

    public static boolean editar(Integer id, String contenido){
        boolean editado = false;
        Mensaje mensaje = MensajeDAO.getbyId(id);
        if (contenido.isEmpty()){
            System.out.println("Mensaje no puede estar vacio");
            return editado;
        }
        if (mensaje.getId()==0){
            System.out.println("Mensaje no encontrado");
            return editado;
        }
        editado = MensajeDAO.updatebyId(id,contenido);
        return editado;
    }

    public static Mensaje getById(int id) {
        return MensajeDAO.getbyId(id);
    }
}
