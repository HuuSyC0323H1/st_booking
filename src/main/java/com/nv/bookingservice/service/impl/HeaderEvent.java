package com.nv.bookingservice.service.impl;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.io.InputStream;

class HeaderEvent extends PdfPageEventHelper {

    private PdfTemplate totalPageTemplate;

    private final BaseColor blueSentrip;
    private final Image logo;

    public HeaderEvent(BaseColor blueSentrip) throws Exception {
        this.blueSentrip = blueSentrip;

        InputStream is = getClass().getResourceAsStream("/static/Logo.png");
        logo = Image.getInstance(is.readAllBytes());
        logo.scaleToFit(80, 42);
    }

    @Override
    public void onStartPage(PdfWriter writer, Document document) {
        try {
            document.setMargins(24, 24, 65, 50);
            PdfPTable table = new PdfPTable(1);
            table.setTotalWidth(PageSize.A4.getWidth());
            table.setLockedWidth(true);

            PdfPCell cell = new PdfPCell();
            cell.setBackgroundColor(blueSentrip);
            cell.setBorder(Rectangle.NO_BORDER);
            cell.setPaddingLeft(19f);
            cell.setPaddingTop(9f);
            cell.setPaddingBottom(9f);
            cell.addElement(logo);

            table.addCell(cell);

            table.writeSelectedRows(
                    0, -1,
                    0,
                    PageSize.A4.getHeight(),
                    writer.getDirectContent()
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onOpenDocument(PdfWriter writer, Document document) {
        totalPageTemplate = writer.getDirectContent().createTemplate(30, 16);
    }

    @Override
    public void onEndPage(PdfWriter writer, Document document) {
        PdfContentByte canvas = writer.getDirectContent();
        Font font = new Font(Font.FontFamily.HELVETICA, 9);

        Phrase text = new Phrase(
                "Trang " + writer.getPageNumber() + " / ",
                font
        );

        float x = (document.right() + document.left()) / 2;
        float y = document.bottom() - 15;

        ColumnText.showTextAligned(canvas, Element.ALIGN_RIGHT, text, x, y, 0);
        canvas.addTemplate(totalPageTemplate, x, y);
    }

    @Override
    public void onCloseDocument(PdfWriter writer, Document document) {
        ColumnText.showTextAligned(
                totalPageTemplate,
                Element.ALIGN_LEFT,
                new Phrase(" " + writer.getPageNumber(), new Font(Font.FontFamily.HELVETICA, 9)),
                0, 0, 0
        );
    }
}