package com.bible.service;

import com.bible.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@Service
public class BibleService {

    @Value("${bible.krv.path:bible_data.json}")
    private String krvPath;

    @Value("${bible.nkv.path:bible_data_nkv.json}")
    private String nkvPath;

    @Value("${bible.esv.path:bible_data_esv.json}")
    private String esvPath;

    @Value("${bible.tb.path:bible_data_tb.json}")
    private String tbPath;

    @Value("${bible.memo.path:memos.json}")
    private String memoPath;

    private volatile BibleData bibleData;
    private MemoManager memoManager;
    private CompletableFuture<Void> dataReady;

    @PostConstruct
    public void init() {
        memoManager = new MemoManager(memoPath);
        // 성경 데이터를 백그라운드에서 로드 (Tomcat 시작과 병렬 진행)
        dataReady = CompletableFuture.runAsync(() -> {
            try {
                bibleData = new BibleData(krvPath, nkvPath, esvPath, tbPath);
            } catch (IOException e) {
                throw new RuntimeException("성경 데이터 로드 실패", e);
            }
        });
    }

    private BibleData data() {
        if (!dataReady.isDone()) dataReady.join(); // 로드 완료까지 대기
        return bibleData;
    }

    // ─── 검색 ──────────────────────────────────────────────────────────────

    public List<Verse> search(String query, String ver) {
        BibleData.Version v = "nkv".equalsIgnoreCase(ver) ? BibleData.Version.NKV : BibleData.Version.KRV;
        data().setVersion(v);

        ParsedQuery pq = QueryParser.parse(query);
        if (pq == null) return null;
        return data().getVerses(pq);
    }

    public List<Verse> searchKeyword(String keyword, String ver) {
        setVersion(ver);
        return data().searchKeyword(keyword);
    }

    public String getVersionLabel(String ver) {
        return "nkv".equalsIgnoreCase(ver) ? "새번역성경" : "개역개정4판";
    }

    public Set<String> getBookNames() {
        return data().bookNames();
    }

    public String makeLabel(List<Verse> verses) {
        return QueryParser.makeLabel(verses);
    }

    private void setVersion(String ver) {
        BibleData.Version v = "nkv".equalsIgnoreCase(ver) ? BibleData.Version.NKV : BibleData.Version.KRV;
        data().setVersion(v);
    }

    public VerseTranslation getTranslation(String krBook, int chapter, int verse) {
        return data().getTranslation(krBook, chapter, verse);
    }

    // ─── 메모 ──────────────────────────────────────────────────────────────

    public MemoManager.Memo getMemo(String ref) {
        return memoManager.getMemo(ref).orElse(null);
    }

    public void saveMemo(String ref, String content) {
        memoManager.addMemo(ref, content);
    }

    public boolean deleteMemo(String ref) {
        return memoManager.deleteMemo(ref);
    }

    public Map<String, MemoManager.Memo> getAllMemos() {
        return memoManager.getAllMemos();
    }
}
