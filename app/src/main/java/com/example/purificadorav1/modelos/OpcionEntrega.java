package com.example.purificadorav1.modelos;

public class OpcionEntrega {
    private String id;
    private String tipo;
    private String titulo;
    private String descripcion;
    private String direccion;
    private String informacionAdicional;
    private String horario;
    private int icono;
    private int color;
    private boolean disponible;

    public OpcionEntrega(String id, String tipo, String titulo, String descripcion,
                         String direccion, String informacionAdicional, int icono, int color) {
        this.id = id;
        this.tipo = tipo;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.direccion = direccion;
        this.informacionAdicional = informacionAdicional;
        this.horario = informacionAdicional;
        this.icono = icono;
        this.color = color;
        this.disponible = true;
    }

    public String getId() { return id; }
    public String getTipo() { return tipo; }
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public String getDireccion() { return direccion; }
    public String getInformacionAdicional() { return informacionAdicional; }
    public String getHorario() { return horario; }
    public int getIcono() { return icono; }
    public int getColor() { return color; }
    public boolean isDisponible() { return disponible; }

    public void setDisponible(boolean disponible) { this.disponible = disponible; }
    public void setHorario(String horario) { this.horario = horario; }
    public void setInformacionAdicional(String informacionAdicional) {
        this.informacionAdicional = informacionAdicional;
        this.horario = informacionAdicional;
    }
}