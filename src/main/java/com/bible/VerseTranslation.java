package com.bible;

public class VerseTranslation {
    public final String esv;
    public final String tb;

    public VerseTranslation(String esv, String tb) {
        this.esv = esv != null ? esv : "";
        this.tb  = tb  != null ? tb  : "";
    }

    public boolean hasEsv() { return !esv.isEmpty(); }
    public boolean hasTb()  { return !tb.isEmpty();  }
}
