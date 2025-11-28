package com.example.purificadorav1;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Switch;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.widget.Toast;


import com.example.purificadorav1.utils.Sesion;

public class Configuracion extends Fragment {

    private CardView cardPassword, cardAddress, cardPhone;
    private Switch switchNotifications;
    private Button btnLogout;
    private Sesion sessionManager;

    public Configuracion() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_configuracion, container, false);

        cardPassword = view.findViewById(R.id.cardPassword);
        cardAddress = view.findViewById(R.id.cardAddress);
        cardPhone = view.findViewById(R.id.cardPhone);
        switchNotifications = view.findViewById(R.id.switchNotifications);
        btnLogout = view.findViewById(R.id.btnLogout);
        sessionManager = new Sesion(requireContext());

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupClickListeners();
        loadNotificationPreference();
    }

    private void setupClickListeners() {
        cardPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Navigation.findNavController(v).navigate(R.id.action_configuracionFragment_to_configuracionPasswordFragment);
            }
        });

        cardAddress.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Navigation.findNavController(v).navigate(R.id.action_configuracionFragment_to_configuracionDireccionFragment);
            }
        });

        cardPhone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Navigation.findNavController(v).navigate(R.id.action_configuracionFragment_to_configuracionTelefonoFragment);
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLogoutConfirmationDialog();
            }
        });

        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveNotificationPreference(isChecked);
        });
    }

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Cerrar Sesión")
                .setMessage("¿Estás seguro de que quieres cerrar sesión?")
                .setPositiveButton("Sí", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        logout();
                    }
                })
                .setNegativeButton("Cancelar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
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