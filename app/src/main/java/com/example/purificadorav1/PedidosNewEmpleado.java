package com.example.purificadorav1;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.purificadorav1.api.ApiServicio;
import com.example.purificadorav1.api.RetrofitCliente;
import com.example.purificadorav1.modelos.Cliente;
import com.example.purificadorav1.modelos.Pedido;
import com.example.purificadorav1.modelos.PedidosNewAdapter;
import com.example.purificadorav1.utils.Sesion;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
public class PedidosNewEmpleado extends Fragment {

    private RecyclerView recyclerView;
    private PedidosNewAdapter adapter;
    private List<Pedido> listaPedidos = new ArrayList<>();
    private ApiServicio apiServicio;
    private Sesion sessionManager;

    public PedidosNewEmpleado() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_pedidos_nuevos_empleados, container, false);

        recyclerView = view.findViewById(R.id.recycler_pedidos_nuevos);

        List<Pedido> listaInicial = new ArrayList<>();

        adapter = new PedidosNewAdapter(listaInicial, new PedidosNewAdapter.OnIniciarPedidoClickListener() {
            @Override
            public void onIniciarPedidoClick(Pedido pedido) {
                mostrarDialogoConfirmacion(pedido);
            }
        });

        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        apiServicio = RetrofitCliente.obtener().create(ApiServicio.class);
        sessionManager = new Sesion(requireContext());

        cargarPedidosPendientes();

        return view;
    }


    private void cargarPedidosPendientes() {

        Call<List<Pedido>> call = apiServicio.obtenerTodosPedidos();

        call.enqueue(new Callback<List<Pedido>>() {
            @Override
            public void onResponse(Call<List<Pedido>> call, Response<List<Pedido>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Pedido> todosLosPedidos = response.body();
                    List<Pedido> pedidosPendientes = new ArrayList<>();

                    for (Pedido pedido : todosLosPedidos) {
                        if ("pendiente".equalsIgnoreCase(pedido.getEstado())) {
                            pedidosPendientes.add(pedido);
                        }
                    }

                    Collections.sort(pedidosPendientes, (p1, p2) -> p1.getId() - p2.getId());

                    if (adapter != null) {
                        adapter.actualizarLista(pedidosPendientes);
                    } else {
                    }

                    // Mostrar resultados
                    if (pedidosPendientes.isEmpty()) {
                        Toast.makeText(getContext(), "No hay pedidos pendientes", Toast.LENGTH_LONG).show();
                    } else {
                        String mensaje = "Hay " + pedidosPendientes.size() + " pedidos pendientes";
                        Toast.makeText(getContext(), mensaje, Toast.LENGTH_SHORT).show();

                        StringBuilder pedidosInfo = new StringBuilder("Pedidos pendientes: ");
                        for (Pedido p : pedidosPendientes) {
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

    private void mostrarDialogoConfirmacion(Pedido pedido) {
        obtenerInformacionCliente(pedido.getIdCliente(), new ClienteCallback() {
            @Override
            public void onClienteObtenido(Cliente cliente) {
                mostrarDialogoConCliente(pedido, cliente);
            }

            @Override
            public void onError(String mensajeError) {
                mostrarDialogoConCliente(pedido, null);
            }
        });
    }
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

    private void mostrarDialogoConCliente(Pedido pedido, Cliente cliente) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Iniciar Pedido #" + pedido.getId());

        String mensaje = crearDetallesPedido(pedido, cliente);

        builder.setMessage(mensaje);

        builder.setPositiveButton("Iniciar Entrega", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                actualizarEstadoPedido(pedido, "en_proceso");
            }
        });

        builder.setNegativeButton("Cancelar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_green_dark));
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark));
    }

    private String crearDetallesPedido(Pedido pedido, Cliente cliente) {
        StringBuilder detalles = new StringBuilder();

        detalles.append(" Información del Cliente:\n");
        if (cliente != null && cliente.getNombreCom() != null && !cliente.getNombreCom().isEmpty()) {
            detalles.append("• Nombre: ").append(cliente.getNombreCom()).append("\n");
        }
        detalles.append("• ID Cliente: ").append(pedido.getIdCliente()).append("\n");

        if (cliente != null && cliente.getTelefono() != null && !cliente.getTelefono().isEmpty()) {
            detalles.append("• Teléfono: ").append(cliente.getTelefono()).append("\n");
        }

        detalles.append("\n Detalles del Pedido:\n");
        detalles.append("• Tamaño: ").append(obtenerTamaño(pedido.getTamañoGarrafon())).append("\n");
        detalles.append("• Cantidad: ").append(pedido.getCantidad()).append("\n");
        detalles.append("• Llave: ").append(pedido.getLlave() != null && !pedido.getLlave().isEmpty() ? pedido.getLlave() : "NO").append("\n\n");

        detalles.append(" Tipo de Entrega:\n");
        detalles.append("• ").append(obtenerTipoEntrega(pedido.getFormaEntrega())).append("\n");

        if (pedido.getDireccionEntrega() != null && !pedido.getDireccionEntrega().isEmpty()) {
            detalles.append("• Dirección: ").append(pedido.getDireccionEntrega()).append("\n");
        }

        detalles.append("\n Fecha de Entrega:\n");
        detalles.append("• ").append(formatearFechaParaMostrar(pedido.getFechaHoraEntrega())).append("\n");

        if (pedido.getNotas() != null && !pedido.getNotas().isEmpty()) {
            detalles.append("\n Notas:\n");
            detalles.append("• ").append(pedido.getNotas()).append("\n");
        }

        detalles.append("\n Estado actual: ").append(pedido.getEstado()).append("\n");

        return detalles.toString();
    }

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

    private String crearDetallesPedido(Pedido pedido) {
        StringBuilder detalles = new StringBuilder();

        detalles.append(" Cliente ID: ").append(pedido.getIdCliente()).append("\n\n");
        detalles.append(" Detalles del Pedido:\n");
        detalles.append("• Tamaño: ").append(obtenerTamaño(pedido.getTamañoGarrafon())).append("\n");
        detalles.append("• Cantidad: ").append(pedido.getCantidad()).append("\n");
        detalles.append("• Llave: ").append(pedido.getLlave() != null && !pedido.getLlave().isEmpty() ? pedido.getLlave() : "NO").append("\n\n");

        detalles.append(" Tipo de Entrega:\n");
        detalles.append("• ").append(obtenerTipoEntrega(pedido.getFormaEntrega())).append("\n");

        if (pedido.getDireccionEntrega() != null && !pedido.getDireccionEntrega().isEmpty()) {
            detalles.append("• Dirección: ").append(pedido.getDireccionEntrega()).append("\n");
        }

        detalles.append("\n Fecha de Entrega:\n");
        detalles.append("• ").append(formatearFechaParaMostrar(pedido.getFechaHoraEntrega())).append("\n");

        if (pedido.getNotas() != null && !pedido.getNotas().isEmpty()) {
            detalles.append("\n Notas:\n");
            detalles.append("• ").append(pedido.getNotas()).append("\n");
        }

        detalles.append("\n Estado actual: ").append(pedido.getEstado()).append("\n");

        return detalles.toString();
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

    private void actualizarEstadoPedido(Pedido pedido, String nuevoEstado) {
        Pedido pedidoActualizado = new Pedido();

        pedidoActualizado.setId(pedido.getId());
        pedidoActualizado.setEstado(nuevoEstado);
        pedidoActualizado.setIdCliente(pedido.getIdCliente());
        pedidoActualizado.setFormaEntrega(pedido.getFormaEntrega());
        pedidoActualizado.setTamañoGarrafon(pedido.getTamañoGarrafon());
        pedidoActualizado.setCantidad(pedido.getCantidad());
        pedidoActualizado.setLlave(pedido.getLlave());


        pedidoActualizado.setFechaHoraEntrega(corregirFormatoFecha(pedido.getFechaHoraEntrega()));

        pedidoActualizado.setDireccionEntrega(pedido.getDireccionEntrega());
        pedidoActualizado.setNotas(pedido.getNotas());

        Call<Pedido> call = apiServicio.actualizarPedido(pedido.getId(), pedidoActualizado);

        call.enqueue(new Callback<Pedido>() {
            @Override
            public void onResponse(Call<Pedido> call, Response<Pedido> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), " Pedido #" + pedido.getId() + " actualizado a " + nuevoEstado, Toast.LENGTH_SHORT).show();

                    cargarPedidosPendientes();
                } else {
                    Toast.makeText(getContext(), " Error al actualizar pedido: " + response.code(), Toast.LENGTH_SHORT).show();
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(Call<Pedido> call, Throwable t) {
                Toast.makeText(getContext(), " Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String corregirFormatoFecha(String fechaOriginal) {
        if (fechaOriginal == null || fechaOriginal.isEmpty()) {
            return null;
        }

        try {

            if (fechaOriginal.contains("T")) {
                return fechaOriginal.replace("T", " ");
            }

            return fechaOriginal;
        } catch (Exception e) {
            return fechaOriginal;
        }
    }
}