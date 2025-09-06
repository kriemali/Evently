package com.Evently.main.bo.Publicacion;

import java.sql.Timestamp;

public class PublicacionLikes {
    private Integer publicacionId;
    private Integer usuarioId;
    private Timestamp fechaLike;

    public PublicacionLikes() {
    }

    public PublicacionLikes(Integer publicacionId, Integer usuarioId, Timestamp fechaLike) {
        this.publicacionId = publicacionId;
        this.usuarioId = usuarioId;
        this.fechaLike = fechaLike;
    }

    public Integer getPublicacionId() {
        return publicacionId;
    }

    public void setPublicacionId(Integer publicacionId) {
        this.publicacionId = publicacionId;
    }

    public Integer getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Integer usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Timestamp getFechaLike() {
        return fechaLike;
    }

    public void setFechaLike(Timestamp fechaLike) {
        this.fechaLike = fechaLike;
    }
}
