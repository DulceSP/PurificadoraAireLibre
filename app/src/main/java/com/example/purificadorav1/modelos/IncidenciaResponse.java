package com.example.purificadorav1.modelos;


import java.util.List;

public class IncidenciaResponse {
    private boolean success;
    private String message;
    private Integer id;
    private List<Incidencia> data;

    public IncidenciaResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public IncidenciaResponse(boolean success, String message, Integer id) {
        this.success = success;
        this.message = message;
        this.id = id;
    }

    public IncidenciaResponse(boolean success, String message, List<Incidencia> data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public IncidenciaResponse() {}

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

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public List<Incidencia> getData() {
        return data;
    }

    public void setData(List<Incidencia> data) {
        this.data = data;
    }
}