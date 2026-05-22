package com.bible.controller;

import com.bible.MemoManager;
import com.bible.service.BibleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/memo")
public class MemoController {

    private final BibleService bibleService;

    public MemoController(BibleService bibleService) {
        this.bibleService = bibleService;
    }

    @GetMapping
    public ResponseEntity<?> getMemo(@RequestParam String ref) {
        MemoManager.Memo memo = bibleService.getMemo(ref);
        if (memo == null) return ResponseEntity.ok(Map.of("found", false));
        return ResponseEntity.ok(Map.of(
            "found", true,
            "reference", memo.reference,
            "content", memo.content,
            "createdAt", memo.createdAt
        ));
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllMemos() {
        return ResponseEntity.ok(bibleService.getAllMemos());
    }

    @PostMapping
    public ResponseEntity<?> saveMemo(@RequestBody Map<String, String> body) {
        String ref = body.get("ref");
        String content = body.get("content");
        if (ref == null || ref.isBlank() || content == null || content.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "ref, content 필수"));
        }
        bibleService.saveMemo(ref, content);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    @DeleteMapping
    public ResponseEntity<?> deleteMemo(@RequestParam String ref) {
        boolean deleted = bibleService.deleteMemo(ref);
        return ResponseEntity.ok(Map.of("ok", deleted));
    }
}
