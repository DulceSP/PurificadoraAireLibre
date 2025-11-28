package com.example.purificadorav1.modelos;

public class ActualizarClienteRequest {
    private String nombreCom;
    private String telefono;
    private String direccion;

    public ActualizarClienteRequest() {
    }

    public ActualizarClienteRequest(String direccion) {
        this.direccion = direccion;
    }

    public ActualizarClienteRequest(String nombreCom, String telefono, String direccion) {
        this.nombreCom = nombreCom;
        this.telefono = telefono;
        this.direccion = direccion;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getNombreCom() {
        return nombreCom;
    }

    public void setNombreCom(String nombreCom) {
        this.nombreCom = nombreCom;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
}