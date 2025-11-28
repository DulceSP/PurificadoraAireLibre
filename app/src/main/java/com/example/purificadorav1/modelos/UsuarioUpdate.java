package com.example.purificadorav1.modelos;

public class UsuarioUpdate {
    private String password;

    public UsuarioUpdate(String password) {
        this.password = password;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}