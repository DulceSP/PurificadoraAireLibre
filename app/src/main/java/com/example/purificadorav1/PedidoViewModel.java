package com.example.purificadorav1;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.purificadorav1.modelos.Pedido;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PedidoViewModel extends ViewModel {
    private MutableLiveData<String> tamañoGarrafon = new MutableLiveData<>();
    private MutableLiveData<String> llave = new MutableLiveData<>();
    private MutableLiveData<Integer> cantidad = new MutableLiveData<>();
    private MutableLiveData<String> notas = new MutableLiveData<>();
    private MutableLiveData<String> formaEntrega = new MutableLiveData<>();
    private MutableLiveData<String> direccionEntrega = new MutableLiveData<>();
    private MutableLiveData<String> fechaHoraEntrega = new MutableLiveData<>();
    public String getTamañoGarrafon() { return tamañoGarrafon.getValue(); }
    public void setTamañoGarrafon(String tamaño) { this.tamañoGarrafon.setValue(tamaño); }

    public String getLlave() { return llave.getValue(); }
    public void setLlave(String llave) { this.llave.setValue(llave); }

    public Integer getCantidad() { return cantidad.getValue(); }
    public void setCantidad(Integer cantidad) { this.cantidad.setValue(cantidad); }

    public String getNotas() { return notas.getValue(); }
    public void setNotas(String notas) { this.notas.setValue(notas); }

    public String getFormaEntrega() { return formaEntrega.getValue(); }
    public void setFormaEntrega(String formaEntrega) { this.formaEntrega.setValue(formaEntrega); }

    public String getDireccionEntrega() { return direccionEntrega.getValue(); }
    public void setDireccionEntrega(String direccionEntrega) { this.direccionEntrega.setValue(direccionEntrega); }

    public String getFechaHoraEntrega() { return fechaHoraEntrega.getValue(); }
    public void setFechaHoraEntrega(String fechaHoraEntrega) { this.fechaHoraEntrega.setValue(fechaHoraEntrega); }

    public Pedido construirPedido(int idCliente) {
        Pedido pedido = new Pedido();


        pedido.setIdCliente(idCliente);

        pedido.setTamañoGarrafon(getTamañoGarrafon() != null ? getTamañoGarrafon() : "20L");

        String llaveValue = getLlave();
        if (llaveValue != null) {
            if (llaveValue.equals("SI")) {
                pedido.setLlave("SI");
            } else if (llaveValue.equals("NO")) {
                pedido.setLlave("NO");
            } else {
                pedido.setLlave("NO");
            }
        } else {
            pedido.setLlave("NO");
        }

        pedido.setCantidad(getCantidad() != null ? getCantidad() : 1);
        pedido.setNotas(getNotas());

        String formaEntregaValue = getFormaEntrega();
        if (formaEntregaValue != null) {
            if (formaEntregaValue.equals("local")) {
                pedido.setFormaEntrega("recoger_en_tienda");
            } else if (formaEntregaValue.equals("domicilio")) {
                pedido.setFormaEntrega("domicilio");
            } else {
                pedido.setFormaEntrega("recoger_en_tienda");
            }
        } else {
            pedido.setFormaEntrega("recoger_en_tienda");
        }


        pedido.setDireccionEntrega(getDireccionEntrega());

        if (getFechaHoraEntrega() != null && !getFechaHoraEntrega().isEmpty()) {
            pedido.setFechaHoraEntrega(getFechaHoraEntrega());
        } else {
            SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            Date fecha = new Date(System.currentTimeMillis() + 3600000); // +1 hora
            pedido.setFechaHoraEntrega(formato.format(fecha));
        }

        pedido.setEstado("pendiente");

        return pedido;
    }

    public void limpiarDatos() {
        tamañoGarrafon.setValue(null);
        llave.setValue(null);
        cantidad.setValue(1);
        notas.setValue(null);
        formaEntrega.setValue(null);
        direccionEntrega.setValue(null);
        fechaHoraEntrega.setValue(null);
    }
}