package com.bible;

public class Verse {
    public final String book;
    public final int chapter;
    public final int verse;
    public final String text;

    public Verse(String book, int chapter, int verse, String text) {
        this.book = book;
        this.chapter = chapter;
        this.verse = verse;
        this.text = text;
    }

    public String getReference() {
        return book + " " + chapter + ":" + verse;
    }

    @Override
    public String toString() {
        return String.format("[%s %d:%d] %s", book, chapter, verse, text);
    }
}
