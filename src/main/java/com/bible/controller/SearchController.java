package com.bible.controller;

import com.bible.Verse;
import com.bible.VerseTranslation;
import com.bible.service.BibleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class SearchController {

    private final BibleService bibleService;

    public SearchController(BibleService bibleService) {
        this.bibleService = bibleService;
    }

    @GetMapping("/search")
    public ResponseEntity<?> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "krv") String ver) {

        List<Verse> verses = bibleService.search(q, ver);

        if (verses == null) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "형식을 인식하지 못했습니다. 예) 창 1:1-5, 시 23:1-6, 요 3:16"
            ));
        }
        if (verses.isEmpty()) {
            return ResponseEntity.ok(Map.of(
                "error", "구절을 찾을 수 없습니다: " + q
            ));
        }

        String label = bibleService.makeLabel(verses);
        String versionLabel = bibleService.getVersionLabel(ver);

        List<Map<String, Object>> verseList = new ArrayList<>();
        for (Verse v : verses) {
            VerseTranslation tr = bibleService.getTranslation(v.book, v.chapter, v.verse);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("book", v.book);
            m.put("chapter", v.chapter);
            m.put("verse", v.verse);
            m.put("text", v.text);
            m.put("esv", tr.esv);
            m.put("tb", tr.tb);
            verseList.add(m);
        }

        return ResponseEntity.ok(Map.of(
            "label", label,
            "versionLabel", versionLabel,
            "verses", verseList
        ));
    }

    @GetMapping("/books")
    public ResponseEntity<?> books() {
        return ResponseEntity.ok(Map.of("books", bibleService.getBookNames()));
    }
}
