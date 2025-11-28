package com.example.purificadorav1.modelos;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.purificadorav1.R;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
public class PedidoAdapter extends RecyclerView.Adapter<PedidoAdapter.PedidoViewHolder> {

    private List<Pedido> listaPedidos;
    private Context context;

    public PedidoAdapter(List<Pedido> listaPedidos, Context context) {
        this.listaPedidos = listaPedidos;
        this.context = context;
    }

    @NonNull
    @Override
    public PedidoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_historial, parent, false);
        return new PedidoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PedidoViewHolder holder, int position) {
        Pedido pedido = listaPedidos.get(position);
        holder.bind(pedido);
    }

    @Override
    public int getItemCount() {
        return listaPedidos.size();
    }

    public void actualizarLista(List<Pedido> nuevaLista) {
        this.listaPedidos = nuevaLista;
        notifyDataSetChanged();
    }

    public class PedidoViewHolder extends RecyclerView.ViewHolder {

        private TextView textPedidoId, textDetalles, textTipoEntrega, textFechaEntrega, textIncidentes;
        private ImageView iconoTipoEntrega;

        public PedidoViewHolder(@NonNull View itemView) {
            super(itemView);

            textPedidoId = itemView.findViewById(R.id.text_pedido_id);
            textDetalles = itemView.findViewById(R.id.text_detalles);
            textTipoEntrega = itemView.findViewById(R.id.text_tipo_entrega);
            textFechaEntrega = itemView.findViewById(R.id.text_fecha_entrega);
            textIncidentes = itemView.findViewById(R.id.text_incidentes);
            iconoTipoEntrega = itemView.findViewById(R.id.icono);
        }

        public void bind(Pedido pedido) {
            textPedidoId.setText("Pedido: #" + pedido.getId());
            textDetalles.setText("Tamaño: " + pedido.getTamañoGarrafon() + " - Llave: " + pedido.getLlave());
            String tipoEntrega = obtenerTipoEntrega(pedido.getFormaEntrega());
            textTipoEntrega.setText("Entrega: " + tipoEntrega +
                    (pedido.getDireccionEntrega() != null ? " - " + pedido.getDireccionEntrega() : ""));

            if (iconoTipoEntrega != null) {
                if ("domicilio".equalsIgnoreCase(pedido.getFormaEntrega())) {
                    iconoTipoEntrega.setImageResource(R.drawable.ic_deliveryf);
                } else if ("recoger_en_tienda".equalsIgnoreCase(pedido.getFormaEntrega()) ||
                        "recoger".equalsIgnoreCase(pedido.getFormaEntrega())) {
                    iconoTipoEntrega.setImageResource(R.drawable.ic_storef);
                } else {
                    iconoTipoEntrega.setImageResource(R.drawable.ic_check_circle);
                }
            }

            textFechaEntrega.setText(formatearFecha(pedido.getFechaHoraEntrega()));
            String notas = pedido.getNotas() != null ? pedido.getNotas() : "Sin incidentes";
            textIncidentes.setText("Notas: " + notas);
            cambiarColorEstado(pedido.getEstado());
        }

        private String obtenerTipoEntrega(String formaEntrega) {
            if (formaEntrega != null) {
                switch (formaEntrega.toLowerCase()) {
                    case "domicilio":
                        return "Entrega a Domicilio";
                    case "recoger_en_tienda":
                    case "recoger":
                        return "Recoger en Tienda";
                    default:
                        return formaEntrega;
                }
            }
            return "No especificado";
        }

        private String formatearFecha(String fechaOriginal) {
            if (fechaOriginal == null || fechaOriginal.isEmpty()) {
                return "Fecha no disponible";
            }

            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault());

                Date date = inputFormat.parse(fechaOriginal);
                return outputFormat.format(date);
            } catch (Exception e) {
                return fechaOriginal;
            }
        }

        private void cambiarColorEstado(String estado) {
            int color;
            switch (estado.toLowerCase()) {
                case "pendiente":
                    color = ContextCompat.getColor(context, android.R.color.holo_orange_dark);
                    break;
                case "proceso":
                case "en_proceso":
                    color = ContextCompat.getColor(context, android.R.color.holo_blue_dark);
                    break;
                case "completado":
                    color = ContextCompat.getColor(context, android.R.color.holo_green_dark);
                    break;
                case "cancelado":
                    color = ContextCompat.getColor(context, android.R.color.holo_red_dark);
                    break;
                default:
                    color = ContextCompat.getColor(context, android.R.color.darker_gray);
            }
            textIncidentes.setTextColor(color);
        }
    }
}