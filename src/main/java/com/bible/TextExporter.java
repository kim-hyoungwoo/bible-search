package com.bible;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;

public class TextExporter {

    public static String buildContent(List<Verse> verses, String label, String versionLabel) {
        StringBuilder sb = new StringBuilder();
        sb.append("[ ").append(versionLabel).append("  ").append(label).append(" ]\n\n");
        for (Verse v : verses) {
            String text = v.text.replaceAll("^\\[\\d+-\\d+절 합본\\] ", "");
            sb.append(String.format("%3d  %s%n", v.verse, text));
        }
        return sb.toString().trim();
    }

    public static void exportToFile(List<Verse> verses, String label, String versionLabel, String outPath) throws IOException {
        String content = buildContent(verses, label, versionLabel);
        // UTF-8 BOM for Windows Notepad compatibility
        byte[] bom = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        try (OutputStream os = new FileOutputStream(outPath)) {
            os.write(bom);
            os.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }

    public static void printToConsole(List<Verse> verses, String label, String versionLabel) {
        System.out.println();
        System.out.println("[ " + versionLabel + "  " + label + " ]");
        System.out.println("-".repeat(60));
        for (Verse v : verses) {
            String text = v.text.replaceAll("^\\[\\d+-\\d+절 합본\\] ", "");
            System.out.printf("%3d  %s%n", v.verse, text);
        }
        System.out.println("-".repeat(60));
        System.out.println("총 " + verses.size() + "절");
    }
}
