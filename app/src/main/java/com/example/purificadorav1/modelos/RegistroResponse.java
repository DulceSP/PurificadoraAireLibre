package com.example.purificadorav1.modelos;

public class RegistroResponse {
    private String message;
    private int id;

    public RegistroResponse(String message, int id) {
        this.message = message;
        this.id = id;
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public boolean isSuccess() {
        return message != null && message.contains("exitosamente");
    }

    public Usuario getUsuario() {
        return new Usuario(id, "", "cliente");
    }
}