package com.example.purificadorav1;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.purificadorav1.api.ApiServicio;
import com.example.purificadorav1.modelos.Cliente;
import com.example.purificadorav1.modelos.Pedido;
import com.example.purificadorav1.modelos.PedidoPost;
import com.example.purificadorav1.modelos.Usuario;
import com.example.purificadorav1.utils.Sesion;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PedidosFechaHora extends Fragment {

    private RadioGroup radioGroupEntrega;
    private RadioButton rdbtnInmediata, rdbtnProgramada;
    private TextInputEditText edtFecha, edtHora;
    private Button btnRealizarPedido, btnCancelar;
    private PedidoViewModel pedidoViewModel;
    private PedidoPost pedidoPost;

    private String tipoEntrega = "inmediata";
    private String fechaSeleccionada = "";
    private String horaSeleccionada = "";
    private Sesion sessionManager;
    private ApiServicio apiServicio;
    private Usuario usuario;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_pedidos_fh, container, false);

        pedidoViewModel = new ViewModelProvider(requireActivity()).get(PedidoViewModel.class);
        pedidoPost = new PedidoPost();

        inicializarVistas(view);
        configurarEventos();
        configurarSelectoresFechaHora();

        return view;
    }

    private void inicializarVistas(View view) {
        radioGroupEntrega = view.findViewById(R.id.radioGroupSize);
        rdbtnInmediata = view.findViewById(R.id.rdbtnInmediata);
        rdbtnProgramada = view.findViewById(R.id.rdbtnProgramada);
        edtFecha = view.findViewById(R.id.edtFecha);
        edtHora = view.findViewById(R.id.edtHora);
        btnRealizarPedido = view.findViewById(R.id.btnRealizarPedido);
        btnCancelar = view.findViewById(R.id.btnCancelar);

        rdbtnInmediata.setChecked(true);
        actualizarVisibilidadCamposProgramada(false);
    }

    private void configurarEventos() {
        radioGroupEntrega.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rdbtnInmediata) {
                tipoEntrega = "inmediata";
                actualizarVisibilidadCamposProgramada(false);
                validarFormulario();
            } else if (checkedId == R.id.rdbtnProgramada) {
                tipoEntrega = "programada";
                actualizarVisibilidadCamposProgramada(true);
                validarFormulario();
            }
        });

        btnRealizarPedido.setOnClickListener(v -> {
            if (validarFormulario()) {
                realizarPedido();
            }
        });

        btnCancelar.setOnClickListener(v -> {
            requireActivity().onBackPressed();
        });
    }

    private void configurarSelectoresFechaHora() {

        edtFecha.setOnClickListener(v -> mostrarSelectorFecha());

        edtHora.setOnClickListener(v -> mostrarSelectorHora());
    }

    private void mostrarSelectorFecha() {
        Calendar calendario = Calendar.getInstance();
        int año = calendario.get(Calendar.YEAR);
        int mes = calendario.get(Calendar.MONTH);
        int dia = calendario.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog selectorFecha = new DatePickerDialog(
                requireContext(),
                (view, añoSeleccionado, mesSeleccionado, diaSeleccionado) -> {
                    fechaSeleccionada = String.format(Locale.getDefault(),
                            "%04d-%02d-%02d", añoSeleccionado, mesSeleccionado + 1, diaSeleccionado);

                    String fechaMostrar = String.format(Locale.getDefault(),
                            "%02d/%02d/%04d", diaSeleccionado, mesSeleccionado + 1, añoSeleccionado);
                    edtFecha.setText(fechaMostrar);

                    validarFormulario();
                },
                año, mes, dia
        );

        selectorFecha.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        selectorFecha.show();
    }

    private void mostrarSelectorHora() {
        Calendar calendario = Calendar.getInstance();
        int hora = calendario.get(Calendar.HOUR_OF_DAY);
        int minuto = calendario.get(Calendar.MINUTE);

        TimePickerDialog selectorHora = new TimePickerDialog(
                requireContext(),
                (view, horaSeleccionada, minutoSeleccionado) -> {
                    PedidosFechaHora.this.horaSeleccionada =
                            String.format(Locale.getDefault(), "%02d:%02d:00", horaSeleccionada, minutoSeleccionado);

                    String horaMostrar = String.format(Locale.getDefault(), "%02d:%02d", horaSeleccionada, minutoSeleccionado);
                    edtHora.setText(horaMostrar);

                    validarFormulario();
                },
                hora, minuto, true
        );
        selectorHora.show();
    }

    private void actualizarVisibilidadCamposProgramada(boolean mostrar) {
        if (mostrar) {
            edtFecha.setVisibility(View.VISIBLE);
            edtHora.setVisibility(View.VISIBLE);
            ((View) edtFecha.getParent()).setVisibility(View.VISIBLE);
            ((View) edtHora.getParent()).setVisibility(View.VISIBLE);
        } else {
            edtFecha.setVisibility(View.GONE);
            edtHora.setVisibility(View.GONE);
            ((View) edtFecha.getParent()).setVisibility(View.GONE);
            ((View) edtHora.getParent()).setVisibility(View.GONE);
            edtFecha.setText("");
            edtHora.setText("");
            fechaSeleccionada = "";
            horaSeleccionada = "";
        }
    }

    private boolean validarFormulario() {
        boolean formularioValido;

        if (tipoEntrega.equals("inmediata")) {
            formularioValido = true;
        } else {
            formularioValido = !fechaSeleccionada.isEmpty() && !horaSeleccionada.isEmpty();
        }

        btnRealizarPedido.setEnabled(formularioValido);
        return formularioValido;
    }

    private void realizarPedido() {
        String fechaHoraEntrega = construirFechaHoraEntrega();

        pedidoViewModel.setFechaHoraEntrega(fechaHoraEntrega);
        int idCliente = obtenerIdClienteLogueado();

        if (idCliente == -1) {
            mostrarError("No se pudo obtener la información del cliente. Por favor, inicie sesión nuevamente.");
            return;
        }

        Pedido pedido = pedidoViewModel.construirPedido(idCliente);

        mostrarLoading(true);

        pedidoPost.crearPedido(pedido, new PedidoPost.PedidoCallback() {
            @Override
            public void onSuccess(Pedido pedidoCreado) {
                requireActivity().runOnUiThread(() -> {
                    mostrarLoading(false);
                    mostrarConfirmacion(pedidoCreado);
                });
            }

            @Override
            public void onError(String error) {
                requireActivity().runOnUiThread(() -> {
                    mostrarLoading(false);
                    mostrarError("Error al crear pedido: " + error);
                });
            }
        });
    }

    private String construirFechaHoraEntrega() {
        if (tipoEntrega.equals("inmediata")) {
            Calendar calendario = Calendar.getInstance();
            calendario.add(Calendar.HOUR, 1);

            SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            return formato.format(calendario.getTime());
        } else {
            return fechaSeleccionada + " " + horaSeleccionada;
        }
    }

    private void mostrarLoading(boolean mostrar) {
        if (mostrar) {
            btnRealizarPedido.setText("Procesando...");
            btnRealizarPedido.setEnabled(false);
            btnCancelar.setEnabled(false);
        } else {
            btnRealizarPedido.setText("Realizar pedido");
            btnRealizarPedido.setEnabled(true);
            btnCancelar.setEnabled(true);
        }
    }

    private void mostrarConfirmacion(Pedido pedido) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("¡Pedido Creado Exitosamente!")
                .setMessage("Tu pedido #" + pedido.getId() + " ha sido creado.\n" +
                        "Estado: " + pedido.getEstado() + "\n" +
                        "Entrega: " + formatearFechaAmigable(pedido.getFechaHoraEntrega()))
                .setPositiveButton("Aceptar", (dialog, which) -> {
                    limpiarFlujoYNavegar();
                })
                .setCancelable(false)
                .show();
    }

    private void mostrarError(String mensaje) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Error")
                .setMessage(mensaje)
                .setPositiveButton("Reintentar", (dialog, which) -> {
                    // Reintentar
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private String formatearFechaAmigable(String fechaHora) {
        try {
            SimpleDateFormat formatoEntrada = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            SimpleDateFormat formatoSalida = new SimpleDateFormat("dd/MM/yyyy 'a las' HH:mm", Locale.getDefault());
            Date fecha = formatoEntrada.parse(fechaHora);
            return formatoSalida.format(fecha);
        } catch (Exception e) {
            return fechaHora;
        }
    }

    private void limpiarFlujoYNavegar() {
        pedidoViewModel.limpiarDatos();

        Navigation.findNavController(requireView()).navigate(R.id.pedidosFechaHoraFragment);
    }

    private int obtenerIdClienteLogueado() {
        try {
            if (sessionManager == null) {
                sessionManager = new Sesion(requireContext());
            }

            if (!sessionManager.isLoggedIn()) {
                return -1;
            }

            Usuario usuario = sessionManager.getCurrentUser();
            if (usuario == null) {
                Toast.makeText(requireContext(), "Sesión inválida", Toast.LENGTH_SHORT).show();
                sessionManager.logout();
                Navigation.findNavController(requireView()).navigate(R.id.Login);
                return -1;
            }

            if (!usuario.esCliente()) {
                Toast.makeText(requireContext(), "Acceso denegado: Solo clientes pueden realizar pedidos", Toast.LENGTH_SHORT).show();
                return -1;
            }

            Cliente cliente = sessionManager.getCurrentCliente();

            if (cliente != null && cliente.getId() > 0) {
                return cliente.getId();
            } else if (cliente != null && cliente.getIdUsuario() > 0) {
                return buscarClienteEnAPI(cliente.getIdUsuario());
            } else {
                return buscarClienteEnAPI(usuario.getId());
            }

        } catch (Exception e) {
            Toast.makeText(requireContext(), "Error interno del sistema", Toast.LENGTH_SHORT).show();
            return -1;
        }
    }

    private int buscarClienteEnAPI(int idUsuario) {
        mostrarLoadingBusquedaCliente(true);

        Call<List<Cliente>> call = apiServicio.obtenerClientePorUsuario(idUsuario);
        call.enqueue(new Callback<List<Cliente>>() {
            @Override
            public void onResponse(Call<List<Cliente>> call, Response<List<Cliente>> response) {
                mostrarLoadingBusquedaCliente(false);

                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    Cliente cliente = response.body().get(0);
                    sessionManager.saveClienteData(cliente);
                    realizarPedido();
                } else {
                    Toast.makeText(requireContext(),
                            "No se encontró información de cliente. Complete su perfil primero.",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<List<Cliente>> call, Throwable t) {
                mostrarLoadingBusquedaCliente(false);
                Toast.makeText(requireContext(),
                        "Error al buscar información del cliente: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });

        return -1;
    }

    private void mostrarLoadingBusquedaCliente(boolean mostrar) {
        if (mostrar) {
            btnRealizarPedido.setText("Buscando información...");
            btnRealizarPedido.setEnabled(false);
        } else {
            btnRealizarPedido.setText("Realizar pedido");
            btnRealizarPedido.setEnabled(true);
        }
    }
}