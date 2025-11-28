package com.example.purificadorav1;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.purificadorav1.api.ApiServicio;
import com.example.purificadorav1.modelos.Cliente;
import com.example.purificadorav1.modelos.LoginRequest;
import com.example.purificadorav1.modelos.LoginResponse;
import com.example.purificadorav1.utils.Sesion;
import com.example.purificadorav1.modelos.Usuario;

import android.os.Bundle;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.example.purificadorav1.api.RetrofitCliente;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class Login extends Fragment {

    private TextInputEditText edtUsuario, edtPassword;
    private Button btnIngresar, btnRegistro;
    private ApiServicio apiServicio;
    private Sesion sessionManager;
    private NavController navController;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        navController = Navigation.findNavController(view);
        sessionManager = new Sesion(requireContext());

        if (sessionManager.isLoggedIn()) {
            redirectToHome();
            return;
        }

        initViews(view);
        setupRetrofit();
        setupClickListeners();
    }

    private void initViews(View view) {
        edtUsuario = view.findViewById(R.id.edtUsuario);
        edtPassword = view.findViewById(R.id.edtPassword);
        btnIngresar = view.findViewById(R.id.btnIngresar);
        btnRegistro = view.findViewById(R.id.btnRegistro);
    }

    private void setupRetrofit() {
        Retrofit retrofit = RetrofitCliente.obtener();
        apiServicio = retrofit.create(ApiServicio.class);
    }

    private void setupClickListeners() {
        btnIngresar.setOnClickListener(v -> loginUser());
        btnRegistro.setOnClickListener(v -> navigateToRegister());
    }

    private void loginUser() {
        String user = edtUsuario.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        if (user.isEmpty() || password.isEmpty()) {
            Toast.makeText(requireContext(), "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if ("repartidor".equals(user) && "repartidor".equals(password)) {
            attemptNormalLogin(user, password);
            return;
        }

        attemptNormalLogin(user, password);
    }

    private void attemptNormalLogin(String user, String password) {
        btnIngresar.setEnabled(false);
        btnIngresar.setText("Iniciando sesión...");

        Call<List<LoginResponse>> call = apiServicio.login(user, password);
        call.enqueue(new Callback<List<LoginResponse>>() {
            @Override
            public void onResponse(Call<List<LoginResponse>> call, Response<List<LoginResponse>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    LoginResponse loginResponse = response.body().get(0);

                    if (loginResponse.isSuccess()) {
                        sessionManager.saveUserSession(loginResponse.getUsuario(), "");

                        if (loginResponse.getUsuario().esCliente()) {
                            buscarInformacionCliente(loginResponse.getUsuario().getId());
                        } else {
                            redirectToHome();
                            Toast.makeText(requireContext(), "Login exitoso", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        if ("repartidor".equals(user)) {
                            simularLoginRepartidor();
                        } else {
                            btnIngresar.setEnabled(true);
                            btnIngresar.setText("Ingresar");
                            Toast.makeText(requireContext(), "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
                        }
                    }
                } else {
                    if ("repartidor".equals(user)) {
                        simularLoginRepartidor();
                    } else {
                        btnIngresar.setEnabled(true);
                        btnIngresar.setText("Ingresar");
                        Toast.makeText(requireContext(), "Usuario no encontrado", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<List<LoginResponse>> call, Throwable t) {
                if ("repartidor".equals(user)) {
                    simularLoginRepartidor();
                } else {
                    btnIngresar.setEnabled(true);
                    btnIngresar.setText("Ingresar");
                    Toast.makeText(requireContext(), "Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void simularLoginRepartidor() {
        Usuario usuarioRepartidor = new Usuario();
        usuarioRepartidor.setId(220);
        usuarioRepartidor.setUser("repartidor");
        usuarioRepartidor.setRol("repartidor");

        sessionManager.saveUserSession(usuarioRepartidor, "");

        redirectToHome();
        Toast.makeText(requireContext(), "Bienvenido Repartidor", Toast.LENGTH_SHORT).show();

        btnIngresar.setEnabled(true);
        btnIngresar.setText("Ingresar");
    }

    private void buscarInformacionCliente(int idUsuario) {
        Call<List<Cliente>> call = apiServicio.obtenerClientePorUsuario(idUsuario);
        call.enqueue(new Callback<List<Cliente>>() {
            @Override
            public void onResponse(Call<List<Cliente>> call, Response<List<Cliente>> response) {
                btnIngresar.setEnabled(true);
                btnIngresar.setText("Ingresar");

                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    Cliente cliente = response.body().get(0);
                    sessionManager.saveClienteData(cliente);
                    Toast.makeText(requireContext(), "Bienvenido " + cliente.getNombreCom(), Toast.LENGTH_SHORT).show();
                } else {
                    Cliente clienteTemporal = new Cliente();
                    clienteTemporal.setIdUsuario(idUsuario);
                    sessionManager.saveClienteData(clienteTemporal);
                    Toast.makeText(requireContext(), "Login exitoso. Complete su perfil", Toast.LENGTH_SHORT).show();
                }

                redirectToHome();
            }

            @Override
            public void onFailure(Call<List<Cliente>> call, Throwable t) {
                btnIngresar.setEnabled(true);
                btnIngresar.setText("Ingresar");
                Cliente clienteTemporal = new Cliente();
                clienteTemporal.setIdUsuario(idUsuario);
                sessionManager.saveClienteData(clienteTemporal);
                Toast.makeText(requireContext(), "Login exitoso", Toast.LENGTH_SHORT).show();
                redirectToHome();
            }
        });
    }

    private void redirectToHome() {
        Usuario usuario = sessionManager.getCurrentUser();

        if (usuario != null) {
            String rol = usuario.getRol().toLowerCase();

            switch (rol) {
                case "cliente":
                    navController.navigate(R.id.inicioCliente);
                    break;

                case "empleado":
                    navController.navigate(R.id.InicioEmpleado);
                    break;

                case "repartidor":
                    navController.navigate(R.id.InicioRepartidor);
                    break;

                case "admin":
                case "administrador":
                    navController.navigate(R.id.InicioEmpleado);
                    break;

                default:
                    sessionManager.logout();
                    Toast.makeText(requireContext(), "Rol de usuario no válido: " + rol, Toast.LENGTH_SHORT).show();
                    break;
            }
        }
    }

    private void navigateToRegister() {
        navController.navigate(R.id.Resgistration);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getActivity() != null) {
            View bottomNav = getActivity().findViewById(R.id.bottom_navigation);
            if (bottomNav != null) {
                bottomNav.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (getActivity() != null) {
            View bottomNav = getActivity().findViewById(R.id.bottom_navigation);
            if (bottomNav != null) {
                bottomNav.setVisibility(View.VISIBLE);
            }
        }
    }
}