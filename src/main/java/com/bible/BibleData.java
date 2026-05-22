package com.bible;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class BibleData {

    public enum Version { KRV, NKV }

    // 한국어 책명 → 표준 영어 책명 (bible_data_tb.json 키와 동일)
    private static final Map<String, String> KR_TO_EN = Map.ofEntries(
        Map.entry("창세기","Genesis"), Map.entry("출애굽기","Exodus"),
        Map.entry("레위기","Leviticus"), Map.entry("민수기","Numbers"),
        Map.entry("신명기","Deuteronomy"), Map.entry("여호수아","Joshua"),
        Map.entry("사사기","Judges"), Map.entry("룻기","Ruth"),
        Map.entry("사무엘상","1 Samuel"), Map.entry("사무엘하","2 Samuel"),
        Map.entry("열왕기상","1 Kings"), Map.entry("열왕기하","2 Kings"),
        Map.entry("역대상","1 Chronicles"), Map.entry("역대하","2 Chronicles"),
        Map.entry("에스라","Ezra"), Map.entry("느헤미야","Nehemiah"),
        Map.entry("에스더","Esther"), Map.entry("욥기","Job"),
        Map.entry("시편","Psalms"), Map.entry("잠언","Proverbs"),
        Map.entry("전도서","Ecclesiastes"), Map.entry("아가","Song of Solomon"),
        Map.entry("이사야","Isaiah"), Map.entry("예레미야","Jeremiah"),
        Map.entry("예레미야애가","Lamentations"), Map.entry("에스겔","Ezekiel"),
        Map.entry("다니엘","Daniel"), Map.entry("호세아","Hosea"),
        Map.entry("요엘","Joel"), Map.entry("아모스","Amos"),
        Map.entry("오바댜","Obadiah"), Map.entry("요나","Jonah"),
        Map.entry("미가","Micah"), Map.entry("나훔","Nahum"),
        Map.entry("하박국","Habakkuk"), Map.entry("스바냐","Zephaniah"),
        Map.entry("학개","Haggai"), Map.entry("스가랴","Zechariah"),
        Map.entry("말라기","Malachi"), Map.entry("마태복음","Matthew"),
        Map.entry("마가복음","Mark"), Map.entry("누가복음","Luke"),
        Map.entry("요한복음","John"), Map.entry("사도행전","Acts"),
        Map.entry("로마서","Romans"), Map.entry("고린도전서","1 Corinthians"),
        Map.entry("고린도후서","2 Corinthians"), Map.entry("갈라디아서","Galatians"),
        Map.entry("에베소서","Ephesians"), Map.entry("빌립보서","Philippians"),
        Map.entry("골로새서","Colossians"), Map.entry("데살로니가전서","1 Thessalonians"),
        Map.entry("데살로니가후서","2 Thessalonians"), Map.entry("디모데전서","1 Timothy"),
        Map.entry("디모데후서","2 Timothy"), Map.entry("디도서","Titus"),
        Map.entry("빌레몬서","Philemon"), Map.entry("히브리서","Hebrews"),
        Map.entry("야고보서","James"), Map.entry("베드로전서","1 Peter"),
        Map.entry("베드로후서","2 Peter"), Map.entry("요한일서","1 John"),
        Map.entry("요한이서","2 John"), Map.entry("요한삼서","3 John"),
        Map.entry("유다서","Jude"), Map.entry("요한계시록","Revelation")
    );

    // 표준 영어 → bible_data_esv.json 실제 키 (로마 숫자 표기)
    private static final Map<String, String> EN_TO_ESV = Map.ofEntries(
        Map.entry("1 Samuel","I Samuel"), Map.entry("2 Samuel","II Samuel"),
        Map.entry("1 Kings","I Kings"), Map.entry("2 Kings","II Kings"),
        Map.entry("1 Chronicles","I Chronicles"), Map.entry("2 Chronicles","II Chronicles"),
        Map.entry("1 Corinthians","I Corinthians"), Map.entry("2 Corinthians","II Corinthians"),
        Map.entry("1 Thessalonians","I Thessalonians"), Map.entry("2 Thessalonians","II Thessalonians"),
        Map.entry("1 Timothy","I Timothy"), Map.entry("2 Timothy","II Timothy"),
        Map.entry("1 Peter","I Peter"), Map.entry("2 Peter","II Peter"),
        Map.entry("1 John","I John"), Map.entry("2 John","II John"),
        Map.entry("3 John","III John"), Map.entry("Revelation","Revelation of John")
    );

    private final Map<String, Map<String, Map<String, String>>> krv;
    private final Map<String, Map<String, Map<String, String>>> nkv;
    private final Map<String, Map<String, Map<String, String>>> esv;
    private final Map<String, Map<String, Map<String, String>>> tb;
    private Version currentVersion = Version.KRV;

    private static final String CACHE_FILE = "bible_cache.dat";

    @SuppressWarnings("unchecked")
    public BibleData(String krvPath, String nkvPath, String esvPath, String tbPath) throws IOException {
        Map<String,Map<String,Map<String,String>>> _krv = null, _nkv = null, _esv = null, _tb = null;

        // 캐시가 모든 JSON보다 최신이면 캐시에서 로드
        Path cache = Path.of(CACHE_FILE);
        if (Files.exists(cache)) {
            long cacheMod = Files.getLastModifiedTime(cache).toMillis();
            boolean fresh = Stream.of(krvPath, nkvPath, esvPath, tbPath)
                .allMatch(p -> { try { return !Files.exists(Path.of(p)) ||
                    Files.getLastModifiedTime(Path.of(p)).toMillis() <= cacheMod; }
                    catch (IOException e) { return false; } });
            if (fresh) {
                try (ObjectInputStream in = new ObjectInputStream(
                        new GZIPInputStream(new FileInputStream(CACHE_FILE)))) {
                    _krv = (Map<String,Map<String,Map<String,String>>>) in.readObject();
                    _nkv = (Map<String,Map<String,Map<String,String>>>) in.readObject();
                    _esv = (Map<String,Map<String,Map<String,String>>>) in.readObject();
                    _tb  = (Map<String,Map<String,Map<String,String>>>) in.readObject();
                    System.out.println("성경 데이터 캐시 로드 완료");
                } catch (Exception e) {
                    System.err.println("캐시 로드 실패, JSON 재로드: " + e.getMessage());
                }
            }
        }

        if (_krv == null) {
            // JSON 4개 병렬 로드
            CompletableFuture<Map<String,Map<String,Map<String,String>>>> krvF =
                CompletableFuture.supplyAsync(() -> loadUnchecked(krvPath));
            CompletableFuture<Map<String,Map<String,Map<String,String>>>> nkvF =
                CompletableFuture.supplyAsync(() -> loadUnchecked(nkvPath));
            CompletableFuture<Map<String,Map<String,Map<String,String>>>> esvF =
                CompletableFuture.supplyAsync(() -> loadUnchecked(esvPath));
            CompletableFuture<Map<String,Map<String,Map<String,String>>>> tbF =
                CompletableFuture.supplyAsync(() -> loadUnchecked(tbPath));
            try {
                CompletableFuture.allOf(krvF, nkvF, esvF, tbF).join();
                _krv = krvF.get(); _nkv = nkvF.get(); _esv = esvF.get(); _tb = tbF.get();
            } catch (Exception e) {
                throw new IOException("성경 데이터 로드 실패", e);
            }
            // 캐시 저장 (백그라운드)
            final var fKrv = _krv; final var fNkv = _nkv;
            final var fEsv = _esv; final var fTb  = _tb;
            CompletableFuture.runAsync(() -> {
                try (ObjectOutputStream out = new ObjectOutputStream(
                        new GZIPOutputStream(new FileOutputStream(CACHE_FILE)))) {
                    out.writeObject(fKrv); out.writeObject(fNkv);
                    out.writeObject(fEsv); out.writeObject(fTb);
                    System.out.println("성경 데이터 캐시 저장 완료");
                } catch (Exception e) {
                    System.err.println("캐시 저장 실패: " + e.getMessage());
                }
            });
            System.out.println("성경 데이터 로드 완료 (개역개정 + 새번역 + ESV + TB)");
        }

        krv = _krv; nkv = _nkv; esv = _esv; tb = _tb;
    }

    private static Map<String, Map<String, Map<String, String>>> loadUnchecked(String path) {
        try { return load(path); } catch (IOException e) { throw new RuntimeException(e); }
    }

    private static Map<String, Map<String, Map<String, String>>> load(String path) throws IOException {
        if (!Files.exists(Path.of(path))) {
            System.err.println("경고: 파일 없음 - " + path);
            return new LinkedHashMap<>();
        }
        Gson gson = new Gson();
        Type type = new TypeToken<Map<String, Map<String, Map<String, String>>>>() {}.getType();
        try (var reader = Files.newBufferedReader(Path.of(path), StandardCharsets.UTF_8)) {
            return gson.fromJson(reader, type);
        }
    }

    public void setVersion(Version v) { this.currentVersion = v; }
    public Version getVersion() { return currentVersion; }

    public String getVersionLabel() {
        return currentVersion == Version.NKV ? "새번역성경" : "개역개정4판";
    }

    private Map<String, Map<String, Map<String, String>>> current() {
        return currentVersion == Version.NKV ? nkv : krv;
    }

    public List<Verse> getVerses(ParsedQuery q) {
        Map<String, Map<String, String>> bookData = current().get(q.book);
        if (bookData == null) return Collections.emptyList();

        List<Verse> out = new ArrayList<>();
        for (int c = q.c1; c <= q.c2; c++) {
            Map<String, String> chapter = bookData.getOrDefault(String.valueOf(c), Collections.emptyMap());
            int vs = (c == q.c1) ? q.v1 : 1;
            int ve = (c == q.c2) ? q.v2 : 999;
            for (int v = vs; v <= ve; v++) {
                String text = chapter.get(String.valueOf(v));
                if (text != null) out.add(new Verse(q.book, c, v, text));
            }
        }
        return out;
    }

    public List<Verse> searchKeyword(String keyword) {
        List<Verse> out = new ArrayList<>();
        for (var bookEntry : current().entrySet()) {
            for (var chapEntry : bookEntry.getValue().entrySet()) {
                for (var vEntry : chapEntry.getValue().entrySet()) {
                    if (vEntry.getValue().contains(keyword)) {
                        out.add(new Verse(
                            bookEntry.getKey(),
                            Integer.parseInt(chapEntry.getKey()),
                            Integer.parseInt(vEntry.getKey()),
                            vEntry.getValue()
                        ));
                    }
                }
            }
        }
        out.sort(Comparator.comparing((Verse v) -> v.book)
                           .thenComparingInt(v -> v.chapter)
                           .thenComparingInt(v -> v.verse));
        return out;
    }

    public List<Verse> searchKeywordInBook(String bookName, String keyword) {
        List<Verse> out = new ArrayList<>();
        Map<String, Map<String, String>> bookData = current().get(bookName);
        if (bookData == null) return out;
        for (var chapEntry : bookData.entrySet()) {
            for (var vEntry : chapEntry.getValue().entrySet()) {
                if (vEntry.getValue().contains(keyword)) {
                    out.add(new Verse(
                        bookName,
                        Integer.parseInt(chapEntry.getKey()),
                        Integer.parseInt(vEntry.getKey()),
                        vEntry.getValue()
                    ));
                }
            }
        }
        out.sort(Comparator.comparingInt((Verse v) -> v.chapter)
                           .thenComparingInt(v -> v.verse));
        return out;
    }

    public VerseTranslation getTranslation(String krBook, int chapter, int verse) {
        String ch = String.valueOf(chapter);
        String v  = String.valueOf(verse);

        String enBook  = KR_TO_EN.getOrDefault(krBook, krBook);
        String esvBook = EN_TO_ESV.getOrDefault(enBook, enBook);

        String esvText = Optional.ofNullable(esv.get(esvBook))
            .map(c2 -> c2.get(ch)).map(vs -> vs.get(v)).orElse("");
        String tbText  = Optional.ofNullable(tb.get(enBook))
            .map(c2 -> c2.get(ch)).map(vs -> vs.get(v)).orElse("");

        return new VerseTranslation(esvText, tbText);
    }

    public Set<String> bookNames() {
        return current().keySet();
    }
}
