package com.example.geoinspeccionapp;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

// Formulario de registro de usuario.
public class RegistroActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);
        // Aquí se podrían leer los campos y enviarlos a un backend; de momento solo es visual.
    }
}
