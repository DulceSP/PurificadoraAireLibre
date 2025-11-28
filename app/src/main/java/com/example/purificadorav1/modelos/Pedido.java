package com.example.purificadorav1.modelos;

public class Pedido {
    private int id;
    private int idCliente;
    private String tamañoGarrafon;
    private String llave;
    private int cantidad;
    private String formaEntrega;
    private String direccionEntrega;
    private String fechaHoraEntrega;
    private String notas;
    private String estado;


    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public String getDireccionEntrega() {
        return direccionEntrega;
    }

    public void setDireccionEntrega(String direccionEntrega) {
        this.direccionEntrega = direccionEntrega;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getFechaHoraEntrega() {
        return fechaHoraEntrega;
    }

    public void setFechaHoraEntrega(String fechaHoraEntrega) {
        this.fechaHoraEntrega = fechaHoraEntrega;
    }

    public String getFormaEntrega() {
        return formaEntrega;
    }

    public void setFormaEntrega(String formaEntrega) {
        this.formaEntrega = formaEntrega;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getLlave() {
        return llave;
    }

    public void setLlave(String llave) {
        this.llave = llave;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    public String getTamañoGarrafon() {
        return tamañoGarrafon;
    }

    public void setTamañoGarrafon(String tamañoGarrafon) {
        this.tamañoGarrafon = tamañoGarrafon;
    }

    // En tu clase Pedido.java
    @Override
    public String toString() {
        return "Pedido{" +
                "id=" + id +
                ", idCliente=" + idCliente +
                ", estado='" + estado + '\'' +
                ", tamañoGarrafon='" + tamañoGarrafon + '\'' +
                ", cantidad=" + cantidad +
                ", formaEntrega='" + formaEntrega + '\'' +
                '}';
    }
}
