package com.bible.controller;

import com.bible.PptExporter;
import com.bible.TextExporter;
import com.bible.Verse;
import com.bible.VerseTranslation;
import com.bible.service.BibleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PptController {

    @Autowired
    private BibleService bibleService;

    @PostMapping("/ppt")
    public ResponseEntity<byte[]> generatePpt(@RequestBody Map<String, Object> body) throws IOException {
        List<Verse> verses = parseVerses(body);
        String label = (String) body.getOrDefault("label", "성경구절");
        String versionLabel = (String) body.getOrDefault("versionLabel", "개역개정4판");
        int vps = body.containsKey("versesPerSlide")
            ? ((Number) body.get("versesPerSlide")).intValue() : 1;

        boolean showEsv = Boolean.TRUE.equals(body.get("showEsv"));
        boolean showTb  = Boolean.TRUE.equals(body.get("showTb"));

        List<VerseTranslation> translations = new ArrayList<>();
        for (Verse v : verses) {
            VerseTranslation tr = bibleService.getTranslation(v.book, v.chapter, v.verse);
            translations.add(new VerseTranslation(
                showEsv ? tr.esv : "",
                showTb  ? tr.tb  : ""
            ));
        }

        byte[] pptBytes = PptExporter.exportToBytes(verses, translations, label, versionLabel, vps);

        String filename = URLEncoder.encode(label + ".pptx", StandardCharsets.UTF_8);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
            .contentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.presentationml.presentation"))
            .body(pptBytes);
    }

    @PostMapping("/txt")
    public ResponseEntity<byte[]> generateTxt(@RequestBody Map<String, Object> body) {
        List<Verse> verses = parseVerses(body);
        String label = (String) body.getOrDefault("label", "성경구절");
        String versionLabel = (String) body.getOrDefault("versionLabel", "개역개정4판");

        String content = TextExporter.buildContent(verses, label, versionLabel);
        // UTF-8 BOM for Windows Notepad
        byte[] bom = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] textBytes = content.getBytes(StandardCharsets.UTF_8);
        byte[] result = new byte[bom.length + textBytes.length];
        System.arraycopy(bom, 0, result, 0, bom.length);
        System.arraycopy(textBytes, 0, result, bom.length, textBytes.length);

        String filename = URLEncoder.encode(label + ".txt", StandardCharsets.UTF_8);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
            .contentType(MediaType.parseMediaType("text/plain;charset=UTF-8"))
            .body(result);
    }

    @SuppressWarnings("unchecked")
    private static List<Verse> parseVerses(Map<String, Object> body) {
        List<Map<String, Object>> raw = (List<Map<String, Object>>) body.get("verses");
        List<Verse> verses = new ArrayList<>();
        if (raw == null) return verses;
        for (Map<String, Object> m : raw) {
            verses.add(new Verse(
                (String) m.get("book"),
                ((Number) m.get("chapter")).intValue(),
                ((Number) m.get("verse")).intValue(),
                (String) m.get("text")
            ));
        }
        return verses;
    }
}
