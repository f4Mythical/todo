package com.example.todo;

public class Zadanie {
    private String tresc;
    private int waznosc;
    private boolean czyNaDzis;

    public Zadanie(String tresc, int waznosc, boolean czyNaDzis) {
        this.tresc = tresc;
        this.waznosc = waznosc;
        this.czyNaDzis = czyNaDzis;
    }

    public String getTresc() {
        return tresc;
    }

    public void setTresc(String tresc) {
        this.tresc = tresc;
    }

    public int getWaznosc() {
        return waznosc;
    }

    public void setWaznosc(int waznosc) {
        this.waznosc = waznosc;
    }

    public boolean isCzyNaDzis() {
        return czyNaDzis;
    }

    public void setCzyNaDzis(boolean czyNaDzis) {
        this.czyNaDzis = czyNaDzis;
    }
}
