package com.example.purificadorav1;

import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import com.example.purificadorav1.api.ApiServicio;
import com.example.purificadorav1.api.RetrofitCliente;
import com.example.purificadorav1.modelos.Empleado;
import com.example.purificadorav1.modelos.IncidenciaRequest;
import com.example.purificadorav1.modelos.IncidenciaResponse;
import com.example.purificadorav1.modelos.Pedido;
import com.example.purificadorav1.modelos.Usuario;
import com.example.purificadorav1.utils.Sesion;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Incidentes extends Fragment {

    private TextView textOrdenId, textLlave, textCantidad, textFecha, textDireccion, textNotas;
    private RadioGroup radioGroupIncidentes;
    private RadioButton radioNoEstaba, radioRechazo, radioDireccionEquivocada, radioOtra;
    private EditText editTextOtraDescripcion;
    private Button btnCancelar, btnEnviar;

    private int pedidoId;
    private int clienteId;
    private String clienteNombre;

    interface EmpleadoCallback {
        void onEmpleadoObtenido(int empleadoId);
        void onError(String mensaje);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_reporte_incidencias, container, false);
        initViews(view);
        obtenerDatosBundle();
        configurarListeners();
        return view;
    }

    private void initViews(View view) {
        textOrdenId = view.findViewById(R.id.textOrdenId);
        textLlave = view.findViewById(R.id.textLlave);
        textCantidad = view.findViewById(R.id.textCantidad);
        textFecha = view.findViewById(R.id.textFecha);
        textDireccion = view.findViewById(R.id.textDireccion);
        textNotas = view.findViewById(R.id.textNotas);

        radioGroupIncidentes = view.findViewById(R.id.radioGroupIncidentes);
        radioNoEstaba = view.findViewById(R.id.radioNoEstaba);
        radioRechazo = view.findViewById(R.id.radioRechazo);
        radioDireccionEquivocada = view.findViewById(R.id.radioDireccionEquivocada);
        radioOtra = view.findViewById(R.id.radioOtra);

        editTextOtraDescripcion = view.findViewById(R.id.editTextOtraDescripcion);
        btnCancelar = view.findViewById(R.id.btnCancelar);
        btnEnviar = view.findViewById(R.id.btnEnviar);
    }

    private void obtenerDatosBundle() {
        Bundle args = getArguments();
        if (args != null) {
            pedidoId = args.getInt("pedido_id", -1);
            clienteId = args.getInt("cliente_id", -1);
            clienteNombre = args.getString("cliente_nombre", "");
            String tamañoGarrafon = args.getString("tamaño_garrafon");
            int cantidad = args.getInt("cantidad", 0);
            String llave = args.getString("llave");
            String formaEntrega = args.getString("forma_entrega");
            String direccionEntrega = args.getString("direccion_entrega");
            String fechaEntrega = args.getString("fecha_entrega");
            String notas = args.getString("notas");
            String estado = args.getString("estado");

            mostrarDatosPedido(pedidoId, llave, cantidad, fechaEntrega, direccionEntrega, notas);
        } else {
            Toast.makeText(getContext(), "Error: No se recibieron datos del pedido", Toast.LENGTH_SHORT).show();
        }
    }

    private void mostrarDatosPedido(int pedidoId, String llave, int cantidad, String fechaEntrega, String direccionEntrega, String notas) {
        textOrdenId.setText("#" + String.format("%04d", pedidoId));
        String textoLlave = (llave != null && !llave.isEmpty() && !llave.equalsIgnoreCase("NO")) ? "Sí" : "No";
        textLlave.setText(textoLlave);
        textCantidad.setText(String.valueOf(cantidad));

        String fechaFormateada = formatearFecha(fechaEntrega);
        textFecha.setText(fechaFormateada);

        if (direccionEntrega != null && !direccionEntrega.isEmpty()) {
            textDireccion.setText(direccionEntrega);
        } else {
            textDireccion.setText("No especificada");
        }

        if (notas != null && !notas.isEmpty()) {
            textNotas.setText(notas);
        } else {
            textNotas.setText("Sin notas");
        }
    }

    private String formatearFecha(String fechaOriginal) {
        if (fechaOriginal == null || fechaOriginal.isEmpty()) {
            return "No especificada";
        }
        try {
            if (fechaOriginal.contains("T")) {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault());
                Date date = inputFormat.parse(fechaOriginal);
                return outputFormat.format(date);
            } else {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault());
                Date date = inputFormat.parse(fechaOriginal);
                return outputFormat.format(date);
            }
        } catch (Exception e) {
            return fechaOriginal;
        }
    }

    private void configurarListeners() {
        radioGroupIncidentes.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.radioOtra) {
                    editTextOtraDescripcion.setVisibility(View.VISIBLE);
                } else {
                    editTextOtraDescripcion.setVisibility(View.GONE);
                    editTextOtraDescripcion.setText("");
                }
            }
        });

        btnCancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (getFragmentManager() != null) {
                    getFragmentManager().popBackStack();
                }
            }
        });

        btnEnviar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnEnviar.setEnabled(false);
                btnEnviar.setText("Enviando...");

                enviarReporte();

                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (btnEnviar != null) {
                            btnEnviar.setEnabled(true);
                            btnEnviar.setText("Enviar");
                        }
                    }
                }, 5000);
            }
        });
    }

    private void enviarReporte() {
        int selectedId = radioGroupIncidentes.getCheckedRadioButtonId();

        if (selectedId == -1) {
            Toast.makeText(getContext(), "Por favor, selecciona un tipo de incidente", Toast.LENGTH_SHORT).show();
            rehabilitarBoton();
            return;
        }
        final String tipoIncidencia = obtenerTipoIncidenciaDesdeRadio(selectedId);

        String descripcionTemp = obtenerDescripcionIncidente(selectedId);
        if (selectedId == R.id.radioOtra) {
            String descripcionOtra = editTextOtraDescripcion.getText().toString().trim();
            if (descripcionOtra.isEmpty()) {
                Toast.makeText(getContext(), "Por favor, describe el incidente", Toast.LENGTH_SHORT).show();
                rehabilitarBoton();
                return;
            }
            descripcionTemp = descripcionOtra;
        }

        final String descripcionFinal = descripcionTemp;


        obtenerIdEmpleadoLogueado(new EmpleadoCallback() {
            @Override
            public void onEmpleadoObtenido(int empleadoId) {
                enviarReporteAlServidor(tipoIncidencia, descripcionFinal, empleadoId);
            }

            @Override
            public void onError(String mensaje) {
                Toast.makeText(getContext(), mensaje, Toast.LENGTH_LONG).show();
                rehabilitarBoton();
            }
        });
    }

    private String obtenerTipoIncidenciaDesdeRadio(int selectedId) {
        if (selectedId == R.id.radioNoEstaba) {
            return "cliente_ausente";
        } else if (selectedId == R.id.radioRechazo) {
            return "otro";
        } else if (selectedId == R.id.radioDireccionEquivocada) {
            return "direccion_incorrecta";
        } else if (selectedId == R.id.radioOtra) {
            return "otro";
        }
        return "otro";
    }

    private String obtenerDescripcionIncidente(int selectedId) {
        if (selectedId == R.id.radioNoEstaba) {
            return "Cliente no estaba en el domicilio al momento de la entrega";
        } else if (selectedId == R.id.radioRechazo) {
            return "Cliente rechazó el pedido al momento de la entrega";
        } else if (selectedId == R.id.radioDireccionEquivocada) {
            return "Dirección incorrecta o no existe";
        } else if (selectedId == R.id.radioOtra) {
            return editTextOtraDescripcion.getText().toString().trim();
        }
        return "Incidente no especificado";
    }

    private void obtenerIdEmpleadoLogueado(EmpleadoCallback callback) {
        if (getContext() != null) {
            Sesion sessionManager = new Sesion(getContext());
            Usuario usuario = sessionManager.getCurrentUser();

            if (usuario != null && usuario.esEmpleado()) {
                int usuarioId = usuario.getId();

                ApiServicio apiServicio = RetrofitCliente.obtener().create(ApiServicio.class);
                Call<List<Empleado>> call = apiServicio.obtenerTodosEmpleados();

                call.enqueue(new Callback<List<Empleado>>() {
                    @Override
                    public void onResponse(Call<List<Empleado>> call, Response<List<Empleado>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            for (Empleado empleado : response.body()) {
                                if (empleado.getIdUsuario() == usuarioId) {
                                    callback.onEmpleadoObtenido(empleado.getId());
                                    return;
                                }
                            }
                            callback.onError("No se encontró información del empleado");
                        } else {
                            callback.onError("Error al obtener empleados");
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Empleado>> call, Throwable t) {
                        callback.onError("Error de conexión: " + t.getMessage());
                    }
                });
            } else {
                callback.onError("Usuario no es empleado o no está logueado");
            }
        } else {
            callback.onError("Contexto nulo");
        }
    }

    private void crearIncidencia(String tipoIncidencia, String descripcion, int empleadoId) {
        String fechaHoraActual = obtenerFechaHoraActual();
        IncidenciaRequest incidenciaRequest = new IncidenciaRequest(
                pedidoId,
                empleadoId,
                tipoIncidencia,
                descripcion,
                fechaHoraActual
        );

        Toast.makeText(getContext(), "Enviando reporte...", Toast.LENGTH_SHORT).show();

        ApiServicio apiServicio = RetrofitCliente.obtener().create(ApiServicio.class);
        Call<IncidenciaResponse> call = apiServicio.crearIncidencia(incidenciaRequest);

        call.enqueue(new Callback<IncidenciaResponse>() {
            @Override
            public void onResponse(Call<IncidenciaResponse> call, Response<IncidenciaResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    IncidenciaResponse incidenciaResponse = response.body();
                    if (response.isSuccessful() && incidenciaResponse.getId() > 0) {
                        actualizarPedidoACancelado();

                    } else {
                        actualizarPedidoACancelado();
                    }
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
                    Toast.makeText(getContext(), errorMsg, Toast.LENGTH_LONG).show();
                    rehabilitarBoton();
                }
            }

            @Override
            public void onFailure(Call<IncidenciaResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
                rehabilitarBoton();
            }
        });
    }

    private void enviarReporteAlServidor(String tipoIncidencia, String descripcion, int empleadoId) {
        crearIncidencia(tipoIncidencia, descripcion, empleadoId);
    }

    private void actualizarPedidoACancelado() {
        ApiServicio apiServicio = RetrofitCliente.obtener().create(ApiServicio.class);
        Call<List<Pedido>> callObtener = apiServicio.obtenerTodosPedidos();

        callObtener.enqueue(new Callback<List<Pedido>>() {
            @Override
            public void onResponse(Call<List<Pedido>> call, Response<List<Pedido>> response) {

                if (response.isSuccessful() && response.body() != null) {

                    Pedido pedidoOriginal = null;
                    for (Pedido pedido : response.body()) {
                        if (pedido.getId() == pedidoId) {
                            pedidoOriginal = pedido;
                            break;
                        }
                    }

                    if (pedidoOriginal != null) {
                        actualizarPedidoDirecto(pedidoOriginal);
                    } else {
                        Toast.makeText(getContext(), "Error: Pedido no encontrado", Toast.LENGTH_LONG).show();
                        rehabilitarBoton();
                    }
                } else {
                    Toast.makeText(getContext(), "Error al obtener pedido", Toast.LENGTH_LONG).show();
                    rehabilitarBoton();
                }
            }

            @Override
            public void onFailure(Call<List<Pedido>> call, Throwable t) {
                Toast.makeText(getContext(), "Error de conexión", Toast.LENGTH_LONG).show();
                rehabilitarBoton();
            }
        });
    }

    private void actualizarPedidoDirecto(Pedido pedidoOriginal) {
        Pedido pedidoActualizado = new Pedido();

        pedidoActualizado.setId(pedidoOriginal.getId());
        pedidoActualizado.setEstado("cancelado");
        pedidoActualizado.setIdCliente(pedidoOriginal.getIdCliente());
        pedidoActualizado.setFormaEntrega(pedidoOriginal.getFormaEntrega());
        pedidoActualizado.setTamañoGarrafon(pedidoOriginal.getTamañoGarrafon());
        pedidoActualizado.setCantidad(pedidoOriginal.getCantidad());
        pedidoActualizado.setLlave(pedidoOriginal.getLlave());
        pedidoActualizado.setFechaHoraEntrega(corregirFormatoFecha(pedidoOriginal.getFechaHoraEntrega()));
        pedidoActualizado.setDireccionEntrega(pedidoOriginal.getDireccionEntrega());
        String notasActuales = pedidoOriginal.getNotas() != null ? pedidoOriginal.getNotas() + "\n" : "";
        String incidenteSeleccionado = obtenerIncidenteSeleccionadoTexto();
        pedidoActualizado.setNotas(notasActuales + "INCIDENTE: " + incidenteSeleccionado + " - " + obtenerFechaHoraActual());

        ApiServicio apiServicio = RetrofitCliente.obtener().create(ApiServicio.class);
        Call<Pedido> call = apiServicio.actualizarPedido(pedidoId, pedidoActualizado);

        call.enqueue(new Callback<Pedido>() {
            @Override
            public void onResponse(Call<Pedido> call, Response<Pedido> response) {

                if (response.isSuccessful()) {
                    mostrarMensajeExitoYRegresar();
                } else {
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            Toast.makeText(getContext(), "Error del servidor: " + errorBody, Toast.LENGTH_LONG).show();
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                    rehabilitarBoton();
                }
            }

            @Override
            public void onFailure(Call<Pedido> call, Throwable t) {
                Toast.makeText(getContext(), " Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                rehabilitarBoton();
            }
        });
    }

    private void mostrarMensajeExitoYRegresar() {
        String mensaje = "Reporte enviado exitosamente\n" +
                " Pedido #" + pedidoId + " cancelado";
        Toast.makeText(getContext(), mensaje, Toast.LENGTH_LONG).show();
        if (btnEnviar != null) {
            btnEnviar.setEnabled(false);
            btnEnviar.setText("Reporte Enviado");
        }

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                regresarAPedidosLocal();
            }
        }, 1500);
    }

    private void regresarAPedidosLocal() {
        if (isAdded() && getActivity() != null) {
            requireActivity().getSupportFragmentManager().popBackStack();
        } else {
        }
    }

    private void rehabilitarBoton() {
        if (btnEnviar != null) {
            btnEnviar.setEnabled(true);
            btnEnviar.setText("Enviar");
        }
    }

    private String obtenerFechaHoraActual() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    private String obtenerIncidenteSeleccionadoTexto() {
        int selectedId = radioGroupIncidentes.getCheckedRadioButtonId();
        if (selectedId == R.id.radioNoEstaba) {
            return "Cliente no estaba en el domicilio";
        } else if (selectedId == R.id.radioRechazo) {
            return "Cliente rechazó el pedido";
        } else if (selectedId == R.id.radioDireccionEquivocada) {
            return "Dirección equivocada o no existe";
        } else if (selectedId == R.id.radioOtra) {
            return editTextOtraDescripcion.getText().toString().trim();
        }
        return "Incidente no especificado";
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