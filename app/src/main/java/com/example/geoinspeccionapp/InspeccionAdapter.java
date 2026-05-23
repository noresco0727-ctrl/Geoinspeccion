package com.example.geoinspeccionapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

// Adaptador para mostrar la lista de inspecciones guardadas.
public class InspeccionAdapter extends RecyclerView.Adapter<InspeccionAdapter.ViewHolder> {

    private final Context context;
    private final List<Inspection> data;
    private final OnItemClick listener;

    public interface OnItemClick {
        void onClick(Inspection inspection);
    }

    public InspeccionAdapter(Context context, List<Inspection> data, OnItemClick listener) {
        this.context = context;
        this.data = data;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_inspeccion, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Inspection ins = data.get(position);
        holder.titulo.setText(ins.lugar);
        holder.subtitulo.setText(ins.fecha + " | " + ins.tipo + " | " + ins.getEstado());
        holder.itemView.setOnClickListener(v -> listener.onClick(ins));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView titulo;
        TextView subtitulo;
        ViewHolder(View itemView) {
            super(itemView);
            titulo = itemView.findViewById(R.id.txtInspeccion);
            subtitulo = itemView.findViewById(R.id.txtSubtitulo);
        }
    }
}
