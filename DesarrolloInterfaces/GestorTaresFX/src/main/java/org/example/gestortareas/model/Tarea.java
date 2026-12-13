package org.example.gestortareas.model;

public class Tarea {
    private String id;
    private String nombre;
    private String descripcion;
    private int porcentaje;
    private String responsable;
    private String ubicacion;

    public Tarea() {}

    public Tarea(String id, String nombre, String descripcion, int porcentaje,
                 String responsable, String ubicacion) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.porcentaje = porcentaje;
        this.responsable = responsable;
        this.ubicacion = ubicacion;
    }

    public String getEstado() {
        if (porcentaje <= 0) return "No iniciada";
        if (porcentaje >= 100) return "Finalizada";
        return "En curso";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public int getPorcentaje() { return porcentaje; }
    public void setPorcentaje(int porcentaje) { this.porcentaje = porcentaje; }
    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }
    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }
}