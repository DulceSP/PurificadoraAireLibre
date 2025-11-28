package com.example.purificadorav1.api;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitCliente {
    private static Retrofit instancia;

    public static Retrofit obtener(){
        if (instancia == null){
            HttpLoggingInterceptor log = new HttpLoggingInterceptor();
            log.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient cliente = new OkHttpClient.Builder()
                    .addInterceptor(log)
                    .build();

            instancia = new Retrofit.Builder()

                    .baseUrl("http://192.168.5.147:8000/")
                    //.baseUrl("http://192.168.17.22:8000/")
                    //.baseUrl("http://172.16.25.38:8000/")
                    //.baseUrl("http://10.98.207.9:8000/")
                    .client(cliente)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return instancia;
    }
}
