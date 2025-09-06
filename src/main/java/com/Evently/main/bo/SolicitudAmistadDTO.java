package com.Evently.main.bo;

import java.sql.Timestamp;

/**
 * DTO que combina datos de Amigos con información del Usuario solicitante
 */
public class SolicitudAmistadDTO {
    private Amigos amistad;
    private Usuario solicitante;
    private Integer eventosEnComun;
    
    public SolicitudAmistadDTO() {}
    
    public SolicitudAmistadDTO(Amigos amistad, Usuario solicitante, Integer eventosEnComun) {
        this.amistad = amistad;
        this.solicitante = solicitante;
        this.eventosEnComun = eventosEnComun;
    }
    
    // Getters y setters
    public Amigos getAmistad() {
        return amistad;
    }
    
    public void setAmistad(Amigos amistad) {
        this.amistad = amistad;
    }
    
    public Usuario getSolicitante() {
        return solicitante;
    }
    
    public void setSolicitante(Usuario solicitante) {
        this.solicitante = solicitante;
    }
    
    public Integer getEventosEnComun() {
        return eventosEnComun;
    }
    
    public void setEventosEnComun(Integer eventosEnComun) {
        this.eventosEnComun = eventosEnComun;
    }
    
    // Métodos de conveniencia para acceder a datos de amistad
    public Integer getIdSolicitante() {
        return amistad != null ? amistad.getIdsolicitante() : null;
    }
    
    public Timestamp getFechaSolicitud() {
        return amistad != null ? amistad.getFecha() : null;
    }
    
    public Integer getEstado() {
        return amistad != null ? amistad.getEstado() : null;
    }
    
    // Métodos de conveniencia para acceder a datos del usuario
    public String getUsername() {
        return solicitante != null ? solicitante.getUsername() : null;
    }
    
    public String getFullname() {
        return solicitante != null ? solicitante.getFullname() : null;
    }
    
    public Integer getFotoId() {
        return solicitante != null ? solicitante.getFotoId() : null;
    }
}
