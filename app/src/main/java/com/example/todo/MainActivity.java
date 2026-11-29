package com.example.todo;

import android.os.Bundle;
import android.view.View;
import android.view.animation.PathInterpolator;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerViewDoZrobienia,recyclerViewDzisiaj;
    private ImageButton iBSettings,iBAdd;
    private TextView tVPustoDzisiaj,tVPustoDoZrobienia;
    private List<Zadanie> listaDzisiaj = new ArrayList<>();
    private List<Zadanie> listaDoZrobienia = new ArrayList<>();
    private ZadanieAdapter adapterDzisiaj,adapterDoZrobienia;
    private SharedPreference pamiec;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        pamiec = new SharedPreference(this);
        wczytajZadania();
        ini();
        iBAdd.setOnClickListener(v -> {
            obrot(iBAdd);
            v.postDelayed(this::dodajElement,600);
        });
        iBSettings.setOnClickListener(v -> {
            obrot(iBSettings);
        });
        odswiezPuste();
        // Każdy adapter dostaje referencję do "brata", żeby po kliknięciu w koszyk
        // mógł usunąć zadanie także z jego listy (to samo zadanie bywa w obu listach).
        // Robimy to setterem po utworzeniu obu adapterów, bo przy tworzeniu pierwszego
        // drugi jeszcze nie istnieje.
        adapterDzisiaj.setDrugi(adapterDoZrobienia);
        adapterDoZrobienia.setDrugi(adapterDzisiaj);
    }

    private void ini(){
        recyclerViewDzisiaj = findViewById(R.id.recyclerViewDzisiaj);
        recyclerViewDoZrobienia = findViewById(R.id.recyclerViewDoZrobienia);
        iBSettings = findViewById(R.id.iBSettings);
        iBAdd = findViewById(R.id.iBAdd);

        tVPustoDzisiaj = findViewById(R.id.tVPustoDzisiaj);
        tVPustoDoZrobienia = findViewById(R.id.tVPustoDoZrobienia);

        adapterDzisiaj = new ZadanieAdapter(listaDzisiaj);
        recyclerViewDzisiaj.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewDzisiaj.setAdapter(adapterDzisiaj);

        adapterDoZrobienia = new ZadanieAdapter(listaDoZrobienia);
        recyclerViewDoZrobienia.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewDoZrobienia.setAdapter(adapterDoZrobienia);
    }
    private void wczytajZadania(){
        for(Zadanie zad : pamiec.wczytaj()){
            listaDoZrobienia.add(zad);
            if(zad.isCzyNaDzis()){
                listaDzisiaj.add(zad);
            }
        }
    }
    private void obrot(ImageButton przycisk) {
        przycisk.animate()
                .rotation(360f)
                .setDuration(600)
                .setInterpolator(new PathInterpolator(0.85f, 0f, 0.15f, 1f))
                .withEndAction(() -> przycisk.setRotation(0f))
                .start();
    }

    private void dodajElement() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.sheet_add, null);
        EditText tytul = view.findViewById(R.id.eTTytul);
        MaterialButton dodaj = view.findViewById(R.id.btnAdd);
        CheckBox naDzisiaj = view.findViewById(R.id.cBNaDzisiaj);

        dodaj.setOnClickListener(v -> {
        String tresc = tytul.getText().toString().trim();
        boolean czyNaDzisiaj = naDzisiaj.isChecked();
        if(tresc.isEmpty()){
            tytul.setError("Wpisz tresc zadania");
           return;
        }
        Zadanie zadanie = new Zadanie(tresc,1,czyNaDzisiaj);
        if(zadanie.isCzyNaDzis()){
            adapterDoZrobienia.dodaj(zadanie);
            adapterDzisiaj.dodaj(zadanie);
        }
        else {
            adapterDoZrobienia.dodaj(zadanie);
        }
            odswiezPuste();
            dialog.dismiss();
        });
        dialog.setContentView(view);
        dialog.show();
    }


     void odswiezPuste() {
        boolean dzisiajPuste = listaDzisiaj.isEmpty();
        tVPustoDzisiaj.setVisibility(dzisiajPuste ? View.VISIBLE : View.GONE);
        recyclerViewDzisiaj.setVisibility(dzisiajPuste ? View.GONE : View.VISIBLE);

        boolean doZrobieniaPuste = listaDoZrobienia.isEmpty();
        tVPustoDoZrobienia.setVisibility(doZrobieniaPuste ? View.VISIBLE : View.GONE);
        recyclerViewDoZrobienia.setVisibility(doZrobieniaPuste ? View.GONE : View.VISIBLE);
    }
    private void zaznaczone(){

    }
    @Override
    protected void onPause() {
        super.onPause();
        pamiec.zapisz(listaDoZrobienia);
    }
}