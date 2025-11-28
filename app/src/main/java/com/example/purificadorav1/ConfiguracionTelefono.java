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

public class ConfiguracionTelefono extends Fragment {

    private TextInputEditText etPastTelefono, etNewTelefono;
    private Button btnGuardarCambios, btnCancelar;
    private Sesion sessionManager;
    private ApiServicio apiService;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_configuracion_telefono, container, false);

        sessionManager = new Sesion(requireContext());

        Retrofit retrofit = RetrofitCliente.obtener();
        apiService = retrofit.create(ApiServicio.class);

        etPastTelefono = view.findViewById(R.id.pastTelefono);
        etNewTelefono = view.findViewById(R.id.newTelefono);
        btnGuardarCambios = view.findViewById(R.id.btnGuardarCambios);
        btnCancelar = view.findViewById(R.id.btnCancelar);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        cargarTelefonoActual();
        setupClickListeners();
    }

    private void cargarTelefonoActual() {
        Cliente cliente = sessionManager.getCurrentCliente();
        if (cliente != null && cliente.getTelefono() != null && !cliente.getTelefono().isEmpty()) {
            etPastTelefono.setText(cliente.getTelefono());
        } else {
            etPastTelefono.setText("No hay teléfono registrado");
        }

        etNewTelefono.setText("");
    }

    private void setupClickListeners() {
        btnGuardarCambios.setOnClickListener(v -> guardarNuevoTelefono());
        btnCancelar.setOnClickListener(v -> cancelarCambios());
    }

    private void guardarNuevoTelefono() {
        String nuevoTelefono = etNewTelefono.getText().toString().trim();

        if (nuevoTelefono.isEmpty()) {
            Toast.makeText(requireContext(), "Por favor, ingresa el nuevo número de teléfono", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!esTelefonoValido(nuevoTelefono)) {
            Toast.makeText(requireContext(), "Por favor, ingresa un número de teléfono válido (mínimo 10 dígitos)", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nuevoTelefono.equals(etPastTelefono.getText().toString().trim())) {
            Toast.makeText(requireContext(), "El nuevo teléfono es igual al actual", Toast.LENGTH_SHORT).show();
            return;
        }
        Cliente cliente = sessionManager.getCurrentCliente();
        if (cliente == null) {
            Toast.makeText(requireContext(), "Error: No se pudo obtener información del cliente", Toast.LENGTH_SHORT).show();
            return;
        }

        actualizarTelefonoEnAPI(cliente);
    }

    private boolean esTelefonoValido(String telefono) {
        String telefonoLimpio = telefono.replaceAll("[^0-9]", "");

        return telefonoLimpio.length() >= 10;
    }

    private void actualizarTelefonoEnAPI(Cliente cliente) {
        btnGuardarCambios.setEnabled(false);
        btnGuardarCambios.setText("Guardando...");

        ActualizarClienteRequest updateRequest = new ActualizarClienteRequest(
                null,
                etNewTelefono.getText().toString().trim(),
                null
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
                        cliente.setTelefono(etNewTelefono.getText().toString().trim());
                        sessionManager.saveClienteData(cliente);

                        Toast.makeText(requireContext(), "Teléfono actualizado exitosamente", Toast.LENGTH_SHORT).show();
                        Navigation.findNavController(requireView()).popBackStack();
                    } else {
                        Toast.makeText(requireContext(), "Error: " + apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMsg = "Error al actualizar teléfono";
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
        cargarTelefonoActual();
    }
}