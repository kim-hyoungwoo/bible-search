package com.bible;

import org.apache.poi.sl.usermodel.TextParagraph;
import org.apache.poi.sl.usermodel.VerticalAlignment;
import org.apache.poi.xslf.usermodel.*;

import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.io.*;
import java.util.List;

public class PptExporter {

    private static final Color BG_BLACK   = new Color(0x00, 0x00, 0x00);
    private static final Color BG_COVER   = new Color(0x0a, 0x0a, 0x14);
    private static final Color ORANGE     = new Color(0xFF, 0x99, 0x00);
    private static final Color GOLD       = new Color(0xF5, 0xC8, 0x42);
    private static final Color WHITE      = Color.WHITE;
    private static final Color RED        = new Color(0xFF, 0x44, 0x44);
    private static final Color CYAN_LIGHT = new Color(0xCF, 0xEC, 0xF3);
    private static final Color GRAY_VERSE = new Color(0x2F, 0xA0, 0x84);
    private static final Color GRAY_LINE  = new Color(0x33, 0x33, 0x55);
    private static final Color ESV_LABEL  = new Color(0xF5, 0xC8, 0x42); // 금색
    private static final Color MY_LABEL   = new Color(0x90, 0xD0, 0x90); // 연두색
    private static final Color TRANS_TEXT = new Color(0xB8, 0xD4, 0xEA); // 하늘색
    private static final String FONT = "맑은 고딕";

    public static byte[] exportToBytes(List<Verse> verses, List<VerseTranslation> translations,
                                        String label, String versionLabel,
                                        int versesPerSlide) throws IOException {
        XMLSlideShow pptx = build(verses, translations, label, versionLabel, versesPerSlide);
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        pptx.write(baos);
        pptx.close();
        return baos.toByteArray();
    }

    public static void export(List<Verse> verses, List<VerseTranslation> translations,
                              String label, String versionLabel,
                              int versesPerSlide, String outPath) throws IOException {
        XMLSlideShow pptx = build(verses, translations, label, versionLabel, versesPerSlide);
        try (FileOutputStream fos = new FileOutputStream(outPath)) {
            pptx.write(fos);
        }
        pptx.close();
    }

    private static XMLSlideShow build(List<Verse> verses, List<VerseTranslation> translations,
                                       String label, String versionLabel,
                                       int versesPerSlide) throws IOException {
        XMLSlideShow pptx = new XMLSlideShow();
        pptx.setPageSize(new Dimension(1280, 720));

        addCoverSlide(pptx, label, versionLabel);

        List<List<Verse>> groups = partition(verses, versesPerSlide);
        for (int gi = 0; gi < groups.size(); gi++) {
            List<Verse> group = groups.get(gi);
            int startIdx = gi * versesPerSlide;
            List<VerseTranslation> groupTrans = translations.subList(
                startIdx, Math.min(startIdx + versesPerSlide, translations.size()));
            addVerseSlide(pptx, group, groupTrans, label, versionLabel, versesPerSlide);
        }
        return pptx;
    }

    private static void addCoverSlide(XMLSlideShow pptx, String label, String versionLabel) {
        XSLFSlide slide = pptx.createSlide();
        setBackground(slide, BG_COVER);

        addText(slide, versionLabel + "  " + label,
            50, 25, 1180, 70, 30, GOLD, true, TextParagraph.TextAlign.CENTER);

        XSLFAutoShape line = slide.createAutoShape();
        line.setShapeType(org.apache.poi.sl.usermodel.ShapeType.LINE);
        line.setAnchor(new Rectangle2D.Double(150, 100, 980, 1));
        line.setFillColor(GRAY_LINE);
        line.setLineColor(GRAY_LINE);

        addText(slide, "⚠  반드시 성경책을 통해 한 번 더 체크하세요",
            50, 200, 1180, 90, 26, RED, true, TextParagraph.TextAlign.CENTER);

        addText(slide, "본 PPT는 보조 자료입니다. 오탈자가 있을 수 있습니다.",
            50, 310, 1180, 60, 22, CYAN_LIGHT, false, TextParagraph.TextAlign.CENTER);

        addText(slide, "이 페이지는 지우고 사용하세요.",
            50, 390, 1180, 60, 26, WHITE, true, TextParagraph.TextAlign.CENTER);
    }

    private static void addVerseSlide(XMLSlideShow pptx, List<Verse> group,
                                      List<VerseTranslation> groupTrans,
                                      String label, String versionLabel, int versesPerSlide) {
        XSLFSlide slide = pptx.createSlide();
        setBackground(slide, BG_BLACK);

        String slideLabel = (versionLabel.contains("새번역") ? "[새번역 " : "[") + label + "]";
        addText(slide, slideLabel,
            30, 10, 1220, 55, 40, ORANGE, false, TextParagraph.TextAlign.LEFT);

        if (versesPerSlide == 1) {
            Verse v = group.get(0);
            VerseTranslation tr = groupTrans.isEmpty() ? new VerseTranslation("", "") : groupTrans.get(0);
            addMixedVerseText(slide, v, tr, 30, 70, 1220, 645, 30);
        } else {
            int usableHeight = 640;
            int blockH = usableHeight / Math.max(group.size(), 1);
            int y = 60;
            for (int i = 0; i < group.size(); i++) {
                if (i > 0) addDivider(slide, y - 5);
                Verse v = group.get(i);
                VerseTranslation tr = i < groupTrans.size() ? groupTrans.get(i) : new VerseTranslation("", "");
                addMultiVerseBlock(slide, v, tr, y, blockH);
                y += blockH;
            }
        }
    }

    // 1절 모드: 한국어 본문(30pt, 가운데) + ESV/MY 번역(18pt, 가운데)
    private static void addMixedVerseText(XSLFSlide slide, Verse v, VerseTranslation tr,
                                           int x, int y, int w, int h, double fontSize) {
        XSLFTextBox box = slide.createTextBox();
        box.setAnchor(new Rectangle2D.Double(x, y, w, h));
        box.setVerticalAlignment(VerticalAlignment.MIDDLE);
        box.clearText();

        // 절 번호 + 한국어 본문
        XSLFTextParagraph mainPara = box.addNewTextParagraph();
        mainPara.setTextAlign(TextParagraph.TextAlign.LEFT);
        mainPara.setLineSpacing(145.0);

        XSLFTextRun numRun = mainPara.addNewTextRun();
        numRun.setText(v.verse + "  ");
        numRun.setFontSize(fontSize);
        numRun.setFontFamily(FONT);
        numRun.setFontColor(GRAY_VERSE);
        numRun.setBold(true);

        XSLFTextRun textRun = mainPara.addNewTextRun();
        textRun.setText(v.text);
        textRun.setFontSize(fontSize);
        textRun.setFontFamily(FONT);
        textRun.setFontColor(WHITE);

        // ESV 번역
        if (tr.hasEsv()) {
            addTranslationParagraph(box, "[ESV]  ", tr.esv, ESV_LABEL, 18.0);
        }

        // MY(인도네시아어) 번역
        if (tr.hasTb()) {
            addTranslationParagraph(box, "[TB]  ", tr.tb, MY_LABEL, 18.0);
        }

        box.setWordWrap(true);
    }

    // 2절 모드: 한국어 본문(30pt, 가운데) + ESV/MY 번역(16pt, 가운데)
    private static void addMultiVerseBlock(XSLFSlide slide, Verse v, VerseTranslation tr,
                                            int y, int blockH) {
        XSLFTextBox box = slide.createTextBox();
        box.setAnchor(new Rectangle2D.Double(30, y, 1220, blockH - 8));
        box.setVerticalAlignment(VerticalAlignment.TOP);
        box.clearText();

        // 절 번호 + 한국어 본문
        XSLFTextParagraph mainPara = box.addNewTextParagraph();
        mainPara.setTextAlign(TextParagraph.TextAlign.LEFT);
        mainPara.setLineSpacing(135.0);

        XSLFTextRun numRun = mainPara.addNewTextRun();
        numRun.setText(v.verse + "  ");
        numRun.setFontSize(30.0);
        numRun.setFontFamily(FONT);
        numRun.setFontColor(GRAY_VERSE);
        numRun.setBold(true);

        XSLFTextRun textRun = mainPara.addNewTextRun();
        textRun.setText(v.text);
        textRun.setFontSize(30.0);
        textRun.setFontFamily(FONT);
        textRun.setFontColor(WHITE);

        if (tr.hasEsv()) {
            addTranslationParagraph(box, "[ESV]  ", tr.esv, ESV_LABEL, 16.0);
        }
        if (tr.hasTb()) {
            addTranslationParagraph(box, "[TB]  ", tr.tb, MY_LABEL, 16.0);
        }

        box.setWordWrap(true);
    }

    private static void addTranslationParagraph(XSLFTextBox box, String label, String text,
                                                 Color labelColor, double fontSize) {
        XSLFTextParagraph para = box.addNewTextParagraph();
        para.setTextAlign(TextParagraph.TextAlign.LEFT);
        para.setLineSpacing(130.0);
        para.setSpaceBefore(4.0);

        XSLFTextRun labelRun = para.addNewTextRun();
        labelRun.setText(label);
        labelRun.setFontSize(fontSize);
        labelRun.setFontFamily(FONT);
        labelRun.setFontColor(labelColor);
        labelRun.setBold(true);

        XSLFTextRun textRun = para.addNewTextRun();
        textRun.setText(text);
        textRun.setFontSize(fontSize);
        textRun.setFontFamily(FONT);
        textRun.setFontColor(TRANS_TEXT);
    }

    private static void addText(XSLFSlide slide, String text,
                                 int x, int y, int w, int h,
                                 double fontSize, Color color, boolean bold,
                                 TextParagraph.TextAlign align) {
        XSLFTextBox box = slide.createTextBox();
        box.setAnchor(new Rectangle2D.Double(x, y, w, h));
        box.clearText();
        XSLFTextParagraph para = box.addNewTextParagraph();
        para.setTextAlign(align);
        XSLFTextRun run = para.addNewTextRun();
        run.setText(text);
        run.setFontSize(fontSize);
        run.setFontFamily(FONT);
        run.setFontColor(color);
        run.setBold(bold);
        box.setWordWrap(true);
    }

    private static void addDivider(XSLFSlide slide, int y) {
        XSLFAutoShape shape = slide.createAutoShape();
        shape.setShapeType(org.apache.poi.sl.usermodel.ShapeType.LINE);
        shape.setAnchor(new Rectangle2D.Double(30, y, 1220, 1));
        shape.setFillColor(GRAY_LINE);
        shape.setLineColor(GRAY_LINE);
    }

    private static void setBackground(XSLFSlide slide, Color color) {
        slide.getBackground().setFillColor(color);
    }

    private static <T> List<List<T>> partition(List<T> list, int size) {
        List<List<T>> parts = new java.util.ArrayList<>();
        for (int i = 0; i < list.size(); i += size) {
            parts.add(list.subList(i, Math.min(i + size, list.size())));
        }
        return parts;
    }
}
