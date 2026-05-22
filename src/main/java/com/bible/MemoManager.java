package com.bible;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class MemoManager {

    public static class Memo {
        public String reference;
        public String content;
        public String createdAt;

        public Memo(String reference, String content) {
            this.reference = reference;
            this.content = content;
            this.createdAt = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        }
    }

    private final Path memoFile;
    private final Map<String, Memo> memos;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public MemoManager(String memoPath) {
        this.memoFile = Path.of(memoPath);
        this.memos = load();
    }

    private Map<String, Memo> load() {
        if (!Files.exists(memoFile)) return new LinkedHashMap<>();
        try {
            String json = Files.readString(memoFile, StandardCharsets.UTF_8);
            Type type = new TypeToken<Map<String, Memo>>() {}.getType();
            Map<String, Memo> loaded = gson.fromJson(json, type);
            return loaded != null ? loaded : new LinkedHashMap<>();
        } catch (IOException e) {
            return new LinkedHashMap<>();
        }
    }

    private void save() {
        try {
            Files.writeString(memoFile, gson.toJson(memos), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("메모 저장 실패: " + e.getMessage());
        }
    }

    public void addMemo(String reference, String content) {
        memos.put(reference, new Memo(reference, content));
        save();
    }

    public Optional<Memo> getMemo(String reference) {
        return Optional.ofNullable(memos.get(reference));
    }

    public boolean deleteMemo(String reference) {
        boolean removed = memos.remove(reference) != null;
        if (removed) save();
        return removed;
    }

    public Map<String, Memo> getAllMemos() {
        return Collections.unmodifiableMap(memos);
    }

    public int count() {
        return memos.size();
    }
}
