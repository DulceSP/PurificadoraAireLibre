package com.example.purificadorav1.modelos;


public class Incidencia {
    private int id;
    private int idPedido;
    private int idEmpleado;
    private String tipoIncidencia;
    private String descripcion;
    private String fechaHora;
    private String createdAt;
    private String updatedAt;

    public Incidencia() {}

    public Incidencia(int idPedido, int idEmpleado, String tipoIncidencia, String descripcion, String fechaHora) {
        this.idPedido = idPedido;
        this.idEmpleado = idEmpleado;
        this.tipoIncidencia = tipoIncidencia;
        this.descripcion = descripcion;
        this.fechaHora = fechaHora;
    }

    public Incidencia(int id, int idPedido, int idEmpleado, String tipoIncidencia, String descripcion, String fechaHora, String createdAt, String updatedAt) {
        this.id = id;
        this.idPedido = idPedido;
        this.idEmpleado = idEmpleado;
        this.tipoIncidencia = tipoIncidencia;
        this.descripcion = descripcion;
        this.fechaHora = fechaHora;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdPedido() { return idPedido; }
    public void setIdPedido(int idPedido) { this.idPedido = idPedido; }

    public int getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(int idEmpleado) { this.idEmpleado = idEmpleado; }

    public String getTipoIncidencia() { return tipoIncidencia; }
    public void setTipoIncidencia(String tipoIncidencia) { this.tipoIncidencia = tipoIncidencia; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getFechaHora() { return fechaHora; }
    public void setFechaHora(String fechaHora) { this.fechaHora = fechaHora; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "Incidencia{" +
                "id=" + id +
                ", idPedido=" + idPedido +
                ", idEmpleado=" + idEmpleado +
                ", tipoIncidencia='" + tipoIncidencia + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", fechaHora='" + fechaHora + '\'' +
                ", createdAt='" + createdAt + '\'' +
                ", updatedAt='" + updatedAt + '\'' +
                '}';
    }
}