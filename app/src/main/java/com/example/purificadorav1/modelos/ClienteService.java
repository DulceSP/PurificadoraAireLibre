package com.example.purificadorav1.modelos;

import com.example.purificadorav1.api.ApiServicio;
import com.example.purificadorav1.api.RetrofitCliente;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class ClienteService {
    private ApiServicio apiService;

    public ClienteService() {
        Retrofit retrofit = RetrofitCliente.obtener();
        apiService = retrofit.create(ApiServicio.class);
    }

    public interface ClienteCallback {
        void onSuccess(Cliente cliente);
        void onError(String error);
    }

    public void obtenerCliente(int idCliente, ClienteCallback callback) {
        Call<List<Cliente>> call = apiService.obtenerCliente(idCliente);
        call.enqueue(new Callback<List<Cliente>>() {
            @Override
            public void onResponse(Call<List<Cliente>> call, Response<List<Cliente>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    Cliente cliente = response.body().get(0);
                    callback.onSuccess(cliente);
                } else {
                    String errorMsg = "Error al obtener cliente: ";
                    if (response.code() == 404) {
                        errorMsg += "Cliente no encontrado";
                    } else {
                        errorMsg += response.message();
                    }
                    callback.onError(errorMsg);
                }
            }

            @Override
            public void onFailure(Call<List<Cliente>> call, Throwable t) {
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }
}