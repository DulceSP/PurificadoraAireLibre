package com.example.purificadorav1;

import android.os.Bundle;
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
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
public class Pedidos extends Fragment {

    private RadioGroup radioGroupTamaño, radioGroupLlave;
    private RadioButton radio10L, radio20L, radioSi, radioNo;
    private TextView tvQuantity;
    private EditText edtNotas;
    private Button btnSiguiente, btnCancelar, btnAdd, btnDis;
    private int cantidad = 1;
    private String tamañoSeleccionado = "";
    private String llaveSeleccionada = "";

    private PedidoViewModel pedidoViewModel;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_pedidos, container, false);

        pedidoViewModel = new ViewModelProvider(requireActivity()).get(PedidoViewModel.class);
        inicializarVistas(view);
        configurarEventos();

        return view;
    }

    private void inicializarVistas(View view) {
        radioGroupTamaño = view.findViewById(R.id.radioGroupTamaño);
        radioGroupLlave = view.findViewById(R.id.radioGroupLlave);
        radio10L = view.findViewById(R.id.radio10L);
        radio20L = view.findViewById(R.id.radio20L);
        radioSi = view.findViewById(R.id.radioSi);
        radioNo = view.findViewById(R.id.radioNo);
        tvQuantity = view.findViewById(R.id.tvQuantity);
        btnAdd = view.findViewById(R.id.btnAdd);
        btnDis = view.findViewById(R.id.btnDis);
        edtNotas = view.findViewById(R.id.edtNotas);
        btnSiguiente = view.findViewById(R.id.btnSiguiente);
        btnCancelar = view.findViewById(R.id.btnCancelar);
        tvQuantity.setText(String.valueOf(cantidad));

        establecerSeleccionesPorDefecto();
    }

    private void establecerSeleccionesPorDefecto() {
        radio20L.setChecked(false);
        tamañoSeleccionado = "20L";
        radioNo.setChecked(false);
        llaveSeleccionada = "Sin llave";

        validarFormulario();
    }

    private void configurarEventos() {
        radioGroupTamaño.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radio10L) {
                tamañoSeleccionado = "10L";
            } else if (checkedId == R.id.radio20L) {
                tamañoSeleccionado = "20L";
            }
            validarFormulario();
        });

        radioGroupLlave.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioSi) {
                llaveSeleccionada = "SI";
            } else if (checkedId == R.id.radioNo) {
                llaveSeleccionada = "NO";
            }
            validarFormulario();
        });

        btnAdd.setOnClickListener(v -> {
            cantidad++;
            tvQuantity.setText(String.valueOf(cantidad));
            validarFormulario();
        });

        btnDis.setOnClickListener(v -> {
            if (cantidad > 1) {
                cantidad--;
                tvQuantity.setText(String.valueOf(cantidad));
                validarFormulario();
            }
        });

        btnSiguiente.setOnClickListener(v -> {
            if (validarFormulario()) {
                guardarDatosEnViewModel();
                Navigation.findNavController(v).navigate(R.id.pedidosEntregaFragment);
            } else {
                mostrarMensajeFaltante();
            }
        });

        btnCancelar.setOnClickListener(v -> {
            limpiarFormulario();
            requireActivity().onBackPressed();
        });
    }

    private boolean validarFormulario() {
        boolean tamañoValido = !tamañoSeleccionado.isEmpty();
        boolean llaveValida = !llaveSeleccionada.isEmpty();
        boolean cantidadValida = cantidad > 0;

        boolean formularioValido = tamañoValido && llaveValida && cantidadValida;

        btnSiguiente.setEnabled(formularioValido);

        return formularioValido;
    }

    private void mostrarMensajeFaltante() {
        StringBuilder mensaje = new StringBuilder("Faltan campos por completar:\n");

        if (tamañoSeleccionado.isEmpty()) {
            mensaje.append("- Seleccionar tamaño de garrafón\n");
        }
        if (llaveSeleccionada.isEmpty()) {
            mensaje.append("- Indicar si requiere llave\n");
        }
        if (cantidad <= 0) {
            mensaje.append("- La cantidad debe ser mayor a 0\n");
        }

        Toast.makeText(getContext(), mensaje.toString(), Toast.LENGTH_LONG).show();
    }

    private void guardarDatosEnViewModel() {
        String notas = edtNotas.getText().toString().trim();

        pedidoViewModel.setTamañoGarrafon(tamañoSeleccionado);
        pedidoViewModel.setLlave(llaveSeleccionada);
        pedidoViewModel.setCantidad(cantidad);
        pedidoViewModel.setNotas(notas);

    }

    private void limpiarFormulario() {
        radioGroupTamaño.clearCheck();
        radioGroupLlave.clearCheck();

        cantidad = 1;
        tvQuantity.setText("1");
        edtNotas.setText("");
        tamañoSeleccionado = "";
        llaveSeleccionada = "";
        btnSiguiente.setEnabled(false);
    }
}