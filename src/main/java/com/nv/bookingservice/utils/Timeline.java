package com.nv.bookingservice.utils;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPCellEvent;
import com.itextpdf.text.pdf.PdfPTable;

public class Timeline implements PdfPCellEvent {
    protected boolean isFirst;
    protected boolean isLast;
    protected BaseColor color;

    public Timeline(boolean isFirst, boolean isLast, BaseColor color) {
        this.isFirst = isFirst;
        this.isLast = isLast;
        this.color = color;
    }

    public void cellLayout(PdfPCell cell, Rectangle position, PdfContentByte[] canvases) {
        PdfContentByte cb = canvases[PdfPTable.LINECANVAS];
        cb.saveState();
        cb.setColorStroke(BaseColor.LIGHT_GRAY);
        cb.setLineWidth(0.5f);
        cb.setLineDash(3, 2);

        float x = position.getLeft() + 5;
        float top = position.getTop();
        float bottom = position.getBottom();

        if (isFirst) {
            cb.moveTo(x, bottom);
            cb.lineTo(x, top - 15);
        } else if (isLast) {
            cb.moveTo(x, top);
            cb.lineTo(x, top - 5);
        } else {
            cb.moveTo(x, bottom);
            cb.lineTo(x, top);
        }
        cb.stroke();

        cb.setLineDash(0);
        cb.setColorFill(BaseColor.WHITE);
        cb.setColorStroke(color);
        cb.setLineWidth(1.5f);
        if (isFirst) {
            float size = 3.0f;
            cb.rectangle(x - size, top - 12 - size, size * 2, size * 2);
        } else {
            cb.circle(x, top - 12, 3.5f);
        }

        cb.fillStroke();
        cb.restoreState();
    }
}