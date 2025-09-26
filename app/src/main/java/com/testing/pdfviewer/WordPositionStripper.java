package com.testing.pdfviewer;

import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;
import com.tom_roush.pdfbox.text.TextPosition;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class WordPositionStripper extends PDFTextStripper {

    private String palabraClave;
    private List<HighlightMatch> matches = new ArrayList<>();

    private StringBuilder currentWord = new StringBuilder();
    private float startX, startY, width, height;
    private boolean inWord = false;
    private int currentPage = 1;

    public WordPositionStripper(String palabraClave) throws IOException {
        super();
        this.palabraClave = palabraClave.toLowerCase();
        setSortByPosition(true);
    }

    @Override
    protected void startPage(com.tom_roush.pdfbox.pdmodel.PDPage page) throws IOException {
        super.startPage(page);
        currentPage = getCurrentPageNo();
    }

    @Override
    protected void processTextPosition(TextPosition text) {
        String unicode = text.getUnicode();

        if (unicode.trim().isEmpty()) {
            // Fin de palabra
            if (inWord) checkWord();
            inWord = false;
            currentWord.setLength(0);
            return;
        }

        if (!inWord) {
            inWord = true;
            startX = text.getXDirAdj();
            startY = text.getYDirAdj();
            width = text.getWidthDirAdj();
            height = text.getHeightDir();
        } else {
            width = (text.getXDirAdj() + text.getWidthDirAdj()) - startX;
            height = Math.max(height, text.getHeightDir());
        }

        currentWord.append(unicode);
    }

    @Override
    protected void endPage(com.tom_roush.pdfbox.pdmodel.PDPage page) throws IOException {
        if (inWord) checkWord();
        inWord = false;
        currentWord.setLength(0);
        super.endPage(page);
    }

    private void checkWord() {
        if (currentWord.toString().toLowerCase().contains(palabraClave)) {
            matches.add(new HighlightMatch(currentPage, startX, startY, width, height));
        }
    }

    public List<HighlightMatch> getMatches() {
        return matches;
    }
}
