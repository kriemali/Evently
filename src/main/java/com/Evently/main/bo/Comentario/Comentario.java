package com.Evently.main.bo.Comentario;

import java.sql.Timestamp;

public class Comentario {
    private Integer id;
    private Integer autor;
    private Integer publicacion;
    private String contenido;
    private Timestamp fcreacion;

    public Comentario() {
    }

    public Comentario(Integer id, Integer autor, Integer publicacion, String contenido, Timestamp fcreacion) {
        this.id = id;
        this.autor = autor;
        this.publicacion = publicacion;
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

    public Integer getPublicacion() {
        return publicacion;
    }

    public void setPublicacion(Integer publicacion) {
        this.publicacion = publicacion;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public Timestamp getFcreacion() {
        return fcreacion;
    }

    public void setFcreacion(Timestamp fcreacion) {
        this.fcreacion = fcreacion;
    }
}
