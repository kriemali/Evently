package com.Evently.main.bo.Evento;

public class EventoParticipante {
    private Integer eventoId;
    private Integer usuarioId;
    private Integer rol;
    private boolean confirmado;

    public EventoParticipante() {
    }

    public EventoParticipante(Integer eventoId, Integer usuarioId, Integer rol, boolean confirmado) {
        this.eventoId = eventoId;
        this.usuarioId = usuarioId;
        this.rol = rol;
        this.confirmado = confirmado;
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

    public boolean isConfirmado() {
        return confirmado;
    }

    public void setConfirmado(boolean confirmado) {
        this.confirmado = confirmado;
    }
}
