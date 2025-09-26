package com.testing.pdfviewer;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import com.github.barteksc.pdfviewer.PDFView;

import java.util.List;

public class OverlayView extends View {

    private List<HighlightMatch> matches;
    private int currentIndex = -1;
    private int currentPage = -1;
    private PDFView pdfView;

    private Paint paintOther;
    private Paint paintCurrent;

    public OverlayView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paintOther = new Paint();
        paintOther.setColor(0x55FF0000); // rojo semitransparente
        paintOther.setStyle(Paint.Style.FILL);

        paintCurrent = new Paint();
        paintCurrent.setColor(0xAAFFFF00); // amarillo
        paintCurrent.setStyle(Paint.Style.FILL);
    }

    public void setPDFView(PDFView pdfView) {
        this.pdfView = pdfView;
    }

    public void setMatches(List<HighlightMatch> matches) {
        this.matches = matches;
        invalidate();
    }

    public void setCurrentIndex(int index) {
        this.currentIndex = index;
        invalidate();
    }

    public void setCurrentPage(int page) {
        this.currentPage = page;
        invalidate();
    }
           @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (matches == null) return;

            for (int i = 0; i < matches.size(); i++) {
                HighlightMatch m = matches.get(i);

                if (m.pageIndex != currentPage) continue; // solo dibujar los de la página actual

                RectF rect = new RectF(m.x, m.y, m.x + m.width, m.y + m.height);

                if (i == currentIndex) {
                    canvas.drawRect(rect, paintCurrent);
                } else {
                    canvas.drawRect(rect, paintOther);
                }
            }
        }
/*    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (matches == null || pdfView == null) return;

        for (int i = 0; i < matches.size(); i++) {
            HighlightMatch m = matches.get(i);
            if (m.pageIndex != currentPage) continue;

            // Coordenadas exactas ajustadas a PDFView
            float pageHeight = pdfView.getHeight(); // en pt
            float scale = pdfView.getZoom();

            // Invertir Y
            float left = m.x * scale + pdfView.getCurrentXOffset();
            float top = (pageHeight - m.y - m.height) * scale + pdfView.getCurrentYOffset();
            float right = left + m.width * scale;
            float bottom = top + m.height * scale;

            if (i == currentIndex) {
                canvas.drawRect(left, top, right, bottom, paintCurrent);
            } else {
                canvas.drawRect(left, top, right, bottom, paintOther);
            }
        }
    }*/
}
