package com.example.purificadorav1.modelos;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.purificadorav1.R;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class OpcionEntregaAdapter extends RecyclerView.Adapter<OpcionEntregaAdapter.ViewHolder> {

    private List<OpcionEntrega> opciones;
    private OnOpcionClickListener listener;
    private int selectedPosition = -1;

    public interface OnOpcionClickListener {
        void onOpcionClick(OpcionEntrega opcion);
    }

    public OpcionEntregaAdapter(List<OpcionEntrega> opciones, OnOpcionClickListener listener) {
        this.opciones = opciones;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_opcion_entrega, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OpcionEntrega opcion = opciones.get(position);
        holder.bind(opcion, position == selectedPosition);
    }

    @Override
    public int getItemCount() {
        return opciones.size();
    }

    public void setSelectedPosition(int position) {
        int oldPosition = selectedPosition;
        selectedPosition = position;
        if (oldPosition != -1) notifyItemChanged(oldPosition);
        if (position != -1) notifyItemChanged(position);
    }

    public OpcionEntrega getSelectedOpcion() {
        if (selectedPosition != -1 && selectedPosition < opciones.size()) {
            return opciones.get(selectedPosition);
        }
        return null;
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private MaterialCardView cardView;
        private ImageView icon, iconCheck;
        private TextView titulo, descripcion, direccion, horario;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardOpcion);
            icon = itemView.findViewById(R.id.iconOpcion);
            iconCheck = itemView.findViewById(R.id.iconCheck);
            titulo = itemView.findViewById(R.id.txtTitulo);
            descripcion = itemView.findViewById(R.id.txtDescripcion);
            direccion = itemView.findViewById(R.id.txtDireccion);
            horario = itemView.findViewById(R.id.txtHorario);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    OpcionEntrega opcion = opciones.get(position);
                    if (!opcion.isDisponible()) {
                        return;
                    }

                    setSelectedPosition(position);
                    listener.onOpcionClick(opcion);
                }
            });
        }

        public void bind(OpcionEntrega opcion, boolean isSelected) {
            icon.setImageResource(opcion.getIcono());

            titulo.setText(opcion.getTitulo());
            descripcion.setText(opcion.getDescripcion());
            direccion.setText(opcion.getDireccion());

            if (opcion.getInformacionAdicional() != null) {
                horario.setText(opcion.getInformacionAdicional());
            } else if (opcion.getHorario() != null) {
                horario.setText(opcion.getHorario());
            } else {
                horario.setText("");
            }
            if (!opcion.isDisponible()) {
                cardView.setAlpha(0.6f);
                cardView.setEnabled(false);
                titulo.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.gray));
                descripcion.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.gray));
                direccion.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.gray));
                horario.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.gray));
                if (isSelected) {
                    cardView.setCardBackgroundColor(ContextCompat.getColor(itemView.getContext(), android.R.color.white));
                    cardView.setStrokeWidth(2);
                    iconCheck.setVisibility(View.GONE);
                }
            } else {
                cardView.setAlpha(1.0f);
                cardView.setEnabled(true);
                titulo.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.black));
                descripcion.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.text));
                direccion.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.text));
                horario.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.text));
            }
            if (isSelected && opcion.isDisponible()) {
                cardView.setCardBackgroundColor(ContextCompat.getColor(itemView.getContext(), R.color.barras));
                cardView.setStrokeWidth(4);
                iconCheck.setVisibility(View.VISIBLE);
                titulo.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.white));
                descripcion.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.white));
                direccion.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.white));
                horario.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.white));
            } else if (opcion.isDisponible()) {
                cardView.setCardBackgroundColor(ContextCompat.getColor(itemView.getContext(), android.R.color.white));
                cardView.setStrokeWidth(2);
                iconCheck.setVisibility(View.GONE);
                titulo.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.black));
                descripcion.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.text));
                direccion.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.text));
                horario.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.text));
            }
        }
    }
}