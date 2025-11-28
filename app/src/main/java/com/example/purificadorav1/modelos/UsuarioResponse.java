package com.example.purificadorav1.modelos;

public class UsuarioResponse {
    private String message;
    private boolean success;
    private String detail;

    public UsuarioResponse() {}

    public UsuarioResponse(String message, boolean success) {
        this.message = message;
        this.success = success;
    }
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    @Override
    public String toString() {
        return "UsuarioResponse{" +
                "message='" + message + '\'' +
                ", success=" + success +
                ", detail='" + detail + '\'' +
                '}';
    }
}