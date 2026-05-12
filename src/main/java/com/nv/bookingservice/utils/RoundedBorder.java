package com.nv.bookingservice.utils;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPCellEvent;
import com.itextpdf.text.pdf.PdfPTable;

public class RoundedBorder implements PdfPCellEvent {

    @Override
    public void cellLayout(PdfPCell cell,
                           Rectangle rect,
                           PdfContentByte[] canvas) {

        PdfContentByte cb = canvas[PdfPTable.LINECANVAS];

        cb.roundRectangle(
                rect.getLeft() + 1,
                rect.getBottom() + 1,
                rect.getWidth() - 2,
                rect.getHeight() - 2,
                6
        );

        cb.setColorStroke(new BaseColor(76, 125, 255));
//        cb.setLineWidth(1f);
        cb.stroke();
    }
}