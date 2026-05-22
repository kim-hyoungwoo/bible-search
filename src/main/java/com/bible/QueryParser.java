package com.bible;

import java.util.regex.*;

public class QueryParser {

    // e.g. "시 23편", "창세기 1장"
    private static final Pattern CH_ONLY = Pattern.compile(
        "^(.+?)\\s*(\\d+)\\s*(?:장|편)$");

    // e.g. "창 1:1", "창 1:1-5", "창 1:1-2:10", "창세기 1장 1절-5절"
    private static final Pattern FULL = Pattern.compile(
        "^(.+?)\\s*(\\d+)\\s*[장:]\\s*(\\d+)\\s*[절]?\\s*(?:[-~]\\s*(?:(\\d+)\\s*[장:]\\s*)?(\\d+)[절]?)?$");

    public static ParsedQuery parse(String q) {
        q = q.trim().replaceAll("\\s+", " ");

        Matcher m1 = CH_ONLY.matcher(q);
        if (m1.matches()) {
            String book = BookAlias.resolve(m1.group(1).trim());
            if (book != null) {
                int c = Integer.parseInt(m1.group(2));
                return new ParsedQuery(book, c, 1, c, 999);
            }
        }

        Matcher m2 = FULL.matcher(q);
        if (m2.matches()) {
            String book = BookAlias.resolve(m2.group(1).trim());
            if (book == null) return null;
            int c1 = Integer.parseInt(m2.group(2));
            int v1 = Integer.parseInt(m2.group(3));
            String c2s = m2.group(4);
            String v2s = m2.group(5);
            if (v2s == null) return new ParsedQuery(book, c1, v1, c1, v1);
            int c2 = (c2s != null) ? Integer.parseInt(c2s) : c1;
            int v2 = Integer.parseInt(v2s);
            return new ParsedQuery(book, c1, v1, c2, v2);
        }

        return null;
    }

    public static String makeLabel(java.util.List<Verse> verses) {
        if (verses.isEmpty()) return "";
        Verse f = verses.get(0);
        Verse l = verses.get(verses.size() - 1);
        String abbr = BookAlias.abbr(f.book);
        if (f.chapter == l.chapter) {
            if (f.verse == l.verse) return abbr + " " + f.chapter + ":" + f.verse;
            return abbr + " " + f.chapter + ":" + f.verse + "-" + l.verse;
        }
        return abbr + " " + f.chapter + ":" + f.verse + "-" + l.chapter + ":" + l.verse;
    }
}
