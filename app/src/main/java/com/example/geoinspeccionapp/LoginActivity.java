package com.example.geoinspeccionapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

// Pantalla de autenticación: permite ir al menú principal o registrarse.
public class LoginActivity extends AppCompatActivity {

    Button btnIngresar;
    Button btnRegistro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Layout con los campos de usuario/contraseña y acciones.
        setContentView(R.layout.activity_login);

        btnIngresar = findViewById(R.id.btnIngresar);
        btnRegistro = findViewById(R.id.btnRegistro);

        // Lleva al menú principal (aquí se asume login exitoso solo con click).
        btnIngresar.setOnClickListener(v -> {

            Intent intent = new Intent(
                    LoginActivity.this,
                    MenuPrincipalActivity.class
            );

            startActivity(intent);

        });

        // Lleva al formulario de registro.
        btnRegistro.setOnClickListener(v -> {

            Intent intent = new Intent(
                    LoginActivity.this,
                    RegistroActivity.class
            );

            startActivity(intent);

        });

    }
}
