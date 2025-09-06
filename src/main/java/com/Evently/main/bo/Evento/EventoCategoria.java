package com.Evently.main.bo.Evento;

public class EventoCategoria {
    private Integer eventoId;
    private Integer categoriaId;

    public EventoCategoria() {
    }

    public EventoCategoria(Integer eventoId, Integer categoriaId) {
        this.eventoId = eventoId;
        this.categoriaId = categoriaId;
    }

    public Integer getEventoId() {
        return eventoId;
    }

    public void setEventoId(Integer eventoId) {
        this.eventoId = eventoId;
    }

    public Integer getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Integer categoriaId) {
        this.categoriaId = categoriaId;
    }
}
