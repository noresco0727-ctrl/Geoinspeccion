package com.example.geoinspeccionapp;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

// Lista las inspecciones guardadas; ahora incluye busqueda rapida y filtros avanzados.
public class HistorialActivity extends AppCompatActivity {

    private RecyclerView recyclerInspecciones;
    private EditText editBusqueda;
    private EditText editFiltroFecha;
    private EditText editFiltroTipo;
    private EditText editFiltroLugar;
    private Button btnLimpiarFiltros;

    private DatabaseHelper databaseHelper;
    private List<Inspection> allInspections = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);

        recyclerInspecciones = findViewById(R.id.recyclerInspecciones);
        recyclerInspecciones.setLayoutManager(new LinearLayoutManager(this));

        editBusqueda = findViewById(R.id.editBusqueda);
        editFiltroFecha = findViewById(R.id.editFiltroFecha);
        editFiltroTipo = findViewById(R.id.editFiltroTipo);
        editFiltroLugar = findViewById(R.id.editFiltroLugar);
        btnLimpiarFiltros = findViewById(R.id.btnLimpiarFiltros);

        // Instancia unica para consultar la base cada vez que se abra el historial.
        databaseHelper = new DatabaseHelper(this);

        editFiltroFecha.setFocusable(false);
        editFiltroFecha.setOnClickListener(v -> mostrarDatePicker());

        TextWatcher filterWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };

        editBusqueda.addTextChangedListener(filterWatcher);
        editFiltroFecha.addTextChangedListener(filterWatcher);
        editFiltroTipo.addTextChangedListener(filterWatcher);
        editFiltroLugar.addTextChangedListener(filterWatcher);

        btnLimpiarFiltros.setOnClickListener(v -> {
            editBusqueda.setText("");
            editFiltroFecha.setText("");
            editFiltroTipo.setText("");
            editFiltroLugar.setText("");
            applyFilters();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Operacion READ del CRUD: obtiene todos los registros persistidos.
        allInspections = databaseHelper.getAllInspections();
        applyFilters();
    }

    private void applyFilters() {
        String keyword = safeText(editBusqueda).toLowerCase(Locale.ROOT);
        String fecha = safeText(editFiltroFecha).toLowerCase(Locale.ROOT);
        String tipo = safeText(editFiltroTipo).toLowerCase(Locale.ROOT);
        String lugar = safeText(editFiltroLugar).toLowerCase(Locale.ROOT);

        List<Inspection> filtered = new ArrayList<>();

        for (Inspection inspection : allInspections) {
            String searchableText = (
                    inspection.lugar + " "
                            + inspection.tipo + " "
                            + inspection.fecha + " "
                            + inspection.observaciones + " "
                            + inspection.ubicacion
            ).toLowerCase(Locale.ROOT);

            boolean matchesKeyword = keyword.isEmpty() || searchableText.contains(keyword);
            boolean matchesFecha = fecha.isEmpty() || inspection.fecha.toLowerCase(Locale.ROOT).contains(fecha);
            boolean matchesTipo = tipo.isEmpty() || inspection.tipo.toLowerCase(Locale.ROOT).contains(tipo);
            boolean matchesLugar = lugar.isEmpty() || inspection.lugar.toLowerCase(Locale.ROOT).contains(lugar);

            if (matchesKeyword && matchesFecha && matchesTipo && matchesLugar) {
                filtered.add(inspection);
            }
        }

        recyclerInspecciones.setAdapter(new InspeccionAdapter(this, filtered, inspection ->
                DetalleInspeccionActivity.start(this, inspection)
        ));
    }

    private String safeText(EditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private void mostrarDatePicker() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dp = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    String fechaSel = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    editFiltroFecha.setText(fechaSel);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH));
        dp.show();
    }
}
