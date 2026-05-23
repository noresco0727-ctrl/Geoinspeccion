package com.example.geoinspeccionapp;

import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

// Muestra la informacion de una inspeccion y permite editarla, eliminarla o compartirla.
// Genera un PDF con texto e imagen escalada y lo comparte via FileProvider.
public class DetalleInspeccionActivity extends AppCompatActivity {

    private static final String EXTRA_INSPECTION = "extra_inspection";

    Button btnEditar;
    Button btnEliminar;
    Button btnCompartir;

    TextView txtLugar;
    TextView txtFecha;
    TextView txtObservaciones;
    ImageView imageDetalle;

    Inspection inspection;
    DatabaseHelper databaseHelper;

    public static void start(Context ctx, Inspection inspection) {
        Intent intent = new Intent(ctx, DetalleInspeccionActivity.class);
        intent.putExtra(EXTRA_INSPECTION, inspection);
        ctx.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_inspeccion);

        inspection = (Inspection) getIntent().getSerializableExtra(EXTRA_INSPECTION);
        if (inspection == null) {
            Toast.makeText(this, "Sin datos", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Se usa para borrar y volver a consultar el registro actual desde SQLite.
        databaseHelper = new DatabaseHelper(this);

        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);
        btnCompartir = findViewById(R.id.btnCompartir);

        txtLugar = findViewById(R.id.txtLugar);
        txtFecha = findViewById(R.id.txtFecha);
        txtObservaciones = findViewById(R.id.txtObservaciones);
        imageDetalle = findViewById(R.id.imageDetalle);

        bindInspection();

        btnEditar.setOnClickListener(v -> {
            EditarInspeccionActivity.start(DetalleInspeccionActivity.this, inspection);
        });

        // Eliminar: borra de la lista y cierra.
        btnEliminar.setOnClickListener(v -> {
            databaseHelper.deleteInspection(inspection.id);
            Toast.makeText(this, "Inspeccion eliminada", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnCompartir.setOnClickListener(v -> generarYCompartirPdf());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (inspection != null && databaseHelper != null) {
            // Vuelve a leer la inspeccion por si fue modificada en la pantalla de edicion.
            Inspection updatedInspection = databaseHelper.getInspectionById(inspection.id);
            if (updatedInspection != null) {
                inspection = updatedInspection;
                bindInspection();
            }
        }
    }

    private void bindInspection() {
        // Lleva los datos del modelo a la interfaz para mostrar el detalle actual.
        txtLugar.setText("Lugar: " + inspection.lugar);
        String ubic = (inspection.ubicacion == null || inspection.ubicacion.isEmpty()) ? "--" : inspection.ubicacion;
        txtFecha.setText("Fecha: " + inspection.fecha + " | Ubicacion: " + ubic);
        txtObservaciones.setText("Observaciones: " + inspection.observaciones);

        if (inspection.imagePath != null && !inspection.imagePath.isEmpty()) {
            imageDetalle.setImageBitmap(BitmapFactory.decodeFile(inspection.imagePath));
        } else {
            imageDetalle.setImageDrawable(null);
        }
    }

    private void generarYCompartirPdf() {
        try {
            PdfDocument pdf = new PdfDocument();
            // Altura mayor para dejar espacio a la foto
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(400, 700, 1).create();
            PdfDocument.Page page = pdf.startPage(pageInfo);

            int x = 20;
            int y = 30;
            android.text.TextPaint paint = new android.text.TextPaint();
            paint.setTextSize(14f);
            paint.setFakeBoldText(true);
            page.getCanvas().drawText("Informe de inspeccion", x, y, paint);
            paint.setFakeBoldText(false);
            y += 22;

            int contentWidth = pageInfo.getPageWidth() - 2 * x;
            y = drawWrapped(page, "Lugar: " + inspection.lugar, x, y, contentWidth, paint);
            y = drawWrapped(page, "Fecha: " + inspection.fecha, x, y + 6, contentWidth, paint);
            String ubic = (inspection.ubicacion == null || inspection.ubicacion.isEmpty()) ? "--" : inspection.ubicacion;
            y = drawWrapped(page, "Ubicacion: " + ubic, x, y + 6, contentWidth, paint);
            y = drawWrapped(page, "Obs: " + inspection.observaciones, x, y + 10, contentWidth, paint);
            y += 10;

            // Inserta la imagen si existe
            if (inspection.imagePath != null && !inspection.imagePath.isEmpty()) {
                android.graphics.Bitmap bmp = BitmapFactory.decodeFile(inspection.imagePath);
                if (bmp != null) {
                    int targetW = pageInfo.getPageWidth() - 2 * x;
                    float ratio = (float) bmp.getHeight() / (float) bmp.getWidth();
                    int targetH = (int) (targetW * ratio);
                    android.graphics.Bitmap scaled = android.graphics.Bitmap.createScaledBitmap(bmp, targetW, targetH, true);
                    page.getCanvas().drawBitmap(scaled, x, y, null);
                    y += targetH + 10;
                    scaled.recycle();
                    bmp.recycle();
                }
            }

            pdf.finishPage(page);

            File file = new File(getCacheDir(), "informe_inspeccion.pdf");
            FileOutputStream fos = new FileOutputStream(file);
            pdf.writeTo(fos);
            pdf.close();
            fos.close();

            // FileProvider permite compartir el PDF sin exponer rutas internas de la app.
            Uri uri = FileProvider.getUriForFile(this,
                    "com.example.geoinspeccionapp.fileprovider",
                    file);

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/pdf");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Informe de inspeccion");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Adjunto PDF con el informe.");
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(Intent.createChooser(shareIntent, "Compartir informe"));
        } catch (IOException e) {
            Toast.makeText(this, "No se pudo generar el PDF", Toast.LENGTH_SHORT).show();
        }
    }

    // Dibuja texto envuelto y retorna la nueva coordenada Y.
    private int drawWrapped(PdfDocument.Page page, String text, int x, int y, int width, android.text.TextPaint paint) {
        android.text.StaticLayout layout = android.text.StaticLayout.Builder
                .obtain(text, 0, text.length(), paint, width)
                .setAlignment(android.text.Layout.Alignment.ALIGN_NORMAL)
                .setIncludePad(false)
                .build();
        page.getCanvas().save();
        page.getCanvas().translate(x, y);
        layout.draw(page.getCanvas());
        page.getCanvas().restore();
        return y + layout.getHeight();
    }
}
