package com.example.geoinspeccionapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

// Pantalla inicial que muestra el logo unos segundos y redirige al login.
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Carga la vista con el degradado y el logo central.
        setContentView(R.layout.activity_splash);

        // Retrae 2 segundos para que se alcance a ver el splash y luego abre el login.
        new Handler().postDelayed(() -> {

            Intent intent = new Intent(
                    SplashActivity.this,
                    LoginActivity.class
            );

            startActivity(intent);
            finish(); // Cierra el splash para que no quede en el back stack.

        }, 2000);
    }
}
