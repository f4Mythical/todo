package com.example.todo;

import android.os.Bundle;
import android.view.View;
import android.view.animation.PathInterpolator;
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
        ini();
        iBAdd.setOnClickListener(v -> {
            obrot(iBAdd);
            v.postDelayed(this::dodajElement,600);
        });
        iBSettings.setOnClickListener(v -> {
            obrot(iBSettings);
        });
        odswiezPuste();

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

        dodaj.setOnClickListener(v -> {
        String tresc = tytul.getText().toString().trim();
        if(tresc.isEmpty()){
            tytul.setError("Wpisz tresc zadania");
           return;
        }
        Zadanie zadanie = new Zadanie(tresc,1,true);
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


    private void odswiezPuste() {
        boolean dzisiajPuste = listaDzisiaj.isEmpty();
        tVPustoDzisiaj.setVisibility(dzisiajPuste ? View.VISIBLE : View.GONE);
        recyclerViewDzisiaj.setVisibility(dzisiajPuste ? View.GONE : View.VISIBLE);

        boolean doZrobieniaPuste = listaDoZrobienia.isEmpty();
        tVPustoDoZrobienia.setVisibility(doZrobieniaPuste ? View.VISIBLE : View.GONE);
        recyclerViewDoZrobienia.setVisibility(doZrobieniaPuste ? View.GONE : View.VISIBLE);
    }

}