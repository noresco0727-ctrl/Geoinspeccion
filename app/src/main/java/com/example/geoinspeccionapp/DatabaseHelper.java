package com.example.geoinspeccionapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

// Base de datos SQLite basica para manejar el CRUD de inspecciones.
// Mantiene una sola tabla y migra los datos desde SharedPreferences si hay existentes.
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "geoinspeccion.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_INSPECTIONS = "inspections";
    private static final String PREF_MIGRATION = "db_migration_pref";
    private static final String KEY_MIGRATED = "sqlite_migrated";
    private static final String COL_ID = "id";
    private static final String COL_LUGAR = "lugar";
    private static final String COL_TIPO = "tipo";
    private static final String COL_FECHA = "fecha";
    private static final String COL_OBSERVACIONES = "observaciones";
    private static final String COL_UBICACION = "ubicacion";
    private static final String COL_IMAGE_PATH = "image_path";

    private final Context context;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context.getApplicationContext();
        // Si existen datos del esquema anterior, se copian a SQLite al iniciar.
        migrateLegacyData();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Estructura minima de la tabla principal usada por el CRUD.
        db.execSQL("CREATE TABLE " + TABLE_INSPECTIONS + " ("
                + COL_ID + " TEXT PRIMARY KEY, "
                + COL_LUGAR + " TEXT NOT NULL, "
                + COL_TIPO + " TEXT NOT NULL, "
                + COL_FECHA + " TEXT NOT NULL, "
                + COL_OBSERVACIONES + " TEXT, "
                + COL_UBICACION + " TEXT, "
                + COL_IMAGE_PATH + " TEXT"
                + ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INSPECTIONS);
        onCreate(db);
    }

    public long insertInspection(Inspection inspection) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_INSPECTIONS, null, toValues(inspection));
    }

    public List<Inspection> getAllInspections() {
        List<Inspection> inspections = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        // Consulta general para poblar el historial con todos los registros.
        Cursor cursor = db.query(
                TABLE_INSPECTIONS,
                null,
                null,
                null,
                null,
                null,
                COL_FECHA + " DESC"
        );

        try {
            while (cursor.moveToNext()) {
                inspections.add(fromCursor(cursor));
            }
        } finally {
            cursor.close();
        }

        return inspections;
    }

    public Inspection getInspectionById(String id) {
        SQLiteDatabase db = getReadableDatabase();
        // Recupera una sola inspeccion para detalle o edicion.
        Cursor cursor = db.query(
                TABLE_INSPECTIONS,
                null,
                COL_ID + " = ?",
                new String[]{id},
                null,
                null,
                null
        );

        try {
            if (cursor.moveToFirst()) {
                return fromCursor(cursor);
            }
        } finally {
            cursor.close();
        }

        return null;
    }

    public int updateInspection(Inspection inspection) {
        SQLiteDatabase db = getWritableDatabase();
        // Sobrescribe el registro existente manteniendo su clave primaria.
        return db.update(
                TABLE_INSPECTIONS,
                toValues(inspection),
                COL_ID + " = ?",
                new String[]{inspection.id}
        );
    }

    public int deleteInspection(String id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_INSPECTIONS, COL_ID + " = ?", new String[]{id});
    }

    private ContentValues toValues(Inspection inspection) {
        // Traduce el objeto Java al formato que SQLite espera en cada columna.
        ContentValues values = new ContentValues();
        values.put(COL_ID, inspection.id);
        values.put(COL_LUGAR, inspection.lugar);
        values.put(COL_TIPO, inspection.tipo);
        values.put(COL_FECHA, inspection.fecha);
        values.put(COL_OBSERVACIONES, inspection.observaciones);
        values.put(COL_UBICACION, inspection.ubicacion);
        values.put(COL_IMAGE_PATH, inspection.imagePath);
        return values;
    }

    private Inspection fromCursor(Cursor cursor) {
        // Reconstruye una inspeccion completa a partir de una fila consultada.
        return new Inspection(
                cursor.getString(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_LUGAR)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TIPO)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_FECHA)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_OBSERVACIONES)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_UBICACION)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGE_PATH))
        );
    }

    // Migra datos viejos desde SharedPreferences solo si la tabla esta vacia.
    private void migrateLegacyData() {
        if (context.getSharedPreferences(PREF_MIGRATION, Context.MODE_PRIVATE)
                .getBoolean(KEY_MIGRATED, false)) {
            return;
        }

        if (!getAllInspections().isEmpty()) {
            markMigrationDone();
            return;
        }

        List<Inspection> legacyItems = StorageHelper.load(context);
        if (legacyItems.isEmpty()) {
            markMigrationDone();
            return;
        }

        for (Inspection inspection : legacyItems) {
            insertInspection(inspection);
        }

        // Se limpia el respaldo viejo para evitar que vuelva a reinsertarse.
        StorageHelper.clear(context);
        markMigrationDone();
    }

    private void markMigrationDone() {
        context.getSharedPreferences(PREF_MIGRATION, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_MIGRATED, true)
                .apply();
    }
}
