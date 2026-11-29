package com.example.todo;

import static android.content.ContentValues.TAG;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class SharedPreference {
    private SharedPreferences prefs;
    public SharedPreference(Context  context){
        prefs = context.getApplicationContext()
                .getSharedPreferences("todo_prefs",Context.MODE_PRIVATE);
    }
    public void zapisz(List<Zadanie> zadania){
        JSONArray tablica = new JSONArray();
        try {
            for (Zadanie zad : zadania) {
                JSONObject object = new JSONObject();
                object.put("tresc", zad.getTresc());
                object.put("waznosc", zad.getWaznosc());
                object.put("czyNaDzis", zad.isCzyNaDzis());
                tablica.put(object);
            }
        }
        catch (JSONException e){
            Log.e("Blad", "Błąd zapisu zadań", e);
            return;
        }
        prefs.edit().putString("zadania", tablica.toString()).apply();

    }
    public List<Zadanie> wczytaj(){
        List<Zadanie> wynik = new ArrayList<>();
        String json = prefs.getString("zadania",null);
        if(json == null) return wynik;
        try {
            JSONArray tablica = new JSONArray(json);

            for (int i = 0; i < tablica.length(); i++) {
                JSONObject object = tablica.getJSONObject(i);
                wynik.add(new Zadanie(
                        object.getString("tresc"),
                        object.getInt("waznosc"),
                        object.getBoolean("czyNaDzis")
                ));
            }
        }
        catch(JSONException e ){
                Log.e("Blad", "Błąd odczytu zadań", e);
            }
        return wynik;
    }
}
