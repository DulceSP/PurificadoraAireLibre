package com.example.purificadorav1.modelos;

public class ClienteUpdate {
    private String direccion;
    private String telefono;
    private String nombreCom;

    public ClienteUpdate(String direccion, String telefono, String nombreCom) {
        this.direccion = direccion;
        this.telefono = telefono;
        this.nombreCom = nombreCom;
    }

}