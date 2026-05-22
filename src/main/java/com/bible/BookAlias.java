package com.bible;

import java.util.*;

public class BookAlias {

    private static final Map<String, List<String>> ALIASES = new LinkedHashMap<>();
    private static final Map<String, String> ALIAS_TO_BOOK = new LinkedHashMap<>();
    private static final Map<String, String> BOOK_TO_ABBR = new LinkedHashMap<>();

    static {
        add("창세기",    "창", "창세");
        add("출애굽기",  "출");
        add("레위기",    "레");
        add("민수기",    "민");
        add("신명기",    "신");
        add("여호수아",  "수");
        add("사사기",    "삿");
        add("룻기",      "룻");
        add("사무엘상",  "삼상");
        add("사무엘하",  "삼하");
        add("열왕기상",  "왕상");
        add("열왕기하",  "왕하");
        add("역대상",    "대상");
        add("역대하",    "대하");
        add("에스라",    "스");
        add("느헤미야",  "느");
        add("에스더",    "에", "에스");
        add("욥기",      "욥");
        add("시편",      "시");
        add("잠언",      "잠");
        add("전도서",    "전");
        add("아가",      "아");
        add("이사야",    "사");
        add("예레미야",  "렘");
        add("예레미야애가", "애");
        add("에스겔",    "겔");
        add("다니엘",    "단");
        add("호세아",    "호");
        add("요엘",      "욜");
        add("아모스",    "암");
        add("오바댜",    "옵");
        add("요나",      "욘");
        add("미가",      "미");
        add("나훔",      "나");
        add("하박국",    "합");
        add("스바냐",    "습");
        add("학개",      "학");
        add("스가랴",    "슥");
        add("말라기",    "말");
        add("마태복음",  "마");
        add("마가복음",  "막");
        add("누가복음",  "눅");
        add("요한복음",  "요");
        add("사도행전",  "행");
        add("로마서",    "롬");
        add("고린도전서","고전");
        add("고린도후서","고후");
        add("갈라디아서","갈");
        add("에베소서",  "엡");
        add("빌립보서",  "빌");
        add("골로새서",  "골");
        add("데살로니가전서","살전");
        add("데살로니가후서","살후");
        add("디모데전서","딤전");
        add("디모데후서","딤후");
        add("디도서",    "딛");
        add("빌레몬서",  "몬");
        add("히브리서",  "히");
        add("야고보서",  "약");
        add("베드로전서","벧전");
        add("베드로후서","벧후");
        add("요한1서",   "요일");
        add("요한2서",   "요이");
        add("요한3서",   "요삼");
        add("유다서",    "유");
        add("요한계시록","계", "계시록");
    }

    private static void add(String full, String... abbrs) {
        List<String> list = new ArrayList<>(Arrays.asList(abbrs));
        ALIASES.put(full, list);
        ALIAS_TO_BOOK.put(full, full);
        for (String a : abbrs) ALIAS_TO_BOOK.put(a, full);
        BOOK_TO_ABBR.put(full, abbrs[0]);
    }

    public static String resolve(String s) {
        s = s.trim();
        if (ALIAS_TO_BOOK.containsKey(s)) return ALIAS_TO_BOOK.get(s);

        String best = null;
        int bestLen = 0;
        for (Map.Entry<String, String> e : ALIAS_TO_BOOK.entrySet()) {
            if (s.startsWith(e.getKey()) && e.getKey().length() > bestLen) {
                best = e.getValue();
                bestLen = e.getKey().length();
            }
        }
        if (best != null) return best;

        String shortBest = null;
        int shortLen = Integer.MAX_VALUE;
        for (Map.Entry<String, String> e : ALIAS_TO_BOOK.entrySet()) {
            if (e.getKey().startsWith(s) && e.getKey().length() < shortLen) {
                shortBest = e.getValue();
                shortLen = e.getKey().length();
            }
        }
        return shortBest;
    }

    public static String abbr(String bookName) {
        return BOOK_TO_ABBR.getOrDefault(bookName, bookName);
    }

    public static Set<String> allBookNames() {
        return ALIASES.keySet();
    }
}
