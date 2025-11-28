package com.example.purificadorav1;

import androidx.fragment.app.Fragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.Navigation;
import com.example.purificadorav1.api.ApiServicio;
import com.example.purificadorav1.modelos.RegistroRequest;
import com.example.purificadorav1.modelos.RegistroResponse;
import com.example.purificadorav1.utils.Sesion;
import com.example.purificadorav1.api.RetrofitCliente;
import com.google.android.material.textfield.TextInputEditText;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;


public class Register extends Fragment {

    private TextInputEditText edtUser, edtPassword, edtPasswordConfirm;
    private Button btnRegistrar, btnCancelar;
    private ApiServicio apiServicio;
    private Sesion sessionManager;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_registro, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupRetrofit();
        setupSessionManager();
        setupClickListeners();
    }

    private void initViews(View view) {
        edtUser = view.findViewById(R.id.edtUser);
        edtPassword = view.findViewById(R.id.edtPassword);
        edtPasswordConfirm = view.findViewById(R.id.edtPasswordConfirm);
        btnRegistrar = view.findViewById(R.id.btnRegistrar);
        btnCancelar = view.findViewById(R.id.btnCancelar);
    }

    private void setupRetrofit() {
        Retrofit retrofit = RetrofitCliente.obtener();
        apiServicio = retrofit.create(ApiServicio.class);
    }

    private void setupSessionManager() {
        sessionManager = new Sesion(requireContext());
    }

    private void setupClickListeners() {
        btnRegistrar.setOnClickListener(v -> registerUser());
        btnCancelar.setOnClickListener(v -> cancelRegistration());
    }

    private void registerUser() {
        String user = edtUser.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        String passwordConfirm = edtPasswordConfirm.getText().toString().trim();

        if (!password.equals(passwordConfirm)) {
            Toast.makeText(requireContext(), "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
            return;
        }

        RegistroRequest registroRequest = new RegistroRequest(user, password, "cliente");

        Call<RegistroResponse> call = apiServicio.registrarUsuario(registroRequest);
        call.enqueue(new Callback<RegistroResponse>() {
            @Override
            public void onResponse(Call<RegistroResponse> call, Response<RegistroResponse> response) {
                btnRegistrar.setEnabled(true);
                btnRegistrar.setText("Registrar");

                if (response.isSuccessful() && response.body() != null) {
                    RegistroResponse registroResponse = response.body();

                    if (registroResponse.isSuccess()) {
                        Toast.makeText(requireContext(), "Registro exitoso", Toast.LENGTH_SHORT).show();
                        Navigation.findNavController(requireView()).popBackStack();
                    } else {
                        Toast.makeText(requireContext(), registroResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(requireContext(), "Error en el registro", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RegistroResponse> call, Throwable t) {
                btnRegistrar.setEnabled(true);
                btnRegistrar.setText("Registrar");
                Toast.makeText(requireContext(), "Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cancelRegistration() {
        Navigation.findNavController(requireView()).popBackStack();
    }

    @Override
    public void onResume() {
        super.onResume();
        hideBottomNavigation();
    }

    @Override
    public void onPause() {
        super.onPause();
        showBottomNavigation();
    }

    private void hideBottomNavigation() {
        if (getActivity() != null) {
            View bottomNav = getActivity().findViewById(R.id.bottom_navigation);
            if (bottomNav != null) {
                bottomNav.setVisibility(View.GONE);
            }
        }
    }

    private void showBottomNavigation() {
        if (getActivity() != null) {
            View bottomNav = getActivity().findViewById(R.id.bottom_navigation);
            if (bottomNav != null) {
                bottomNav.setVisibility(View.VISIBLE);
            }
        }
    }
}