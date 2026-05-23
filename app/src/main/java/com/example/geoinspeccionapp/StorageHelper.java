package com.example.geoinspeccionapp;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// Helper del almacenamiento anterior basado en SharedPreferences.
// Se conserva solo para migrar datos legacy hacia SQLite y luego limpiarlos.
public class StorageHelper {
    private static final String PREF = "inspections_pref";
    private static final String KEY = "inspections";

    public static List<Inspection> load(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        String json = sp.getString(KEY, "[]");
        List<Inspection> list = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                list.add(new Inspection(
                        o.optString("id"),
                        o.optString("lugar"),
                        o.optString("tipo"),
                        o.optString("fecha"),
                        o.optString("observaciones"),
                        o.optString("ubicacion"),
                        o.optString("imagePath")
                ));
            }
        } catch (JSONException e) {
            // si falla, devolvemos lista vacia
        }
        return list;
    }

    public static void save(Context context, List<Inspection> list) {
        JSONArray arr = new JSONArray();
        for (Inspection ins : list) {
            JSONObject o = new JSONObject();
            try {
                o.put("id", ins.id != null ? ins.id : UUID.randomUUID().toString());
                o.put("lugar", ins.lugar);
                o.put("tipo", ins.tipo);
                o.put("fecha", ins.fecha);
                o.put("observaciones", ins.observaciones);
                o.put("ubicacion", ins.ubicacion);
                o.put("imagePath", ins.imagePath);
                arr.put(o);
            } catch (JSONException ignored) {}
        }
        SharedPreferences sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        sp.edit().putString(KEY, arr.toString()).apply();
    }

    public static void delete(Context context, String id) {
        List<Inspection> list = load(context);
        List<Inspection> filtered = new ArrayList<>();
        for (Inspection ins : list) {
            if (!ins.id.equals(id)) {
                filtered.add(ins);
            }
        }
        save(context, filtered);
    }

    // Limpia el almacenamiento anterior una vez que la migracion a SQLite ya fue realizada.
    public static void clear(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        sp.edit().remove(KEY).apply();
    }
}
