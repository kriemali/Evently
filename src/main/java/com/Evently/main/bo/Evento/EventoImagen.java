package com.Evently.main.bo.Evento;

public class EventoImagen {
    private Integer eventoId;
    private Integer imagenId;
    private Integer orden;

    public EventoImagen() {
    }

    public EventoImagen(Integer eventoId, Integer imagenId) {
        this.eventoId = eventoId;
        this.imagenId = imagenId;
    }

    public EventoImagen(Integer eventoId, Integer imagenId, Integer orden) {
        this.eventoId = eventoId;
        this.imagenId = imagenId;
        this.orden = orden;
    }

    public Integer getEventoId() {
        return eventoId;
    }

    public void setEventoId(Integer eventoId) {
        this.eventoId = eventoId;
    }

    public Integer getImagenId() {
        return imagenId;
    }

    public void setImagenId(Integer imagenId) {
        this.imagenId = imagenId;
    }

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }
}
