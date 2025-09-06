package com.Evently.main.bo.Evento;

public class EventoParticipante {
    private Integer eventoId;
    private Integer usuarioId;
    private Integer rol;

    public EventoParticipante() {
    }

    public EventoParticipante(Integer eventoId, Integer usuarioId, Integer rol) {
        this.eventoId = eventoId;
        this.usuarioId = usuarioId;
        this.rol = rol;
    }

    public Integer getEventoId() {
        return eventoId;
    }

    public void setEventoId(Integer eventoId) {
        this.eventoId = eventoId;
    }

    public Integer getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Integer usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Integer getRol() {
        return rol;
    }

    public void setRol(Integer rol) {
        this.rol = rol;
    }
}
