package com.example.geoinspeccionapp;

import java.io.Serializable;

// Modelo sencillo de inspeccion para persistir y pasar entre pantallas.
// Se usa como contenedor de datos y se serializa en intents / SharedPreferences.
public class Inspection implements Serializable {
    public String id;
    public String lugar;
    public String tipo;
    public String fecha;
    public String observaciones;
    public String ubicacion; // texto lat/lon
    public String imagePath; // ruta local de la foto (cache)

    public Inspection(String id, String lugar, String tipo, String fecha, String observaciones, String ubicacion, String imagePath) {
        this.id = id;
        this.lugar = lugar;
        this.tipo = tipo;
        this.fecha = fecha;
        this.observaciones = observaciones;
        this.ubicacion = ubicacion;
        this.imagePath = imagePath;
    }

    // Estado calculado para filtrado rapido en historial sin complejizar el formulario.
    public String getEstado() {
        boolean tieneUbicacion = ubicacion != null && !ubicacion.trim().isEmpty();
        boolean tieneImagen = imagePath != null && !imagePath.trim().isEmpty();
        return (tieneUbicacion && tieneImagen) ? "Completa" : "Pendiente";
    }
}
