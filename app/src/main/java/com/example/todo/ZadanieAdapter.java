package com.example.todo;

import android.app.AlertDialog;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import java.util.List;

public class ZadanieAdapter extends RecyclerView.Adapter<ZadanieAdapter.ZadanieViewHolder> {
    private final List<Zadanie> lista;
    private ZadanieAdapter drugi;
    private final int[] IKONY = {R.drawable.ic_low, R.drawable.ic_medium, R.drawable.ic_high};
    private final int[] KOLORY = {Color.parseColor("#4CAF50"), Color.parseColor("#FF9800"), Color.parseColor("#F44336")};
    public ZadanieAdapter(List<Zadanie> lista){
        this.lista = lista;

    }

    public void setDrugi(ZadanieAdapter drugi) {
        this.drugi = drugi;
    }

    static class ZadanieViewHolder extends RecyclerView.ViewHolder {
        TextView tVZadanie;
        ImageButton delete,priority;
        ZadanieViewHolder(View itemView){
            super(itemView);
            tVZadanie = itemView.findViewById(R.id.tVZadanie);
            delete = itemView.findViewById(R.id.btnDelete);
            priority = itemView.findViewById(R.id.btnPriority);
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

        holder.priority.setImageResource(IKONY[zadanie.getWaznosc()-1]);
        holder.priority.setColorFilter(KOLORY[zadanie.getWaznosc()-1]);

        holder.itemView.setOnLongClickListener(v -> {
            int poz = holder.getBindingAdapterPosition();
            if(poz ==RecyclerView.NO_POSITION) return false;
            ((MainActivity) v.getContext()).pokazArkusz(lista.get(poz));
            return true;
        });

        holder.delete.setOnClickListener(v -> {
            int poz = holder.getBindingAdapterPosition();
            if (poz == RecyclerView.NO_POSITION) return;
            Zadanie doUsuniecia = lista.get(poz);

            new AlertDialog.Builder(v.getContext())
                    .setTitle("Usunąć zadanie?")
                    .setPositiveButton("Tak", (dialog, which) -> {
                        usun(doUsuniecia, drugi);
                        ((MainActivity) v.getContext()).odswiezPuste();
                    })
                    .setNegativeButton("Nie", null)
                    .show();
        });

    }

    @Override
    public int getItemCount() {
        return lista.size();
    }
    public void odswiez(Zadanie zadanie) {
        int index = lista.indexOf(zadanie);
        if (index != -1) notifyItemChanged(index);
    }
    public void dodaj(Zadanie zadanie){
        lista.add(zadanie);
        notifyItemChanged(lista.size() -1);
    }
    public void usun(Zadanie zadanie,ZadanieAdapter drugi){
        usunZListy(zadanie);
        if (drugi != null) {
            drugi.usunZListy(zadanie);
        }

    }
    private void usunZListy(Zadanie zadanie) {
        int index = lista.indexOf(zadanie);
        if (index == -1) return;
        lista.remove(index);
        notifyItemRemoved(index);
    }
}
