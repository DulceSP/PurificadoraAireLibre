package com.example.purificadorav1;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.purificadorav1.api.ApiServicio;
import com.example.purificadorav1.api.RetrofitCliente;
import com.example.purificadorav1.modelos.HistorialEmpleadoAdapter;
import com.example.purificadorav1.modelos.Pedido;
import com.example.purificadorav1.utils.Sesion;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;


import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.purificadorav1.Incidentes;
import com.example.purificadorav1.api.ApiServicio;
import com.example.purificadorav1.api.RetrofitCliente;
import com.example.purificadorav1.modelos.Cliente;
import com.example.purificadorav1.modelos.Pedido;
import com.example.purificadorav1.modelos.PedidosLocalAdapter;
import com.example.purificadorav1.utils.Sesion;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HistorialEmpleado extends Fragment {

    private RecyclerView recyclerView;
    private HistorialEmpleadoAdapter adapter;
    private List<Pedido> listaPedidos = new ArrayList<>();
    private ApiServicio apiServicio;
    private Sesion sessionManager;

    public HistorialEmpleado() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_historial_empleados, container, false);

        recyclerView = view.findViewById(R.id.recycler_historial_empleados);

        // Inicializar adapter
        adapter = new HistorialEmpleadoAdapter(listaPedidos, new HistorialEmpleadoAdapter.OnVerDetallesClickListener() {
            @Override
            public void onVerDetallesClick(Pedido pedido) {
                mostrarDetallesPedido(pedido);
            }
        });

        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        apiServicio = RetrofitCliente.obtener().create(ApiServicio.class);
        sessionManager = new Sesion(requireContext());

        cargarHistorialPedidos();

        return view;
    }

    private void cargarHistorialPedidos() {
        Log.d("HistorialEmpleado", "🔄 Cargando historial de pedidos");

        Call<List<Pedido>> call = apiServicio.obtenerTodosPedidos();

        call.enqueue(new Callback<List<Pedido>>() {
            @Override
            public void onResponse(Call<List<Pedido>> call, Response<List<Pedido>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Pedido> todosLosPedidos = response.body();
                    List<Pedido> pedidosHistorial = new ArrayList<>();

                    Log.d("HistorialEmpleado", "📦 Pedidos recibidos del API: " + todosLosPedidos.size());

                    // ✅ FILTRAR: solo pedidos "completados" y "cancelados"
                    for (Pedido pedido : todosLosPedidos) {
                        if ("completado".equalsIgnoreCase(pedido.getEstado()) ||
                                "cancelado".equalsIgnoreCase(pedido.getEstado())) {
                            pedidosHistorial.add(pedido);
                            Log.d("HistorialEmpleado", "✅ Añadido pedido #" + pedido.getId() +
                                    " - Estado: " + pedido.getEstado());
                        }
                    }

                    // Ordenar por ID descendente (más recientes primero)
                    Collections.sort(pedidosHistorial, (p1, p2) -> p2.getId() - p1.getId());

                    // Actualizar adapter
                    adapter.actualizarLista(pedidosHistorial);

                    // Mostrar resultados
                    if (pedidosHistorial.isEmpty()) {
                        Toast.makeText(getContext(), "No hay pedidos en el historial", Toast.LENGTH_LONG).show();
                        Log.d("HistorialEmpleado", "📭 No se encontraron pedidos en el historial");
                    } else {
                        String mensaje = "Historial: " + pedidosHistorial.size() + " pedidos";
                        Toast.makeText(getContext(), mensaje, Toast.LENGTH_SHORT).show();
                        Log.d("HistorialEmpleado", "🎯 Pedidos en historial: " + pedidosHistorial.size());

                        // Mostrar IDs de pedidos encontrados
                        StringBuilder pedidosInfo = new StringBuilder("Pedidos en historial: ");
                        for (Pedido p : pedidosHistorial) {
                            pedidosInfo.append("#").append(p.getId()).append(" ");
                        }
                        Log.d("HistorialEmpleado", pedidosInfo.toString());
                    }
                } else {
                    Toast.makeText(getContext(), "Error al cargar historial: " + response.code(), Toast.LENGTH_SHORT).show();
                    Log.e("HistorialEmpleado", "❌ Error en respuesta: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Pedido>> call, Throwable t) {
                Toast.makeText(getContext(), "Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e("HistorialEmpleado", "💥 Error de conexión: " + t.getMessage());
            }
        });
    }

    private void mostrarDetallesPedido(Pedido pedido) {
        // Obtener información del cliente individualmente
        obtenerInformacionCliente(pedido.getIdCliente(), new ClienteCallback() {
            @Override
            public void onClienteObtenido(Cliente cliente) {
                mostrarDialogoDetalles(pedido, cliente);
            }

            @Override
            public void onError(String mensajeError) {
                // Mostrar diálogo sin información del cliente
                mostrarDialogoDetalles(pedido, null);
                Log.e("HistorialEmpleado", "Error al obtener cliente: " + mensajeError);
            }
        });
    }

    // Interface para el callback del cliente
    interface ClienteCallback {
        void onClienteObtenido(Cliente cliente);
        void onError(String mensajeError);
    }

    private void obtenerInformacionCliente(int clienteId, ClienteCallback callback) {
        Call<List<Cliente>> call = apiServicio.obtenerCliente(clienteId);

        call.enqueue(new Callback<List<Cliente>>() {
            @Override
            public void onResponse(Call<List<Cliente>> call, Response<List<Cliente>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    Cliente cliente = response.body().get(0);
                    callback.onClienteObtenido(cliente);
                } else {
                    callback.onError("Cliente no encontrado");
                }
            }

            @Override
            public void onFailure(Call<List<Cliente>> call, Throwable t) {
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }

    private void mostrarDialogoDetalles(Pedido pedido, Cliente cliente) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Detalles del Pedido #" + pedido.getId());

        String mensaje = crearDetallesCompletosPedido(pedido, cliente);
        builder.setMessage(mensaje);

        builder.setPositiveButton("Cerrar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        AlertDialog dialog = builder.create();
        dialog.show();

        // Personalizar color del botón
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_blue_dark));
    }

    private String crearDetallesCompletosPedido(Pedido pedido, Cliente cliente) {
        StringBuilder detalles = new StringBuilder();

        // Información del cliente
        detalles.append(" INFORMACIÓN DEL CLIENTE\n");
        detalles.append("────────────────────────\n");
        if (cliente != null && cliente.getNombreCom() != null && !cliente.getNombreCom().isEmpty()) {
            detalles.append("• Nombre: ").append(cliente.getNombreCom()).append("\n");
        }
        detalles.append("• ID Cliente: ").append(pedido.getIdCliente()).append("\n");

        if (cliente != null && cliente.getTelefono() != null && !cliente.getTelefono().isEmpty()) {
            detalles.append("• Teléfono: ").append(cliente.getTelefono()).append("\n");
        }

        detalles.append("\n DETALLES DEL PEDIDO\n");
        detalles.append("────────────────────\n");
        detalles.append("• Tamaño: ").append(obtenerTamaño(pedido.getTamañoGarrafon())).append("\n");
        detalles.append("• Cantidad: ").append(pedido.getCantidad()).append("\n");
        detalles.append("• Llave: ").append(pedido.getLlave() != null && !pedido.getLlave().isEmpty() ? pedido.getLlave() : "NO").append("\n");

        detalles.append("\n INFORMACIÓN DE ENTREGA\n");
        detalles.append("──────────────────────\n");
        detalles.append("• Tipo: ").append(obtenerTipoEntrega(pedido.getFormaEntrega())).append("\n");

        if (pedido.getDireccionEntrega() != null && !pedido.getDireccionEntrega().isEmpty()) {
            detalles.append("• Dirección: ").append(pedido.getDireccionEntrega()).append("\n");
        }

        detalles.append("• Fecha: ").append(formatearFechaParaMostrar(pedido.getFechaHoraEntrega())).append("\n");

        if (pedido.getNotas() != null && !pedido.getNotas().isEmpty()) {
            detalles.append("\n NOTAS E INCIDENTES\n");
            detalles.append("────────────────────\n");
            detalles.append(pedido.getNotas()).append("\n");
        }

        detalles.append("\n ESTADO DEL PEDIDO\n");
        detalles.append("──────────────────\n");
        detalles.append("• Estado: ").append(obtenerEstadoFormateado(pedido.getEstado())).append("\n");
        detalles.append("• ID Pedido: #").append(pedido.getId()).append("\n");

        return detalles.toString();
    }

    private String obtenerEstadoFormateado(String estado) {
        if (estado == null) return "Desconocido";

        switch (estado.toLowerCase()) {
            case "completado":
                return " COMPLETADO";
            case "cancelado":
                return " CANCELADO";
            case "en_proceso":
                return " EN PROCESO";
            case "pendiente":
                return " PENDIENTE";
            default:
                return estado.toUpperCase();
        }
    }

    // Métodos auxiliares
    private String obtenerTipoEntrega(String formaEntrega) {
        if (formaEntrega != null) {
            switch (formaEntrega.toLowerCase()) {
                case "domicilio":
                    return "Entrega a Domicilio";
                case "recoger_en_tienda":
                case "recoger":
                    return "Recoger en Tienda";
                default:
                    return formaEntrega;
            }
        }
        return "No especificado";
    }

    private String obtenerTamaño(String tamaño) {
        if (tamaño != null) {
            if (tamaño.toUpperCase().endsWith("L")) {
                return tamaño.toUpperCase();
            } else {
                return tamaño + "L";
            }
        }
        return "No especificado";
    }

    private String formatearFechaParaMostrar(String fechaOriginal) {
        if (fechaOriginal == null || fechaOriginal.isEmpty()) {
            return "No especificada";
        }

        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault());

            Date date = inputFormat.parse(fechaOriginal);
            return outputFormat.format(date);
        } catch (Exception e) {
            return fechaOriginal;
        }
    }

    public void recargarDatos() {
        cargarHistorialPedidos();
    }
}