package com.Evently.main.srv;

import com.Evently.main.bo.Categoria;
import com.Evently.main.bo.Evento.EventoCategoria;
import com.Evently.main.dao.CategoriaDAO;
import com.Evently.main.dao.EventoDAO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoriaSrv {
    public static Integer insert(Categoria categoria){
        Integer id = CategoriaDAO.insert(categoria);
        return id;
    }

    public static Categoria getbyId(Integer id){
        Categoria categoria = CategoriaDAO.getById(id);
        return categoria;
    }

    public static List<Categoria> getbyEvento (Integer id){
        List<EventoCategoria> listaid = EventoDAO.getCategorias(id);
        List<Categoria> listacategorias = new ArrayList<Categoria>();
        for (EventoCategoria eventoCategoria : listaid){
            Categoria categoria = getbyId(eventoCategoria.getCategoriaId());
            listacategorias.add(categoria);
        }
        return listacategorias;
    }

    public static List<Categoria> buscador(String cadena) {
        return CategoriaDAO.buscador(cadena);
    }

    public static boolean update(Categoria categoria) {
        return CategoriaDAO.update(categoria);
    }

    public static boolean delete(Integer id) {
        return CategoriaDAO.delete(id);
    }
    
    public static List<Categoria> getAll() {
        return CategoriaDAO.buscador(""); // Cadena vacía devuelve todas las categorías
    }
}
