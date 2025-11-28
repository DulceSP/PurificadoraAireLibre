package com.example.purificadorav1.modelos;

public class ActualizarClienteResponse {
    private boolean success;
    private String message;
    private Cliente cliente;

    public ActualizarClienteResponse() {
    }

    public ActualizarClienteResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public ActualizarClienteResponse(boolean success, String message, Cliente cliente) {
        this.success = success;
        this.message = message;
        this.cliente = cliente;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    @Override
    public String toString() {
        return "ActualizarClienteResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", cliente=" + cliente +
                '}';
    }
}