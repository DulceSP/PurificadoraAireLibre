package com.example.purificadorav1;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.purificadorav1.modelos.Usuario;
import com.example.purificadorav1.utils.Sesion;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import java.util.HashSet;
import java.util.Set;


public class MainActivity extends AppCompatActivity {

    private NavController navController;
    private AppBarConfiguration appBarConfiguration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupNavigation();
    }

    private void setupNavigation() {

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);

        navController = navHostFragment.getNavController();

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        Sesion session = new Sesion(this);
        Usuario usuario = session.getCurrentUser();

        if (usuario != null) {

            if (usuario.esCliente()) {
                bottomNav.getMenu().clear();
                bottomNav.inflateMenu(R.menu.bottom_navigation_menu_cliente);

            } else if (usuario.esEmpleado()) {
                bottomNav.getMenu().clear();
                bottomNav.inflateMenu(R.menu.bottom_navigation_menu_empleado);

            } else if (usuario.esRepartidor()) {
                bottomNav.getMenu().clear();
                bottomNav.inflateMenu(R.menu.bottom_navigation_menu_repartidor);

            }
        }

        NavigationUI.setupWithNavController(bottomNav, navController);
    }


    @Override
    public boolean onSupportNavigateUp() {
        return NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }
}