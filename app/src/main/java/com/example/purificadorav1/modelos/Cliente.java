package com.example.purificadorav1.modelos;
public class Cliente {
    private int id;
    private int idUsuario;
    private String nombreCom;
    private String telefono;
    private String direccion;

    public Cliente() {
    }

    public Cliente(int id, int idUsuario, String nombreCom, String telefono, String direccion) {
        this.id = id;
        this.idUsuario = idUsuario;
        this.nombreCom = nombreCom;
        this.telefono = telefono;
        this.direccion = direccion;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public String getNombreCom() { return nombreCom; }
    public void setNombreCom(String nombreCom) { this.nombreCom = nombreCom; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
}