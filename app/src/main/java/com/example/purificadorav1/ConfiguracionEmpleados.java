package com.example.purificadorav1;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.example.purificadorav1.api.ApiServicio;
import com.example.purificadorav1.api.RetrofitCliente;
import com.example.purificadorav1.modelos.Usuario;
import com.example.purificadorav1.modelos.UsuarioResponse;
import com.example.purificadorav1.modelos.UsuarioUpdate;
import com.example.purificadorav1.utils.Sesion;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ConfiguracionEmpleados extends Fragment {

    private TextInputEditText passwordActual, newPassword, confirmPassword;
    private Switch switchNotifications;
    private Button btnLogout, btnGuardarCambios, btnCancelarCambios;
    private Sesion sessionManager;
    private Usuario usuarioActual;

    public ConfiguracionEmpleados() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_configuracion_empleados, container, false);

        initViews(view);
        sessionManager = new Sesion(requireContext());
        usuarioActual = sessionManager.getCurrentUser();

        return view;
    }

    private void initViews(View view) {
        passwordActual = view.findViewById(R.id.passwordActual);
        newPassword = view.findViewById(R.id.newPassword);
        confirmPassword = view.findViewById(R.id.confirmPassword);
        switchNotifications = view.findViewById(R.id.switchNotifications);
        btnLogout = view.findViewById(R.id.btnLogout);
        btnGuardarCambios = view.findViewById(R.id.btnGuardarCambios);
        btnCancelarCambios = view.findViewById(R.id.btnCancelarCambios);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupClickListeners();
        loadNotificationPreference();
    }

    private void setupClickListeners() {
        btnGuardarCambios.setOnClickListener(v -> cambiarContraseña());
        btnCancelarCambios.setOnClickListener(v -> limpiarCampos());
        btnLogout.setOnClickListener(v -> showLogoutConfirmationDialog());

        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveNotificationPreference(isChecked);
        });
    }

    private void cambiarContraseña() {
        String contraseñaActual = passwordActual.getText().toString().trim();
        String nuevaContraseña = newPassword.getText().toString().trim();
        String confirmarContraseña = confirmPassword.getText().toString().trim();

        btnGuardarCambios.setEnabled(false);
        btnGuardarCambios.setText("Guardando...");

        UsuarioUpdate usuarioUpdate = new UsuarioUpdate(nuevaContraseña);
        ApiServicio apiServicio = RetrofitCliente.obtener().create(ApiServicio.class);
        Call<UsuarioResponse> call = apiServicio.actualizarUsuario(usuarioActual.getId(), usuarioUpdate);

        call.enqueue(new Callback<UsuarioResponse>() {
            @Override
            public void onResponse(Call<UsuarioResponse> call, Response<UsuarioResponse> response) {
                btnGuardarCambios.setEnabled(true);
                btnGuardarCambios.setText("Guardar");

                if (response.isSuccessful() && response.body() != null) {
                    UsuarioResponse usuarioResponse = response.body();
                    Toast.makeText(requireContext(), "Contraseña actualizada exitosamente", Toast.LENGTH_SHORT).show();
                    limpiarCampos();
                } else {
                    String errorMsg = "Error del servidor: " + response.code();
                    if (response.errorBody() != null) {
                        try {
                            String errorBody = response.errorBody().string();
                            errorMsg += " - " + errorBody;
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                    Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<UsuarioResponse> call, Throwable t) {
                btnGuardarCambios.setEnabled(true);
                btnGuardarCambios.setText("Guardar");
                Toast.makeText(requireContext(), "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }


    private void limpiarCampos() {
        passwordActual.setText("");
        newPassword.setText("");
        confirmPassword.setText("");
        passwordActual.clearFocus();
        newPassword.clearFocus();
        confirmPassword.clearFocus();
    }

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Cerrar Sesión")
                .setMessage("¿Estás seguro de que quieres cerrar sesión?")
                .setPositiveButton("Sí", (dialog, which) -> logout())
                .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void logout() {
        sessionManager.logout();
        Toast.makeText(requireContext(), "Sesión cerrada", Toast.LENGTH_SHORT).show();
        Navigation.findNavController(requireView()).navigate(R.id.Login);
        Navigation.findNavController(requireView()).popBackStack(R.id.Login, false);
    }

    private void saveNotificationPreference(boolean isEnabled) {
        SharedPreferences sharedPref = requireActivity().getSharedPreferences("app_settings", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.putBoolean("notifications_enabled", isEnabled);
        editor.apply();

        String message = isEnabled ? "Notificaciones activadas" : "Notificaciones desactivadas";
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }

    private void loadNotificationPreference() {
        SharedPreferences sharedPref = requireActivity().getSharedPreferences("app_settings", Context.MODE_PRIVATE);
        boolean notificationsEnabled = sharedPref.getBoolean("notifications_enabled", true);
        switchNotifications.setChecked(notificationsEnabled);
    }
}