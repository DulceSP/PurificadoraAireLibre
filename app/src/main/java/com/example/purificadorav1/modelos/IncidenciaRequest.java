package com.example.purificadorav1.modelos;

public class IncidenciaRequest {
    private int idPedido;
    private int idEmpleado;
    private String tipoIncidencia;
    private String descripcion;
    private String fechaHora;

    public IncidenciaRequest() {}

    public IncidenciaRequest(int idPedido, int idEmpleado, String tipoIncidencia, String descripcion, String fechaHora) {
        this.idPedido = idPedido;
        this.idEmpleado = idEmpleado;
        this.tipoIncidencia = tipoIncidencia;
        this.descripcion = descripcion;
        this.fechaHora = fechaHora;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public int getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(int idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public String getTipoIncidencia() {
        return tipoIncidencia;
    }

    public void setTipoIncidencia(String tipoIncidencia) {
        this.tipoIncidencia = tipoIncidencia;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(String fechaHora) {
        this.fechaHora = fechaHora;
    }

    @Override
    public String toString() {
        return "IncidenciaRequest{" +
                "idPedido=" + idPedido +
                ", idEmpleado=" + idEmpleado +
                ", tipoIncidencia='" + tipoIncidencia + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", fechaHora='" + fechaHora + '\'' +
                '}';
    }
}