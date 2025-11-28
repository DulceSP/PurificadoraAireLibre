package com.example.purificadorav1.api;

import com.example.purificadorav1.modelos.ActualizarClienteRequest;
import com.example.purificadorav1.modelos.ActualizarClienteResponse;
import com.example.purificadorav1.modelos.Cliente;
import com.example.purificadorav1.modelos.ClienteUpdate;
import com.example.purificadorav1.modelos.Empleado;
import com.example.purificadorav1.modelos.Incidencia;
import com.example.purificadorav1.modelos.IncidenciaRequest;
import com.example.purificadorav1.modelos.IncidenciaResponse;
import com.example.purificadorav1.modelos.LoginRequest;
import com.example.purificadorav1.modelos.LoginResponse;
import com.example.purificadorav1.modelos.Pedido;
import com.example.purificadorav1.modelos.RegistroRequest;
import com.example.purificadorav1.modelos.RegistroResponse;
import com.example.purificadorav1.modelos.UsuarioResponse;
import com.example.purificadorav1.modelos.UsuarioUpdate;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.*;

public interface ApiServicio {

    @GET("api/v1/usuarios")
    Call<List<LoginResponse>> login(
            @Query("user") String user,
            @Query("password") String password
    );

    @POST("api/v1/usuarios")
    Call<RegistroResponse> registrarUsuario(@Body RegistroRequest registroRequest);

    @GET("api/v1/clientes")
    Call<List<Cliente>> obtenerClientePorUsuario(@Query("idUsuario") int idUsuario);

    @GET("api/v1/pedidos")
    Call<List<Pedido>> obtenerTodosPedidos();

    @POST("api/v1/pedidos")
    Call<Pedido> crearPedido(@Body Pedido pedido);

    @PUT("api/v1/pedidos/{pedidoId}")
    Call<Pedido> actualizarPedido(@Path("pedidoId") int pedidoId, @Body Pedido pedido);
    @GET("api/v1/clientes")
    Call<List<Cliente>> obtenerCliente(@Query("id") int clienteId);

    @PUT("api/v1/clientes/{clienteId}")
    Call<ActualizarClienteResponse> actualizarCliente(
            @Path("clienteId") int clienteId,
            @Body ActualizarClienteRequest clienteRequest
    );

    @POST("api/v1/incidencias")
    Call<IncidenciaResponse> crearIncidencia(@Body IncidenciaRequest incidenciaRequest);

    @PUT("api/v1/incidencias/{incidenciaId}")
    Call<IncidenciaResponse> actualizarIncidencia(
            @Path("incidenciaId") int incidenciaId,
            @Body IncidenciaRequest incidenciaRequest
    );

    @GET("api/v1/empleados")
    Call<List<Empleado>> obtenerTodosEmpleados();

    @PUT("api/v1/usuarios/{id}")
    Call<UsuarioResponse> actualizarUsuario(
            @Path("id") int usuarioId,
            @Body UsuarioUpdate usuarioUpdate
    );



}
