package com.example.todo;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.animation.PathInterpolator;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerViewDoZrobienia, recyclerViewDzisiaj;
    private ImageButton iBSettings, iBAdd;
    private TextView tVPustoDzisiaj, tVPustoDoZrobienia;
    private final List<Zadanie> listaDzisiaj = new ArrayList<>();
    private final List<Zadanie> listaDoZrobienia = new ArrayList<>();
    private ZadanieAdapter adapterDzisiaj, adapterDoZrobienia;
    private SharedPreference pamiec;
    private int wybranaWaznosc = 1;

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

        // Każdy adapter dostaje referencję do "brata", żeby po kliknięciu w koszyk
        // mógł usunąć zadanie także z jego listy (to samo zadanie bywa w obu listach).
        // Robimy to setterem po utworzeniu obu adapterów, bo przy tworzeniu pierwszego
        // drugi jeszcze nie istnieje.
        adapterDzisiaj.setDrugi(adapterDoZrobienia);
        adapterDoZrobienia.setDrugi(adapterDzisiaj);

        iBAdd.setOnClickListener(v -> {
            obrot(iBAdd);
            v.postDelayed(() -> pokazArkusz(null), 600);
        });

        iBSettings.setOnClickListener(v -> obrot(iBSettings));

        odswiezPuste();
    }

    @Override
    protected void onPause() {
        super.onPause();
        pamiec.zapisz(listaDoZrobienia);
    }

    private void ini() {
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

    private void wczytajZadania() {
        for (Zadanie zad : pamiec.wczytaj()) {
            listaDoZrobienia.add(zad);
            if (zad.isCzyNaDzis()) {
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


    private void zaznaczone(int waznosc, Button male, Button srednie, Button duze) {
        wybranaWaznosc = waznosc;
        int wlaczony = Color.parseColor("#000000");
        int wylaczony = Color.parseColor("#E0E0E0");

        male.setBackgroundTintList(ColorStateList.valueOf(waznosc == 1 ? wlaczony : wylaczony));
        srednie.setBackgroundTintList(ColorStateList.valueOf(waznosc == 2 ? wlaczony : wylaczony));
        duze.setBackgroundTintList(ColorStateList.valueOf(waznosc == 3 ? wlaczony : wylaczony));
    }
    void pokazArkusz(Zadanie doEdycji){
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.sheet_add, null);

        EditText tytul = view.findViewById(R.id.eTTytul);
        MaterialCheckBox naDzisiaj = view.findViewById(R.id.cBNaDzisiaj);
        MaterialButton dodaj = view.findViewById(R.id.btnAdd);
        Button male = view.findViewById(R.id.btnSmall);
        Button srednie = view.findViewById(R.id.btnMedium);
        Button duze = view.findViewById(R.id.btnHigh);
        TextView glowne = view.findViewById(R.id.tvMain);

        boolean edycja = doEdycji != null;

        male.setOnClickListener(b -> zaznaczone(1, male, srednie, duze));
        srednie.setOnClickListener(b -> zaznaczone(2, male, srednie, duze));
        duze.setOnClickListener(b -> zaznaczone(3, male, srednie, duze));
        zaznaczone(edycja ? doEdycji.getWaznosc() : 1, male, srednie, duze);

        if (edycja) {
            tytul.setText(doEdycji.getTresc());
            tytul.setSelection(tytul.length());
            naDzisiaj.setChecked(doEdycji.isCzyNaDzis());
            dodaj.setText("Zapisz");
            glowne.setText("Edytowanie");
        }

        dodaj.setOnClickListener(v -> {
            String tresc = tytul.getText().toString().trim();
            if (tresc.isEmpty()) {
                tytul.setError("Wpisz tresc zadania");
                return;
            }

            if (edycja) {
                zapiszEdycje(doEdycji, tresc, wybranaWaznosc, naDzisiaj.isChecked());
            } else {
                Zadanie zadanie = new Zadanie(tresc, wybranaWaznosc, naDzisiaj.isChecked());
                adapterDoZrobienia.dodaj(zadanie);
                if (zadanie.isCzyNaDzis()) {
                    adapterDzisiaj.dodaj(zadanie);
                }
            }

            odswiezPuste();
            dialog.dismiss();
        });

        dialog.setContentView(view);
        dialog.show();
    }
    private void zapiszEdycje(Zadanie z, String tresc, int waznosc, boolean naDzis) {
        boolean bylNaDzis = z.isCzyNaDzis();

        z.setTresc(tresc);
        z.setWaznosc(waznosc);
        z.setCzyNaDzis(naDzis);

        if (naDzis && !bylNaDzis) {
            adapterDzisiaj.dodaj(z);
        } else if (!naDzis && bylNaDzis) {
            adapterDzisiaj.usun(z, null);
        }

        adapterDoZrobienia.odswiez(z);
        adapterDzisiaj.odswiez(z);
    }
    void odswiezPuste() {
        boolean dzisiajPuste = listaDzisiaj.isEmpty();
        tVPustoDzisiaj.setVisibility(dzisiajPuste ? View.VISIBLE : View.GONE);
        recyclerViewDzisiaj.setVisibility(dzisiajPuste ? View.GONE : View.VISIBLE);

        boolean doZrobieniaPuste = listaDoZrobienia.isEmpty();
        tVPustoDoZrobienia.setVisibility(doZrobieniaPuste ? View.VISIBLE : View.GONE);
        recyclerViewDoZrobienia.setVisibility(doZrobieniaPuste ? View.GONE : View.VISIBLE);
    }
}