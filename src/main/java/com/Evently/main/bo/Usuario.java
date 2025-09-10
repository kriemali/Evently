package com.Evently.main.bo;

import java.io.Serializable;

public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Integer id;
    private String username;
    private String password;
    private String fullname;
    private String correo;
    private Integer fotoId;
    private boolean organizador = false;
    private boolean admin = false;

    public Usuario() {
    }

    public Usuario(Integer id, String username, String password, String fullname, String correo, Integer fotoId, boolean organizador, boolean admin) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullname = fullname;
        this.correo = correo;
        this.fotoId = fotoId;
        this.organizador = organizador;
        this.admin = admin;
    }

    // Getters y setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getCorreo() {
        return correo;
    }

    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public Integer getFotoId() {
        return fotoId;
    }

    public void setFotoId(Integer fotoId) {
        this.fotoId = fotoId;
    }

    public boolean isOrganizador() {
        return organizador;
    }

    public void setOrganizador(boolean organizador) {
        this.organizador = organizador;
    }

    public boolean isAdmin() {
        return admin;
    }

    public void setAdmin(boolean admin) {
        this.admin = admin;
    }
}
