package com.example.purificadorav1;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.purificadorav1.utils.Sesion;
public class InicioRepartidor extends Fragment {

    private Sesion sessionManager;
    private TextView tvBienvenida;
    private View btnNewPedidos, btnHistorial;

    public InicioRepartidor() {
        super(R.layout.fragment_inicio_repartidor);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_inicio_repartidor, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new Sesion(requireContext());
        tvBienvenida = view.findViewById(R.id.tvBienvenida);
        btnNewPedidos = view.findViewById(R.id.btnNewPedidos);
        btnHistorial = view.findViewById(R.id.btnHistorial);
        btnNewPedidos.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_InicioRepartidor_to_PedidosNewRepartidor));
        btnHistorial.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_InicioRepartidor_to_HistorialEmpleado));


    }
}
