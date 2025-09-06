package com.Evently.main.bo;

import java.sql.Timestamp;

public class Amigos {
    private Integer idsolicitante;
    private Integer idreceptor;
    private Timestamp fecha;
    private Integer estado;

    public Amigos() {
    }

    public Amigos(Integer idsolicitante, Integer idreceptor, Timestamp fecha, Integer estado) {
        this.idsolicitante = idsolicitante;
        this.idreceptor = idreceptor;
        this.fecha = fecha;
        this.estado = estado;
    }

    public Integer getIdsolicitante() {
        return idsolicitante;
    }

    public void setIdsolicitante(Integer idsolicitante) {
        this.idsolicitante = idsolicitante;
    }

    public Integer getIdreceptor() {
        return idreceptor;
    }

    public void setIdreceptor(Integer idreceptor) {
        this.idreceptor = idreceptor;
    }

    public Timestamp getFecha() {
        return fecha;
    }

    public void setFecha(Timestamp fecha) {
        this.fecha = fecha;
    }

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
    }
}
