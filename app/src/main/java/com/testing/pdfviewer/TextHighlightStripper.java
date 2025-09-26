package com.testing.pdfviewer;

import com.tom_roush.pdfbox.text.PDFTextStripper;
import com.tom_roush.pdfbox.text.TextPosition;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class TextHighlightStripper extends PDFTextStripper {

    private String palabraClave;
    private List<HighlightInfo> highlights = new ArrayList<>();

    public TextHighlightStripper(String palabraClave) throws IOException {
        super();
        this.palabraClave = palabraClave.toLowerCase();
    }

    @Override
    protected void processTextPosition(TextPosition text) {
        String unicode = text.getUnicode().toLowerCase();
        if (palabraClave.contains(unicode)) {
            // Guardamos coordenadas de la palabra o letra
            highlights.add(new HighlightInfo(
                    text.getXDirAdj(),
                    text.getYDirAdj(),
                    text.getWidthDirAdj(),
                    text.getHeightDir(),
                    getCurrentPageNo()
            ));
        }
        super.processTextPosition(text);
    }

    public List<HighlightInfo> getHighlights() {
        return highlights;
    }

    // Clase auxiliar para guardar rectángulos
    public static class HighlightInfo {
        public float x, y, width, height;
        public int page;

        public HighlightInfo(float x, float y, float width, float height, int page) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.page = page;
        }
    }
}
