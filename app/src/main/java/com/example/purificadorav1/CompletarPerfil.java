package com.example.purificadorav1;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.purificadorav1.modelos.Cliente;
import com.example.purificadorav1.modelos.Usuario;
import com.example.purificadorav1.utils.Sesion;
import android.widget.Button;
import com.example.purificadorav1.api.ApiServicio;
import com.example.purificadorav1.api.RetrofitCliente;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Retrofit;


public class CompletarPerfil extends Fragment {

    private Usuario usuario;
    private TextInputEditText etNombreCom, etTelefono, etDireccion;
    private Button btnGuardar, btnCancelar;
    private Sesion sessionManager;
    private ApiServicio apiServicio;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_completar_perfil, container, false);

        sessionManager = new Sesion(requireContext());

        Retrofit retrofit = RetrofitCliente.obtener();
        apiServicio = retrofit.create(ApiServicio.class);

        etNombreCom = view.findViewById(R.id.etNombreCom);
        etTelefono = view.findViewById(R.id.etTelefono);
        etDireccion = view.findViewById(R.id.etDireccion);
        btnGuardar = view.findViewById(R.id.btnGuardar);
        btnCancelar = view.findViewById(R.id.btnCancelar);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupClickListeners();
        cargarDatosExistentes();
    }

    private void setupClickListeners() {
        btnGuardar.setOnClickListener(v -> guardarPerfil());
        btnCancelar.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.inicioCliente);
        });
    }

    private void cargarDatosExistentes() {
        Cliente cliente = sessionManager.getCurrentCliente();
        if (cliente != null) {
            if (cliente.getNombreCom() != null) etNombreCom.setText(cliente.getNombreCom());
            if (cliente.getTelefono() != null) etTelefono.setText(cliente.getTelefono());
            if (cliente.getDireccion() != null) etDireccion.setText(cliente.getDireccion());
        }
    }

    private void guardarPerfil() {
        String nombreCom = etNombreCom.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();
        String direccion = etDireccion.getText().toString().trim();

        if (nombreCom.isEmpty() || telefono.isEmpty() || direccion.isEmpty()) {
            Toast.makeText(requireContext(), "Por favor, complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        btnGuardar.setEnabled(false);
        btnGuardar.setText("Guardando...");

        if (usuario == null) {
            Toast.makeText(requireContext(), "Error: Sesión no válida", Toast.LENGTH_SHORT).show();
            return;
        }

        Cliente cliente = sessionManager.getCurrentCliente();
        if (cliente != null && cliente.getId() > 0) {
            actualizarCliente(cliente.getId(), nombreCom, telefono, direccion);
        } else {
            crearCliente(usuario.getId(), nombreCom, telefono, direccion);
        }
    }

    private void crearCliente(int idUsuario, String nombreCom, String telefono, String direccion) {

        Cliente nuevoCliente = new Cliente();
        nuevoCliente.setIdUsuario(idUsuario);
        nuevoCliente.setNombreCom(nombreCom);
        nuevoCliente.setTelefono(telefono);
        nuevoCliente.setDireccion(direccion);

        sessionManager.saveClienteData(nuevoCliente);

        Toast.makeText(requireContext(), "Perfil creado exitosamente", Toast.LENGTH_SHORT).show();
        recargarInicio();
    }

    private void actualizarCliente(int idCliente, String nombreCom, String telefono, String direccion) {
        Cliente clienteActualizado = new Cliente();
        clienteActualizado.setId(idCliente);
        clienteActualizado.setNombreCom(nombreCom);
        clienteActualizado.setTelefono(telefono);
        clienteActualizado.setDireccion(direccion);
        sessionManager.saveClienteData(clienteActualizado);

        Toast.makeText(requireContext(), "Perfil actualizado exitosamente", Toast.LENGTH_SHORT).show();
        recargarInicio();
    }

    private void recargarInicio() {
        Navigation.findNavController(requireView())
                .navigate(R.id.inicioCliente);
    }
}