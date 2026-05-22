package com.bible;

public class ParsedQuery {
    public final String book;
    public final int c1, v1, c2, v2;

    public ParsedQuery(String book, int c1, int v1, int c2, int v2) {
        this.book = book;
        this.c1 = c1;
        this.v1 = v1;
        this.c2 = c2;
        this.v2 = v2;
    }
}
