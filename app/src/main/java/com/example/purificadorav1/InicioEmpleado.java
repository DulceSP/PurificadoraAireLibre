package com.example.purificadorav1;

import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.app.AlertDialog;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.purificadorav1.utils.Sesion;

public class InicioEmpleado extends Fragment {

    private Sesion sessionManager;
    private TextView tvBienvenida;
    private View btnNewPedidos, btnHistorial, btnPedidosLocal;

    public InicioEmpleado() {
        super(R.layout.fragment_inicio_empleado);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_inicio_empleado, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sessionManager = new Sesion(requireContext());
        tvBienvenida = view.findViewById(R.id.tvBienvenida);
        btnNewPedidos = view.findViewById(R.id.btnNewPedidos);
        btnHistorial = view.findViewById(R.id.btnHistorial);
        btnPedidosLocal = view.findViewById(R.id.btnPedidosLocal);
        btnNewPedidos.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_InicioEmpleado_to_PedidosNewEmpleado));
        btnHistorial.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_InicioEmpleado_to_HistorialEmpleado));
        btnPedidosLocal.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_InicioEmpleado_to_PedidosLocalEmpleado));
    }
}
