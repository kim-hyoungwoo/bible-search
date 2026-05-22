import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class BibleSearch {

    // 책 > 장 > 절 > 본문
    private final Map<String, Map<String, Map<String, String>>> bible;

    // 검색 결과 레코드
    static class Verse {
        final String book;
        final String chapter;
        final String verse;
        final String text;

        Verse(String book, String chapter, String verse, String text) {
            this.book = book;
            this.chapter = chapter;
            this.verse = verse;
            this.text = text;
        }

        @Override
        public String toString() {
            return String.format("[%s %s:%s] %s", book, chapter, verse, text);
        }
    }

    // ─── 생성자: JSON 파일 로드 ────────────────────────────────────────────
    public BibleSearch(String jsonPath) throws IOException {
        String json = Files.readString(Path.of(jsonPath), StandardCharsets.UTF_8);
        Gson gson = new Gson();
        Type type = new TypeToken<Map<String, Map<String, Map<String, String>>>>() {}.getType();
        bible = gson.fromJson(json, type);
        System.out.printf("성경 데이터 로드 완료 — %d권%n%n", bible.size());
    }

    // ─── 1. 키워드 검색 ────────────────────────────────────────────────────
    public List<Verse> searchByKeyword(String keyword) {
        List<Verse> results = new ArrayList<>();
        for (var bookEntry : bible.entrySet()) {
            for (var chapterEntry : bookEntry.getValue().entrySet()) {
                for (var verseEntry : chapterEntry.getValue().entrySet()) {
                    if (verseEntry.getValue().contains(keyword)) {
                        results.add(new Verse(
                            bookEntry.getKey(),
                            chapterEntry.getKey(),
                            verseEntry.getKey(),
                            verseEntry.getValue()
                        ));
                    }
                }
            }
        }
        return results;
    }

    // ─── 2. 특정 책 안에서 키워드 검색 ────────────────────────────────────
    public List<Verse> searchInBook(String bookName, String keyword) {
        List<Verse> results = new ArrayList<>();
        Map<String, Map<String, String>> book = bible.get(bookName);
        if (book == null) {
            System.out.println("책을 찾을 수 없습니다: " + bookName);
            return results;
        }
        for (var chapterEntry : book.entrySet()) {
            for (var verseEntry : chapterEntry.getValue().entrySet()) {
                if (verseEntry.getValue().contains(keyword)) {
                    results.add(new Verse(
                        bookName,
                        chapterEntry.getKey(),
                        verseEntry.getKey(),
                        verseEntry.getValue()
                    ));
                }
            }
        }
        return results;
    }

    // ─── 3. 구절 조회 (예: 창세기 1:1) ────────────────────────────────────
    public String getVerse(String bookName, int chapter, int verse) {
        try {
            String text = bible.get(bookName)
                               .get(String.valueOf(chapter))
                               .get(String.valueOf(verse));
            return text != null ? String.format("[%s %d:%d] %s", bookName, chapter, verse, text)
                                : "해당 구절이 없습니다.";
        } catch (NullPointerException e) {
            return "해당 구절이 없습니다.";
        }
    }

    // ─── 4. 장 전체 조회 (예: 창세기 1장) ────────────────────────────────
    public void printChapter(String bookName, int chapter) {
        Map<String, Map<String, String>> book = bible.get(bookName);
        if (book == null) { System.out.println("책을 찾을 수 없습니다: " + bookName); return; }
        Map<String, String> chap = book.get(String.valueOf(chapter));
        if (chap == null) { System.out.println("장을 찾을 수 없습니다."); return; }

        System.out.printf("=== %s %d장 (%d절) ===%n", bookName, chapter, chap.size());
        chap.entrySet().stream()
            .sorted(Comparator.comparingInt(e -> Integer.parseInt(e.getKey())))
            .forEach(e -> System.out.printf("%3s절 %s%n", e.getKey(), e.getValue()));
    }

    // ─── 5. 책 목록 출력 ────────────────────────────────────────────────────
    public void printBookList() {
        System.out.println("=== 성경 책 목록 ===");
        int i = 1;
        for (String book : bible.keySet()) {
            System.out.printf("%2d. %s%n", i++, book);
        }
    }

    // ─── 결과 출력 헬퍼 ────────────────────────────────────────────────────
    private static void printResults(List<Verse> results, String keyword) {
        if (results.isEmpty()) {
            System.out.printf("'%s' 검색 결과 없음.%n", keyword);
            return;
        }
        System.out.printf("'%s' 검색 결과: %d건%n", keyword, results.size());
        System.out.println("-".repeat(60));
        results.forEach(System.out::println);
    }

    // ─── 대화형 CLI ────────────────────────────────────────────────────────
    private void runInteractive() {
        Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
        while (true) {
            System.out.println();
            System.out.println("┌─────────────────────────────┐");
            System.out.println("│       성경 검색 프로그램      │");
            System.out.println("├─────────────────────────────┤");
            System.out.println("│ 1. 키워드 전체 검색          │");
            System.out.println("│ 2. 특정 책에서 키워드 검색   │");
            System.out.println("│ 3. 구절 조회  (책 장:절)     │");
            System.out.println("│ 4. 장 전체 보기              │");
            System.out.println("│ 5. 책 목록 보기              │");
            System.out.println("│ 0. 종료                      │");
            System.out.println("└─────────────────────────────┘");
            System.out.print("선택: ");

            String choice = sc.nextLine().trim();
            System.out.println();

            switch (choice) {
                case "1" -> {
                    System.out.print("검색어: ");
                    String kw = sc.nextLine().trim();
                    printResults(searchByKeyword(kw), kw);
                }
                case "2" -> {
                    System.out.print("책 이름: ");
                    String book = sc.nextLine().trim();
                    System.out.print("검색어: ");
                    String kw = sc.nextLine().trim();
                    printResults(searchInBook(book, kw), kw);
                }
                case "3" -> {
                    System.out.print("구절 입력 (예: 창세기 1:1): ");
                    String input = sc.nextLine().trim();
                    try {
                        int lastSpace = input.lastIndexOf(' ');
                        String bookName = input.substring(0, lastSpace).trim();
                        String[] cv = input.substring(lastSpace + 1).split(":");
                        System.out.println(getVerse(bookName, Integer.parseInt(cv[0].trim()),
                                                                Integer.parseInt(cv[1].trim())));
                    } catch (Exception e) {
                        System.out.println("형식 오류. 예) 창세기 1:1");
                    }
                }
                case "4" -> {
                    System.out.print("책 이름: ");
                    String book = sc.nextLine().trim();
                    System.out.print("장 번호: ");
                    try {
                        int chapter = Integer.parseInt(sc.nextLine().trim());
                        printChapter(book, chapter);
                    } catch (NumberFormatException e) {
                        System.out.println("숫자를 입력하세요.");
                    }
                }
                case "5" -> printBookList();
                case "0" -> { System.out.println("종료합니다."); return; }
                default  -> System.out.println("올바른 메뉴를 선택하세요.");
            }
        }
    }

    // ─── main ──────────────────────────────────────────────────────────────
    public static void main(String[] args) throws IOException {
        String path = args.length > 0 ? args[0] : "bible_data.json";

        if (!Files.exists(Path.of(path))) {
            System.err.println("파일을 찾을 수 없습니다: " + path);
            System.err.println("사용법: java -jar bible-search.jar [bible_data.json 경로]");
            System.exit(1);
        }

        new BibleSearch(path).runInteractive();
    }
}
