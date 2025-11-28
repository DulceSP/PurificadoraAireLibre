package com.example.purificadorav1.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.purificadorav1.modelos.Usuario;
import com.google.gson.Gson;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.example.purificadorav1.modelos.Cliente;

public class Sesion {
    private static final String PREF_NAME = "UserSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_DATA = "userData";
    private static final String KEY_CLIENTE_DATA = "clienteData";
    private static final String KEY_TOKEN = "token";

    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    private Context context;

    public Sesion(Context context) {
        this.context = context;
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public void saveUserSession(Usuario usuario, String token) {
        Gson gson = new Gson();
        String userJson = gson.toJson(usuario);

        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USER_DATA, userJson);
        editor.putString(KEY_TOKEN, token);
        editor.apply();
    }

    public void saveClienteData(Cliente cliente) {
        Gson gson = new Gson();
        String clienteJson = gson.toJson(cliente);
        editor.putString(KEY_CLIENTE_DATA, clienteJson);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public Usuario getCurrentUser() {
        Gson gson = new Gson();
        String userJson = sharedPreferences.getString(KEY_USER_DATA, "");
        if (!userJson.isEmpty()) {
            return gson.fromJson(userJson, Usuario.class);
        }
        return null;
    }

    public Cliente getCurrentCliente() {
        Gson gson = new Gson();
        String clienteJson = sharedPreferences.getString(KEY_CLIENTE_DATA, "");
        if (!clienteJson.isEmpty()) {
            return gson.fromJson(clienteJson, Cliente.class);
        }
        return null;
    }

    public String getToken() {
        return sharedPreferences.getString(KEY_TOKEN, "");
    }

    public void logout() {
        editor.clear();
        editor.apply();
    }


}