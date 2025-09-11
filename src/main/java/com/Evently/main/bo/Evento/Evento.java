package com.Evently.main.bo.Evento;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class Evento {
    private Integer id;
    private String nombre;
    private Integer organizador;
    private OffsetDateTime fecha;
    private String descripcion;
    private Integer precio;
    private Integer visualizaciones;

    public Evento() {
    }

    public Evento(Integer id, String nombre, Integer organizador, OffsetDateTime fecha, String descripcion, Integer precio, Integer visualizaciones) {
        this.id = id;
        this.nombre = nombre;
        this.organizador = organizador;
        this.fecha = fecha;
        this.descripcion = descripcion;
        this.precio = precio;
        this.visualizaciones = visualizaciones;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getOrganizador() {
        return organizador;
    }

    public void setOrganizador(Integer organizador) {
        this.organizador = organizador;
    }

    public OffsetDateTime getFecha() {
        return fecha;
    }

    public void setFecha(OffsetDateTime fecha) {
        this.fecha = fecha;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getPrecio() {
        return precio;
    }

    public void setPrecio(Integer precio) {
        this.precio = precio;
    }

    public Integer getVisualizaciones() {
        return visualizaciones;
    }

    public void setVisualizaciones(Integer visualizaciones) {
        this.visualizaciones = visualizaciones;
    }
}
