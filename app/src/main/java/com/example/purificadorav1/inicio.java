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
import com.example.purificadorav1.modelos.Cliente;
import com.example.purificadorav1.modelos.Usuario;
import com.example.purificadorav1.utils.Sesion;

public class inicio extends Fragment {

    private Sesion sessionManager;
    private TextView tvBienvenida;
    private View botonConfiguracion;
    private View rootView;

    public inicio() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_inicio, container, false);

        rootView = view;
        sessionManager = new Sesion(requireContext());
        tvBienvenida = view.findViewById(R.id.tvBienvenida);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupClickListeners();
        mostrarInformacionUsuario();
        verificarPerfilCompleto();
    }

    private void setupClickListeners() {
        if (botonConfiguracion != null) {
            botonConfiguracion.setOnClickListener(v -> {
                Navigation.findNavController(v).navigate(R.id.configuracionFragment);
            });
        }
    }

    private void mostrarInformacionUsuario() {
        if (!sessionManager.isLoggedIn()) {
            tvBienvenida.setText("Bienvenido");
            return;
        }
        Usuario usuario = sessionManager.getCurrentUser();
        Cliente cliente = sessionManager.getCurrentCliente();

        if (usuario != null) {
            if (cliente != null && cliente.getNombreCom() != null && !cliente.getNombreCom().isEmpty()) {
                String bienvenida = "Bienvenido, " + cliente.getNombreCom();
                tvBienvenida.setText(bienvenida);
            } else if (cliente != null && cliente.getIdUsuario() > 0) {
                tvBienvenida.setText("Bienvenido");
            } else {
                tvBienvenida.setText("Bienvenido, " + usuario.getUser());
            }
        } else {
            tvBienvenida.setText("Bienvenido");
        }
    }

    private void verificarPerfilCompleto() {
        if (rootView != null) {
            rootView.postDelayed(() -> {
                if (sessionManager.isLoggedIn()) {
                    Cliente cliente = sessionManager.getCurrentCliente();
                    if (cliente == null) {
                        Navigation.findNavController(rootView).navigate(R.id.CompletarPerfil);
                    } else if (cliente.getNombreCom() == null || cliente.getNombreCom().isEmpty() ||
                            cliente.getTelefono() == null || cliente.getTelefono().isEmpty() ||
                            cliente.getDireccion() == null || cliente.getDireccion().isEmpty()) {

                        Navigation.findNavController(rootView).navigate(R.id.CompletarPerfil);
                    }
                }
            }, 500);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        mostrarInformacionUsuario();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        rootView = null;
    }
}