package com.example.geoinspeccionapp;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.app.DatePickerDialog;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.UUID;

// Formulario para capturar una nueva inspeccion y acciones de camara/ubicacion.
// Incluye: date picker, toma de foto, captura de ubicacion y guardado local.
public class NuevaInspeccionActivity extends AppCompatActivity {

    private static final int REQ_CAMERA = 1001;
    private static final int REQ_LOCATION = 1002;

    private Button btnUbicacion;
    private Button btnFoto;
    private Button btnGuardar;

    private EditText editLugar;
    private EditText editTipo;
    private EditText editFecha;
    private EditText editObservaciones;
    private TextView txtUbicacion;
    private ImageView imagePreview;

    private LocationManager locationManager;
    private DatabaseHelper databaseHelper;
    private String ultimaUbicacion = "";
    private Bitmap fotoCapturada;
    private String imagePath = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nueva_inspeccion);

        btnUbicacion = findViewById(R.id.btnUbicacion);
        btnFoto = findViewById(R.id.btnFoto);
        btnGuardar = findViewById(R.id.btnGuardar);

        editLugar = findViewById(R.id.editLugar);
        editTipo = findViewById(R.id.editTipo);
        editFecha = findViewById(R.id.editFecha);
        editObservaciones = findViewById(R.id.editObservaciones);
        txtUbicacion = findViewById(R.id.txtUbicacion);
        imagePreview = findViewById(R.id.imagePreview);

        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        // Punto de acceso a SQLite para registrar nuevas inspecciones.
        databaseHelper = new DatabaseHelper(this);

        btnFoto.setOnClickListener(v -> lanzarCamara());
        btnUbicacion.setOnClickListener(v -> solicitarUbicacion());
        btnGuardar.setOnClickListener(v -> guardarInspeccion());
        editFecha.setOnClickListener(v -> mostrarDatePicker());
        editFecha.setFocusable(false);
    }

    // Guarda una inspeccion nueva dentro de SQLite.
    private void guardarInspeccion() {
        String lugar = editLugar.getText().toString().trim();
        String tipo = editTipo.getText().toString().trim();
        String fecha = editFecha.getText().toString().trim();
        String obs = editObservaciones.getText().toString().trim();
        String ubic = ultimaUbicacion == null ? "" : ultimaUbicacion;

        if (TextUtils.isEmpty(lugar) || TextUtils.isEmpty(tipo) || TextUtils.isEmpty(fecha)) {
            Toast.makeText(this, "Completa lugar, tipo y fecha", Toast.LENGTH_SHORT).show();
            return;
        }

        Inspection inspection = new Inspection(
                UUID.randomUUID().toString(),
                lugar,
                tipo,
                fecha,
                obs,
                ubic,
                imagePath
        );
        // Operacion CREATE del CRUD: inserta la nueva inspeccion en la tabla.
        databaseHelper.insertInspection(inspection);

        Toast.makeText(this, "Inspeccion guardada", Toast.LENGTH_SHORT).show();
        finish();
    }

    // --- Camara ---
    private void lanzarCamara() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQ_CAMERA);
            return;
        }
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(intent, REQ_CAMERA);
        }
    }

    // --- Ubicacion ---
    private void solicitarUbicacion() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQ_LOCATION);
            return;
        }
        try {
            locationManager.requestSingleUpdate(LocationManager.GPS_PROVIDER, locationListener, null);
            // Intento inmediato con ultima ubicacion conocida como respaldo
            setLastKnownLocation();
            Toast.makeText(this, "Obteniendo ubicacion...", Toast.LENGTH_SHORT).show();
        } catch (SecurityException e) {
            Toast.makeText(this, "Permiso de ubicacion no concedido", Toast.LENGTH_SHORT).show();
        }
    }

    private final LocationListener locationListener = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location location) {
            ultimaUbicacion = "Lat: " + location.getLatitude() + " | Lon: " + location.getLongitude();
            txtUbicacion.setText("Ubicacion: " + ultimaUbicacion);
            Toast.makeText(NuevaInspeccionActivity.this, "Ubicacion: " + ultimaUbicacion, Toast.LENGTH_LONG).show();
        }
    };

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_CAMERA && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            lanzarCamara();
        }
        if (requestCode == REQ_LOCATION && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            solicitarUbicacion();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_CAMERA && resultCode == Activity.RESULT_OK && data != null) {
            fotoCapturada = (Bitmap) data.getExtras().get("data");
            Toast.makeText(this, "Foto capturada (miniatura)", Toast.LENGTH_SHORT).show();
            // Guarda la miniatura en cache para reutilizarla.
            saveThumbnailToCache();
        }
    }

    // Toma la última ubicación conocida como respaldo cuando no llega el update rápido.
    private void setLastKnownLocation() {
        try {
            Location last = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (last == null) {
                last = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            }
            if (last != null) {
                ultimaUbicacion = "Lat: " + last.getLatitude() + " | Lon: " + last.getLongitude();
                txtUbicacion.setText("Ubicacion: " + ultimaUbicacion);
            }
        } catch (SecurityException ignored) {
        }
    }

    private void saveThumbnailToCache() {
        if (fotoCapturada == null) return;
        try {
            File file = new File(getCacheDir(), "inspeccion_" + UUID.randomUUID() + ".jpg");
            FileOutputStream fos = new FileOutputStream(file);
            fotoCapturada.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.close();
            imagePath = file.getAbsolutePath();
            imagePreview.setImageBitmap(BitmapFactory.decodeFile(imagePath));
        } catch (IOException e) {
            Toast.makeText(this, "No se pudo guardar la foto", Toast.LENGTH_SHORT).show();
        }
    }

    private void mostrarDatePicker() {
        Calendar cal = Calendar.getInstance();
        // Selector simple de fecha para evitar digitacion manual y errores de formato.
        DatePickerDialog dp = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    String fechaSel = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    editFecha.setText(fechaSel);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH));
        dp.show();
    }
}
