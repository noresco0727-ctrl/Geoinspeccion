package com.example.geoinspeccionapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

// Pantalla de inicio tras el login: accesos rápidos a las principales funciones.
public class MenuPrincipalActivity extends AppCompatActivity {

    Button btnNuevaInspeccion;
    Button btnHistorial;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_principal);

        btnNuevaInspeccion = findViewById(R.id.btnNueva);
        btnHistorial = findViewById(R.id.btnHistorial);

        // Abre el formulario para crear una nueva inspección.
        btnNuevaInspeccion.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MenuPrincipalActivity.this,
                    NuevaInspeccionActivity.class
            );

            startActivity(intent);

        });

        // Abre el historial de inspecciones.
        btnHistorial.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MenuPrincipalActivity.this,
                    HistorialActivity.class
            );

            startActivity(intent);

        });
    }
}
