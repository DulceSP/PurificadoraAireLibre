package com.example.purificadorav1.modelos;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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
public class PedidosLocalAdapter extends RecyclerView.Adapter<PedidosLocalAdapter.PedidoViewHolder> {

    private List<Pedido> pedidosList;
    private OnProcesarPedidoClickListener listener;

    public interface OnProcesarPedidoClickListener {
        void onProcesarPedidoClick(Pedido pedido);
    }

    public PedidosLocalAdapter(List<Pedido> pedidosList, OnProcesarPedidoClickListener listener) {
        this.pedidosList = pedidosList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PedidoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pedido_local, parent, false);
        return new PedidoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PedidoViewHolder holder, int position) {
        Pedido pedido = pedidosList.get(position);
        holder.bind(pedido);
    }

    @Override
    public int getItemCount() {
        return pedidosList.size();
    }

    public void actualizarLista(List<Pedido> nuevosPedidos) {
        this.pedidosList.clear();
        this.pedidosList.addAll(nuevosPedidos);
        notifyDataSetChanged();

    }

    public class PedidoViewHolder extends RecyclerView.ViewHolder {
        private TextView textPedidoId, textCliente, textTamaño, textDetalles,
                textTipoEntrega, textFechaEntrega, textIncidentes;
        private ImageView iconoTipoEntrega;
        private Button btnProcesar;

        public PedidoViewHolder(@NonNull View itemView) {
            super(itemView);
            textPedidoId = itemView.findViewById(R.id.text_pedido_id);
            textCliente = itemView.findViewById(R.id.textViewCliente);
            textTamaño = itemView.findViewById(R.id.textViewTamaño);
            textDetalles = itemView.findViewById(R.id.text_detalles);
            textTipoEntrega = itemView.findViewById(R.id.text_tipo_entrega);
            textFechaEntrega = itemView.findViewById(R.id.text_fecha_entrega);
            textIncidentes = itemView.findViewById(R.id.text_incidentes);
            iconoTipoEntrega = itemView.findViewById(R.id.icono);
            btnProcesar = itemView.findViewById(R.id.btn_ver);

            btnProcesar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onProcesarPedidoClick(pedidosList.get(getAdapterPosition()));
                }
            });
        }

        public void bind(Pedido pedido) {
            textPedidoId.setText("Pedido: #" + pedido.getId());

            textCliente.setText("Cliente: " + pedido.getIdCliente());

            String tipoEntrega = obtenerTipoEntrega(pedido.getFormaEntrega());
            textTipoEntrega.setText(tipoEntrega);
            iconoTipoEntrega.setImageResource(R.drawable.ic_storef);
            String detalles = "Cantidad: " + pedido.getCantidad() +
                    "\nTamaño: " + obtenerTamaño(pedido.getTamañoGarrafon());
            textDetalles.setText(detalles);
            textTamaño.setText("Tamaño: " + obtenerTamaño(pedido.getTamañoGarrafon()));
            String fechaFormateada = formatearFechaParaMostrar(pedido.getFechaHoraEntrega());
            textFechaEntrega.setText(fechaFormateada);
            String incidentes = obtenerIncidentes(pedido.getNotas());
            textIncidentes.setText(incidentes);
            textIncidentes.setTextColor(ContextCompat.getColor(itemView.getContext(), android.R.color.holo_blue_dark));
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

        private String obtenerTamaño(String tamaño) {
            if (tamaño != null) {
                if (tamaño.toUpperCase().endsWith("L")) {
                    return tamaño.toUpperCase();
                } else {
                    return tamaño + "L";
                }
            }
            return "No especificado";
        }

        private String formatearFechaParaMostrar(String fechaOriginal) {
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

        private String obtenerIncidentes(String notas) {
            if (notas == null || notas.isEmpty() || notas.trim().equalsIgnoreCase("sin incidentes")) {
                return "Sin incidentes";
            }
            return notas;
        }
    }
}