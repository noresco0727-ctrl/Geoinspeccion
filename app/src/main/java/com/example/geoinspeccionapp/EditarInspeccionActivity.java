package com.example.geoinspeccionapp;

import android.content.Context;
import android.content.Intent;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

// Pantalla para modificar los datos de una inspección existente.
// Usa DatePicker para elegir fecha sin teclado.
public class EditarInspeccionActivity extends AppCompatActivity {

    private static final String EXTRA_INSPECTION = "extra_inspection";

    private EditText editLugar;
    private EditText editTipo;
    private EditText editFecha;
    private EditText editObservaciones;
    private Inspection inspection;
    private DatabaseHelper databaseHelper;

    public static void start(Context ctx, Inspection inspection) {
        Intent intent = new Intent(ctx, EditarInspeccionActivity.class);
        // La inspeccion viaja completa para precargar los campos de edicion.
        intent.putExtra(EXTRA_INSPECTION, inspection);
        ctx.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_inspeccion);

        inspection = (Inspection) getIntent().getSerializableExtra(EXTRA_INSPECTION);
        if (inspection == null) {
            Toast.makeText(this, "No se encontro la inspeccion", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        databaseHelper = new DatabaseHelper(this);
        editLugar = findViewById(R.id.editLugar);
        editTipo = findViewById(R.id.editTipo);
        editFecha = findViewById(R.id.editFecha);
        editObservaciones = findViewById(R.id.editObservaciones);
        Button btnActualizar = findViewById(R.id.btnActualizar);

        editLugar.setText(inspection.lugar);
        editTipo.setText(inspection.tipo);
        editFecha.setText(inspection.fecha);
        editObservaciones.setText(inspection.observaciones);

        editFecha.setFocusable(false);
        editFecha.setOnClickListener(v -> mostrarDatePicker(editFecha));
        btnActualizar.setOnClickListener(v -> actualizarInspeccion());
    }

    private void actualizarInspeccion() {
        String lugar = editLugar.getText().toString().trim();
        String tipo = editTipo.getText().toString().trim();
        String fecha = editFecha.getText().toString().trim();
        String observaciones = editObservaciones.getText().toString().trim();

        if (TextUtils.isEmpty(lugar) || TextUtils.isEmpty(tipo) || TextUtils.isEmpty(fecha)) {
            Toast.makeText(this, "Completa lugar, tipo y fecha", Toast.LENGTH_SHORT).show();
            return;
        }

        inspection.lugar = lugar;
        inspection.tipo = tipo;
        inspection.fecha = fecha;
        inspection.observaciones = observaciones;

        // Operacion UPDATE del CRUD: persiste los cambios sobre el mismo id.
        databaseHelper.updateInspection(inspection);
        Toast.makeText(this, "Inspeccion actualizada", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void mostrarDatePicker(EditText target) {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dp = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    String fechaSel = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    target.setText(fechaSel);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH));
        dp.show();
    }
}
