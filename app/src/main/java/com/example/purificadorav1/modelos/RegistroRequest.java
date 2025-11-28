package com.example.purificadorav1.modelos;


public class RegistroRequest {
    private String user;
    private String password;
    private String rol;

    public RegistroRequest() {
    }

    public RegistroRequest(String user, String password, String rol) {
        this.user = user;
        this.password = password;
        this.rol = rol;
    }

    public String getUser() { return user; }
    public void setUser(String user) { this.user = user; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}