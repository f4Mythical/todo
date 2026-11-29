package com.example.todo;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ZadanieAdapter extends RecyclerView.Adapter<ZadanieAdapter.ZadanieViewHolder> {
    private final List<Zadanie> lista;
    public ZadanieAdapter(List<Zadanie> lista){
        this.lista = lista;

    }

    static class ZadanieViewHolder extends RecyclerView.ViewHolder {
        TextView tVZadanie;
        ZadanieViewHolder(View itemView){
            super(itemView);
            tVZadanie = itemView.findViewById(R.id.tVZadanie);
        }
    }
    @NonNull
    @Override
    public ZadanieAdapter.ZadanieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_zadanie,parent,false);
        return new ZadanieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ZadanieAdapter.ZadanieViewHolder holder, int position) {
        Zadanie zadanie = lista.get(position);
        holder.tVZadanie.setText(zadanie.getTresc());
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }
    public void dodaj(Zadanie zadanie){
        lista.add(zadanie);
        notifyItemChanged(lista.size() -1);
    }
}
