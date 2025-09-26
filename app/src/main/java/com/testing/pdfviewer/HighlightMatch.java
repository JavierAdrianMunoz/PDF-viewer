package com.testing.pdfviewer;

class HighlightMatch {
    int pageIndex;
    float x, y, width, height;

    public HighlightMatch(int pageIndex, float x, float y, float width, float height) {
        this.pageIndex = pageIndex;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }
}
