package com.Evently.main.bo.Publicacion;

public class PublicacionImagen {
    private Integer publicacionId;
    private Integer imagenId;
    private Integer orden;

    public PublicacionImagen() {
    }

    public PublicacionImagen(Integer publicacionId, Integer imagenId, Integer orden) {
        this.publicacionId = publicacionId;
        this.imagenId = imagenId;
        this.orden = orden;
    }

    public Integer getPublicacionId() {
        return publicacionId;
    }

    public void setPublicacionId(Integer publicacionId) {
        this.publicacionId = publicacionId;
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
