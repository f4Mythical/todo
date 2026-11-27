package com.example.todo;

import android.os.Bundle;
import android.util.Log;
import android.view.animation.PathInterpolator;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerViewDoZrobienia,recyclerViewDzisiaj;
    private ImageButton iBSettings,iBAdd;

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
        });
        iBSettings.setOnClickListener(v -> {
            obrot(iBSettings);
        });
    }
    private void ini(){
        recyclerViewDzisiaj = findViewById(R.id.recyclerViewDzisiaj);
        recyclerViewDoZrobienia = findViewById(R.id.recyclerViewDoZrobienia);
        iBSettings = findViewById(R.id.iBSettings);
        iBAdd = findViewById(R.id.iBAdd);
    }
    private void obrot(ImageButton przycisk) {
        przycisk.animate()
                .rotation(360f)
                .setDuration(600)
                .setInterpolator(new PathInterpolator(0.85f, 0f, 0.15f, 1f))
                .withEndAction(() -> przycisk.setRotation(0f))
                .start();
    }
    private void dodajElement(){}

}