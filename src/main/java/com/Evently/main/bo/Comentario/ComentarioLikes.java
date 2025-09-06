package com.Evently.main.bo.Comentario;

public class ComentarioLikes {
    private Integer comentarioId;
    private Integer usuarioId;

    public ComentarioLikes() {
    }

    public ComentarioLikes(Integer comentarioId, Integer usuarioId) {
        this.comentarioId = comentarioId;
        this.usuarioId = usuarioId;
    }

    public Integer getComentarioId() {
        return comentarioId;
    }

    public void setComentarioId(Integer comentarioId) {
        this.comentarioId = comentarioId;
    }

    public Integer getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Integer usuarioId) {
        this.usuarioId = usuarioId;
    }
}
