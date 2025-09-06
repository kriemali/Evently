package com.Evently.main.bo.Publicacion;

import java.sql.Timestamp;

public class Publicacion {
    private Integer id;
    private Integer autor;
    private Integer evento;
    private String contenido;
    private Timestamp fcreacion;

    public Publicacion() {
    }

    public Publicacion(Integer id, Integer autor, Integer evento, String contenido, Timestamp fcreacion) {
        this.id = id;
        this.autor = autor;
        this.evento = evento;
        this.contenido = contenido;
        this.fcreacion = fcreacion;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getAutor() {
        return autor;
    }

    public void setAutor(Integer autor) {
        this.autor = autor;
    }

    public Integer getEvento() {
        return evento;
    }

    public void setEvento(Integer evento) {
        this.evento = evento;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public Timestamp getfcreacion() {
        return fcreacion;
    }

    public void setfcreacion(Timestamp fcreacion) {
        this.fcreacion = fcreacion;
    }
}
