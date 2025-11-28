package com.example.purificadorav1;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.purificadorav1.api.ApiServicio;
import com.example.purificadorav1.api.RetrofitCliente;
import com.example.purificadorav1.modelos.Pedido;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.example.purificadorav1.modelos.Cliente;
import com.example.purificadorav1.modelos.PedidoAdapter;
import com.example.purificadorav1.modelos.Usuario;
import com.example.purificadorav1.utils.Sesion;


public class Historial extends Fragment {

    private RecyclerView recyclerView;
    private PedidoAdapter adapter;
    private List<Pedido> listaPedidos = new ArrayList<>();
    private ApiServicio apiServicio;
    private Sesion sessionManager;

    public Historial() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_historial, container, false);

        recyclerView = view.findViewById(R.id.recycler_historial);

        adapter = new PedidoAdapter(listaPedidos, getContext());
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        apiServicio = RetrofitCliente.obtener().create(ApiServicio.class);
        sessionManager = new Sesion(requireContext());

        cargarHistorialPedidos();

        return view;
    }

    private void cargarHistorialPedidos() {
        int clienteId = obtenerIdClienteLogueado();

        if (clienteId == -1) {
            Toast.makeText(getContext(), "No se pudo obtener información del cliente", Toast.LENGTH_SHORT).show();
            return;
        }

        Call<List<Pedido>> call = apiServicio.obtenerTodosPedidos();

        call.enqueue(new Callback<List<Pedido>>() {
            @Override
            public void onResponse(Call<List<Pedido>> call, Response<List<Pedido>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Pedido> todosLosPedidos = response.body();
                    List<Pedido> pedidosDelCliente = new ArrayList<>();

                    for (Pedido pedido : todosLosPedidos) {
                        if (pedido.getIdCliente() == clienteId) {
                            pedidosDelCliente.add(pedido);

                        }
                    }
                    Collections.sort(pedidosDelCliente, (p1, p2) -> p2.getId() - p1.getId());

                    listaPedidos.clear();
                    listaPedidos.addAll(pedidosDelCliente);
                    adapter.actualizarLista(listaPedidos);

                    if (listaPedidos.isEmpty()) {
                        Toast.makeText(getContext(), "No hay pedidos en tu historial", Toast.LENGTH_LONG).show();
                    } else {
                        String mensaje = "Tienes " + listaPedidos.size() + " pedidos en tu historial";
                        Toast.makeText(getContext(), mensaje, Toast.LENGTH_SHORT).show();

                        StringBuilder pedidosInfo = new StringBuilder("Tus pedidos: ");
                        for (Pedido p : listaPedidos) {
                            pedidosInfo.append("#").append(p.getId()).append(" ");
                        }
                    }
                } else {
                    Toast.makeText(getContext(), "Error al cargar pedidos: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Pedido>> call, Throwable t) {
                Toast.makeText(getContext(), "Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private int obtenerIdClienteLogueado() {
        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(getContext(), "Debe iniciar sesión para ver el historial", Toast.LENGTH_SHORT).show();
            return -1;
        }
        Cliente cliente = sessionManager.getCurrentCliente();
        if (cliente != null) {
            return cliente.getId();
        } else {
            Usuario usuario = sessionManager.getCurrentUser();
            if (usuario != null && usuario.esCliente()) {
                Toast.makeText(getContext(), "Información del cliente no encontrada", Toast.LENGTH_SHORT).show();
                return -1;
            } else {
                Toast.makeText(getContext(), "Esta función es solo para clientes", Toast.LENGTH_SHORT).show();
                return -1;
            }
        }
    }

}