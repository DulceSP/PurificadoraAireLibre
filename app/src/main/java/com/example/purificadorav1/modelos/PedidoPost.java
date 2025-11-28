package com.example.purificadorav1.modelos;

import com.example.purificadorav1.api.ApiServicio;
import com.example.purificadorav1.api.RetrofitCliente;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class PedidoPost {
    private ApiServicio apiService;

    public PedidoPost() {
        Retrofit retrofit = RetrofitCliente.obtener();
        apiService = retrofit.create(ApiServicio.class);
    }

    public interface PedidoCallback {
        void onSuccess(Pedido pedido);
        void onError(String error);
    }

    public void crearPedido(Pedido pedido, PedidoCallback callback) {
        Call<Pedido> call = apiService.crearPedido(pedido);
        call.enqueue(new Callback<Pedido>() {
            @Override
            public void onResponse(Call<Pedido> call, Response<Pedido> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Pedido pedidoCreado = response.body();
                    callback.onSuccess(pedidoCreado);
                } else {
                    String errorMsg = "Error al crear pedido: ";
                    try {
                        if (response.errorBody() != null) {
                            errorMsg += response.errorBody().string();
                        } else {
                            errorMsg += response.message();
                        }
                    } catch (IOException e) {
                        errorMsg += "Error desconocido";
                    }
                    callback.onError(errorMsg);
                }
            }

            @Override
            public void onFailure(Call<Pedido> call, Throwable t) {
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }
}