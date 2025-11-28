package com.example.purificadorav1;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import com.example.purificadorav1.api.ApiServicio;
import com.example.purificadorav1.api.RetrofitCliente;
import com.example.purificadorav1.modelos.UsuarioResponse;
import com.example.purificadorav1.modelos.UsuarioUpdate;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
public class ConfiguracionPassword extends Fragment {

    private EditText etCurrentPassword, etNewPassword, etConfirmPassword;
    private Button btnUpdatePassword;
    private ProgressBar progressBar;
    private SharedPreferences sharedPreferences;

    public ConfiguracionPassword() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_configuracion_password, container, false);

        sharedPreferences = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);

        initViews(view);

        setupListeners();

        return view;
    }

    private void initViews(View view) {
        etCurrentPassword = view.findViewById(R.id.etCurrentPassword);
        etNewPassword = view.findViewById(R.id.etNewPassword);
        etConfirmPassword = view.findViewById(R.id.etConfirmPassword);
        btnUpdatePassword = view.findViewById(R.id.btnUpdatePassword);
        progressBar = view.findViewById(R.id.progressBar);
    }

    private void setupListeners() {
        btnUpdatePassword.setOnClickListener(v -> validateAndUpdatePassword());
    }

    private void validateAndUpdatePassword() {
        String currentPassword = etCurrentPassword.getText().toString().trim();
        String newPassword = etNewPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (currentPassword.isEmpty()) {
            etCurrentPassword.setError("Ingrese su contraseña actual");
            etCurrentPassword.requestFocus();
            return;
        }

        if (newPassword.isEmpty()) {
            etNewPassword.setError("Ingrese la nueva contraseña");
            etNewPassword.requestFocus();
            return;
        }

        if (newPassword.length() < 6) {
            etNewPassword.setError("La contraseña debe tener al menos 6 caracteres");
            etNewPassword.requestFocus();
            return;
        }

        if (confirmPassword.isEmpty()) {
            etConfirmPassword.setError("Confirme la nueva contraseña");
            etConfirmPassword.requestFocus();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            etConfirmPassword.setError("Las contraseñas no coinciden");
            etConfirmPassword.requestFocus();
            return;
        }

        cambiarContraseña();
    }

    private void cambiarContraseña() {
        String nuevaContraseña = etNewPassword.getText().toString().trim();

        int userId = sharedPreferences.getInt("userId", -1);

        if (userId == -1) {
            Toast.makeText(requireContext(), "Error: Usuario no identificado", Toast.LENGTH_LONG).show();
            return;
        }

        btnUpdatePassword.setEnabled(false);
        btnUpdatePassword.setText("Guardando...");
        progressBar.setVisibility(View.VISIBLE);

        UsuarioUpdate usuarioUpdate = new UsuarioUpdate(nuevaContraseña);
        usuarioUpdate.setPassword(nuevaContraseña);

        ApiServicio apiServicio = RetrofitCliente.obtener().create(ApiServicio.class);
        Call<UsuarioResponse> call = apiServicio.actualizarUsuario(userId, usuarioUpdate);

        call.enqueue(new Callback<UsuarioResponse>() {
            @Override
            public void onResponse(Call<UsuarioResponse> call, Response<UsuarioResponse> response) {

                btnUpdatePassword.setEnabled(true);
                btnUpdatePassword.setText("Actualizar Contraseña");
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    UsuarioResponse usuarioResponse = response.body();
                    Toast.makeText(requireContext(), "Contraseña actualizada exitosamente", Toast.LENGTH_SHORT).show();
                    clearFields();
                } else {
                    String errorMsg = "Error del servidor: " + response.code();
                    if (response.errorBody() != null) {
                        try {
                            String errorBody = response.errorBody().string();
                            try {
                                JSONObject errorJson = new JSONObject(errorBody);
                                errorMsg = errorJson.optString("detail",
                                        errorJson.optString("message", "Error al actualizar la contraseña"));
                            } catch (JSONException e) {
                                errorMsg = "Error: " + errorBody;
                            }
                        } catch (IOException e) {
                            errorMsg = "Error al leer la respuesta del servidor";
                        }
                    }
                    Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<UsuarioResponse> call, Throwable t) {
                btnUpdatePassword.setEnabled(true);
                btnUpdatePassword.setText("Actualizar Contraseña");
                progressBar.setVisibility(View.GONE);

                Toast.makeText(requireContext(), "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void clearFields() {
        etCurrentPassword.setText("");
        etNewPassword.setText("");
        etConfirmPassword.setText("");
    }
}