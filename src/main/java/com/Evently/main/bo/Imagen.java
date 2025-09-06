package com.Evently.main.bo;

public class Imagen {
    private Integer id;
    private byte[] contenido;

    public Imagen() {
    }

    public Imagen(Integer id, byte[] contenido) {
        this.id = id;
        this.contenido = contenido;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public byte[] getContenido() {
        return contenido;
    }

    public void setContenido(byte[] contenido) {
        this.contenido = contenido;
    }
}
