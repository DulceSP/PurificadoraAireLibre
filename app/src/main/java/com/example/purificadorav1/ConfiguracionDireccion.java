package com.example.purificadorav1;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.purificadorav1.api.ApiServicio;
import com.example.purificadorav1.api.RetrofitCliente;
import com.example.purificadorav1.modelos.ActualizarClienteRequest;
import com.example.purificadorav1.modelos.ActualizarClienteResponse;
import com.example.purificadorav1.modelos.Cliente;
import com.example.purificadorav1.utils.Sesion;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class ConfiguracionDireccion extends Fragment {

    private TextInputEditText etPastDireccion, etNewDireccion;
    private Button btnGuardarCambios, btnCancelar;
    private Sesion sessionManager;
    private ApiServicio apiService;
    private  ActualizarClienteRequest actualizarClienteRequest;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_configuracion_direccion, container, false);

        sessionManager = new Sesion(requireContext());
        Retrofit retrofit = RetrofitCliente.obtener();
        apiService = retrofit.create(ApiServicio.class);

        etPastDireccion = view.findViewById(R.id.pastDireccion);
        etNewDireccion = view.findViewById(R.id.newDireccion);
        btnGuardarCambios = view.findViewById(R.id.btnGuardarCambios);
        btnCancelar = view.findViewById(R.id.btnCancelar);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        cargarDireccionActual();
        setupClickListeners();
    }

    private void cargarDireccionActual() {
        Cliente cliente = sessionManager.getCurrentCliente();
        if (cliente != null && cliente.getDireccion() != null && !cliente.getDireccion().isEmpty()) {
            etPastDireccion.setText(cliente.getDireccion());
        } else {
            etPastDireccion.setText("No hay dirección registrada");
        }

        etNewDireccion.setText("");
    }

    private void setupClickListeners() {
        btnGuardarCambios.setOnClickListener(v -> guardarNuevaDireccion());
        btnCancelar.setOnClickListener(v -> cancelarCambios());
    }

    private void guardarNuevaDireccion() {
        String nuevaDireccion = etNewDireccion.getText().toString().trim();

        if (nuevaDireccion.isEmpty()) {
            Toast.makeText(requireContext(), "Por favor, ingresa la nueva dirección", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nuevaDireccion.equals(etPastDireccion.getText().toString().trim())) {
            Toast.makeText(requireContext(), "La nueva dirección es igual a la actual", Toast.LENGTH_SHORT).show();
            return;
        }

        btnGuardarCambios.setEnabled(false);
        btnGuardarCambios.setText("Guardando...");

        Cliente cliente = sessionManager.getCurrentCliente();
        if (cliente == null) {
            Toast.makeText(requireContext(), "Error: No se pudo obtener información del cliente", Toast.LENGTH_SHORT).show();
            btnGuardarCambios.setEnabled(true);
            btnGuardarCambios.setText("Guardar Cambios");
            return;
        }

        cliente.setDireccion(nuevaDireccion);

        actualizarDireccionEnAPI(cliente);
    }

    private void actualizarDireccionEnAPI(Cliente cliente) {
        btnGuardarCambios.setEnabled(false);
        btnGuardarCambios.setText("Guardando...");


        ActualizarClienteRequest updateRequest = new ActualizarClienteRequest(
                null,
                null,
                etNewDireccion.getText().toString().trim()
        );
        Call<ActualizarClienteResponse> call = apiService.actualizarCliente(cliente.getId(), updateRequest);

        call.enqueue(new Callback<ActualizarClienteResponse>() {
            @Override
            public void onResponse(Call<ActualizarClienteResponse> call, Response<ActualizarClienteResponse> response) {
                btnGuardarCambios.setEnabled(true);
                btnGuardarCambios.setText("Guardar Cambios");

                if (response.isSuccessful() && response.body() != null) {
                    ActualizarClienteResponse apiResponse = response.body();

                    if (apiResponse.isSuccess()) {
                        cliente.setDireccion(etNewDireccion.getText().toString().trim());
                        sessionManager.saveClienteData(cliente);

                        Toast.makeText(requireContext(), "Dirección actualizada exitosamente", Toast.LENGTH_SHORT).show();
                        Navigation.findNavController(requireView()).popBackStack();
                    } else {
                        Toast.makeText(requireContext(), "Error: " + apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMsg = "Error al actualizar dirección";
                    try {
                        if (response.errorBody() != null) {
                            errorMsg += ": " + response.errorBody().string();
                        }
                    } catch (Exception e) {
                        errorMsg += ": " + response.message();
                    }
                    Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ActualizarClienteResponse> call, Throwable t) {
                btnGuardarCambios.setEnabled(true);
                btnGuardarCambios.setText("Guardar Cambios");
                Toast.makeText(requireContext(), "Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cancelarCambios() {
        Navigation.findNavController(requireView()).popBackStack();
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarDireccionActual();
    }
}