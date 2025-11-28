package com.example.purificadorav1;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.purificadorav1.api.ApiServicio;
import com.example.purificadorav1.api.RetrofitCliente;
import com.example.purificadorav1.modelos.Cliente;
import com.example.purificadorav1.modelos.ClienteService;
import com.example.purificadorav1.modelos.OpcionEntrega;
import com.example.purificadorav1.modelos.OpcionEntregaAdapter;
import com.example.purificadorav1.modelos.Usuario;
import com.example.purificadorav1.utils.Sesion;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PedidosEntrega extends Fragment {

    private RecyclerView recyclerViewOpciones;
    private Button btnSiguiente, btnCancelar;

    private OpcionEntregaAdapter adapter;
    private PedidoViewModel pedidoViewModel;
    private ClienteService clienteService;
    private Sesion sessionManager;
    private ApiServicio apiServicio;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_pedidos_entrega, container, false);

        pedidoViewModel = new ViewModelProvider(requireActivity()).get(PedidoViewModel.class);
        clienteService = new ClienteService();
        sessionManager = new Sesion(requireContext());
        apiServicio = RetrofitCliente.obtener().create(ApiServicio.class);

        inicializarVistas(view);
        cargarOpcionesDeEntrega();

        return view;
    }

    private void inicializarVistas(View view) {
        recyclerViewOpciones = view.findViewById(R.id.rVOpEntrega);
        btnSiguiente = view.findViewById(R.id.btnSiguiente);
        btnCancelar = view.findViewById(R.id.btnCancelar);

        recyclerViewOpciones.setLayoutManager(new LinearLayoutManager(getContext()));

        btnSiguiente.setOnClickListener(v -> navegarSiguiente());
        btnCancelar.setOnClickListener(v -> requireActivity().onBackPressed());

        recyclerViewOpciones.setVisibility(View.GONE);
        btnSiguiente.setEnabled(false);
    }

    private void cargarOpcionesDeEntrega() {
        int idUsuario = obtenerIdUsuarioLogueado();

        if (idUsuario == 0) {
            mostrarError("No hay usuario logueado");
            return;
        }

        obtenerClientePorUsuario(idUsuario, new ClienteCallback() {
            @Override
            public void onClienteObtenido(Cliente cliente) {
                requireActivity().runOnUiThread(() -> {
                    List<OpcionEntrega> opciones = crearOpcionesDeEntrega(cliente);
                    configurarAdapter(opciones);
                    recyclerViewOpciones.setVisibility(View.VISIBLE);
                });
            }

            @Override
            public void onError(String error) {
                requireActivity().runOnUiThread(() -> {
                    List<OpcionEntrega> opciones = crearOpcionesDeEntrega(null);
                    configurarAdapter(opciones);
                    recyclerViewOpciones.setVisibility(View.VISIBLE);
                    Toast.makeText(requireContext(), "Error al cargar datos del cliente", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void obtenerClientePorUsuario(int idUsuario, ClienteCallback callback) {
        Call<List<Cliente>> call = apiServicio.obtenerClientePorUsuario(idUsuario);

        call.enqueue(new Callback<List<Cliente>>() {
            @Override
            public void onResponse(Call<List<Cliente>> call, Response<List<Cliente>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    Cliente cliente = response.body().get(0);
                    callback.onClienteObtenido(cliente);
                } else {
                    callback.onError("Cliente no encontrado para el usuario ID: " + idUsuario);
                }
            }

            @Override
            public void onFailure(Call<List<Cliente>> call, Throwable t) {
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }

    private List<OpcionEntrega> crearOpcionesDeEntrega(Cliente cliente) {
        List<OpcionEntrega> opciones = new ArrayList<>();

        opciones.add(new OpcionEntrega(
                "local",
                "local",
                "Recoger en Local",
                "Recoge tu pedido en nuestro local principal",
                "Av. Principal #123, Centro, Ciudad",
                "Horario: Lunes a Domingo, 8:00 AM - 8:00 PM",
                R.drawable.ic_storef,
                R.color.black
        ));

        String direccionCliente;
        String infoDomicilio;
        boolean direccionValida = false;

        if (cliente != null && cliente.getDireccion() != null && !cliente.getDireccion().isEmpty()) {
            direccionCliente = cliente.getDireccion();
            infoDomicilio = "Entrega en 30 minutos - 1 hora";
            direccionValida = true;

            if (cliente.getNombreCom() != null && !cliente.getNombreCom().isEmpty()) {
            }
        } else {
            direccionCliente = "Dirección no registrada. Actualice su perfil.";
            infoDomicilio = "Configure su dirección para entrega a domicilio";
            direccionValida = false;
        }

        OpcionEntrega opcionDomicilio = new OpcionEntrega(
                "domicilio",
                "domicilio",
                "Entrega a Domicilio",
                "Te llevamos el pedido a tu domicilio",
                direccionCliente,
                infoDomicilio,
                R.drawable.ic_deliveryf,
                R.color.black
        );

        opcionDomicilio.setDisponible(direccionValida);
        opciones.add(opcionDomicilio);

        return opciones;
    }

    private void configurarAdapter(List<OpcionEntrega> opciones) {
        adapter = new OpcionEntregaAdapter(opciones, new OpcionEntregaAdapter.OnOpcionClickListener() {
            @Override
            public void onOpcionClick(OpcionEntrega opcion) {
                if ("domicilio".equals(opcion.getTipo()) && !opcion.isDisponible()) {
                    adapter.setSelectedPosition(-1);
                    btnSiguiente.setEnabled(false);

                    mostrarDialogoActualizarDireccion();
                    return;
                }

                btnSiguiente.setEnabled(true);
                pedidoViewModel.setFormaEntrega(opcion.getTipo());
                pedidoViewModel.setDireccionEntrega(opcion.getDireccion());

            }
        });

        recyclerViewOpciones.setAdapter(adapter);
    }

    private void mostrarDialogoActualizarDireccion() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Dirección Requerida")
                .setMessage("Para entregas a domicilio, necesitas tener una dirección registrada. ¿Deseas actualizar tu perfil ahora?")
                .setPositiveButton("Actualizar Perfil", (dialog, which) -> {
                    Navigation.findNavController(requireView()).navigate(R.id.configuracionFragment);
                })
                .setNegativeButton("Cancelar", (dialog, which) -> {
                    dialog.dismiss();
                })
                .setIcon(android.R.drawable.ic_dialog_info)
                .show();
    }

    private void navegarSiguiente() {
        OpcionEntrega opcionSeleccionada = adapter.getSelectedOpcion();
        if (opcionSeleccionada != null) {
            guardarDatosEnViewModel(opcionSeleccionada);
            Navigation.findNavController(requireView()).navigate(R.id.pedidosFechaHoraFragment);
        } else {
            Toast.makeText(requireContext(), "Selecciona una opción de entrega", Toast.LENGTH_SHORT).show();
        }
    }

    private void guardarDatosEnViewModel(OpcionEntrega opcion) {
        pedidoViewModel.setFormaEntrega(opcion.getTipo());
        pedidoViewModel.setDireccionEntrega(opcion.getDireccion());

    }

    private int obtenerIdUsuarioLogueado() {
        Usuario usuario = sessionManager.getCurrentUser();
        if (usuario != null) {
            return usuario.getId();
        }
        return 0;
    }

    private void mostrarError(String mensaje) {
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show();
    }

    interface ClienteCallback {
        void onClienteObtenido(Cliente cliente);
        void onError(String error);
    }
}