package com.aquatrack.billing.service;

import com.aquatrack.billing.dto.response.InvoiceDetails;
import com.aquatrack.billing.dto.response.InvoiceLineItemResponse;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.LineSeparator;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.VerticalAlignment;
import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
public class InvoicePdfService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
    private static final float MARGIN = 45;
    private static final DeviceRgb PRIMARY_COLOR = new DeviceRgb(15, 155, 142);   // --tide
    private static final DeviceRgb INK_COLOR = new DeviceRgb(11, 37, 69);         // --ink
    private static final DeviceRgb LIGHT_BG = new DeviceRgb(213, 240, 236);       // --tide-dim
    private static final DeviceRgb TEXT_GRAY = new DeviceRgb(120, 120, 120);
    private static final DeviceRgb BORDER_GRAY = new DeviceRgb(224, 228, 232);
    private static final DeviceRgb GREEN = new DeviceRgb(34, 197, 94);
    private static final DeviceRgb RED = new DeviceRgb(239, 68, 68);

    public byte[] generateInvoicePdf(InvoiceDetails invoice) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc, PageSize.A4);
            document.setMargins(MARGIN, MARGIN, MARGIN, MARGIN);

            float contentWidth = document.getPageEffectiveArea(PageSize.A4).getWidth();

            addBrandHeader(document, contentWidth);
            addInvoiceTitleAndMeta(document, invoice, contentWidth);
            addBillToAndDetails(document, invoice, contentWidth);
            addLineItemsTable(document, invoice, contentWidth);
            addTotalsSummary(document, invoice, contentWidth);
            addProfessionalFooter(document, invoice, contentWidth);

            document.close();
            log.info("PDF generated for invoice {}", invoice.invoiceNumber());
            return outputStream.toByteArray();
        } catch (Exception e) {
            log.error("Error generating PDF for invoice {}: {}", invoice.invoiceNumber(), e.getMessage(), e);
            throw new RuntimeException("Failed to generate invoice PDF", e);
        }
    }

    private void addBrandHeader(Document document, float contentWidth) {
        document.add(new Paragraph("AquaTrack")
                .setFontSize(18).setBold().setFontColor(PRIMARY_COLOR).setMarginBottom(2));
        document.add(new Paragraph("Water Delivery Billing System")
                .setFontSize(8).setFontColor(TEXT_GRAY).setMarginBottom(10));

        LineSeparator rule = new LineSeparator(new SolidLine(1.5f));
        rule.setStrokeColor(PRIMARY_COLOR);
        rule.setWidth(contentWidth);
        rule.setMarginBottom(16);
        document.add(rule);
    }

    private void addInvoiceTitleAndMeta(Document document, InvoiceDetails invoice, float contentWidth) {
        document.add(new Paragraph("INVOICE").setFontSize(28).setBold().setFontColor(INK_COLOR).setMarginBottom(14));

        // Invoice number / status row — equal columns, top-aligned
        Table metaTable = new Table(new float[]{1, 1}).useAllAvailableWidth();
        metaTable.setWidth(contentWidth);

        boolean paid = invoice.status().toString().equals("PAID");
        metaTable.addCell(labelValueCell("INVOICE NUMBER", invoice.invoiceNumber(), PRIMARY_COLOR, TextAlignment.LEFT));
        metaTable.addCell(labelValueCell("STATUS", invoice.status().toString(), paid ? GREEN : RED, TextAlignment.RIGHT));
        document.add(metaTable);

        // Three equal date columns — same treatment, no lopsided widths
        Table dateTable = new Table(new float[]{1, 1, 1}).useAllAvailableWidth();
        dateTable.setWidth(contentWidth);
        dateTable.setMarginTop(14);

        addDateCell(dateTable, "ISSUE DATE", invoice.issuedAt().format(TIME_FORMAT));
        if (invoice.paidAt() != null) {
            addDateCell(dateTable, "PAYMENT DATE", invoice.paidAt().format(TIME_FORMAT));
        } else {
            // Due date is relative to when the invoice was issued, not the
            // billing period — a back-billed period (e.g. July invoiced in
            // August) would otherwise produce a due date before the issue
            // date, which makes no sense.
            addDateCell(dateTable, "DUE DATE", invoice.issuedAt().toLocalDate().plusDays(7).format(DATE_FORMAT));
        }
        addDateCell(dateTable, "BILLING PERIOD",
                invoice.periodStart().format(DATE_FORMAT) + " – " + invoice.periodEnd().format(DATE_FORMAT));

        document.add(dateTable);
        document.add(new Paragraph("\n"));
    }

    private Cell labelValueCell(String label, String value, DeviceRgb valueColor, TextAlignment align) {
        return new Cell()
                .add(new Paragraph(label).setFontSize(8).setFontColor(TEXT_GRAY).setMarginBottom(3))
                .add(new Paragraph(value).setFontSize(13).setBold().setFontColor(valueColor))
                .setBorder(Border.NO_BORDER)
                .setTextAlignment(align)
                .setPadding(0);
    }

    private void addDateCell(Table table, String label, String value) {
        table.addCell(new Cell()
                .add(new Paragraph(label).setFontSize(7.5f).setFontColor(TEXT_GRAY).setMarginBottom(4))
                .add(new Paragraph(value).setFontSize(10).setBold())
                .setBorder(Border.NO_BORDER)
                .setBorderBottom(new SolidBorder(BORDER_GRAY, 1f))
                .setVerticalAlignment(VerticalAlignment.TOP)
                .setPaddingBottom(8)
                .setPaddingTop(0)
                .setPaddingLeft(0)
                .setPaddingRight(6));
    }

    private void addBillToAndDetails(Document document, InvoiceDetails invoice, float contentWidth) {
        Table wrapper = new Table(new float[]{1, 1}).useAllAvailableWidth();
        wrapper.setWidth(contentWidth);
        wrapper.setBorder(new SolidBorder(BORDER_GRAY, 1f));

        // BILL TO — tinted panel
        Cell billToCell = new Cell()
                .add(new Paragraph("BILL TO").setFontSize(9).setBold().setFontColor(PRIMARY_COLOR).setMarginBottom(6))
                .add(new Paragraph(invoice.customerName()).setFontSize(12).setBold().setMarginBottom(2))
                .add(new Paragraph(invoice.areaName()).setFontSize(9.5f).setFontColor(TEXT_GRAY).setMarginBottom(4))
                .add(new Paragraph(invoice.deliveryAddress()).setFontSize(9))
                .setBackgroundColor(LIGHT_BG)
                .setBorder(Border.NO_BORDER)
                .setBorderRight(new SolidBorder(BORDER_GRAY, 1f))
                .setPadding(14)
                .setVerticalAlignment(VerticalAlignment.TOP);
        wrapper.addCell(billToCell);

        // Plant / price / subscription — same padding & top alignment as billTo
        Cell detailsCell = new Cell()
                .setBorder(Border.NO_BORDER)
                .setPadding(14)
                .setVerticalAlignment(VerticalAlignment.TOP);

        detailsCell.add(labelledLine("PLANT", invoice.plantName()));
        detailsCell.add(labelledLine("PRICE PER CAN", "Rs " + String.format("%.2f", invoice.pricePerCane())));
        detailsCell.add(labelledLineNoMargin("SUBSCRIPTION ID", "#" + invoice.subscriptionId()));
        wrapper.addCell(detailsCell);

        document.add(wrapper);
        document.add(new Paragraph("\n"));
    }

    private Paragraph labelledLine(String label, String value) {
        return new Paragraph()
                .add(new com.itextpdf.layout.element.Text(label + "\n").setFontSize(9).setBold().setFontColor(PRIMARY_COLOR))
                .add(new com.itextpdf.layout.element.Text(value).setFontSize(11.5f).setBold())
                .setMarginBottom(10);
    }

    private Paragraph labelledLineNoMargin(String label, String value) {
        return new Paragraph()
                .add(new com.itextpdf.layout.element.Text(label + "\n").setFontSize(9).setBold().setFontColor(PRIMARY_COLOR))
                .add(new com.itextpdf.layout.element.Text(value).setFontSize(10).setFontColor(TEXT_GRAY))
                .setMarginBottom(0);
    }

    private void addLineItemsTable(Document document, InvoiceDetails invoice, float contentWidth) {
        Table table = new Table(new float[]{1.4f, 0.8f, 1f, 1f}).useAllAvailableWidth();
        table.setWidth(contentWidth);
        table.setBorder(new SolidBorder(BORDER_GRAY, 1f));

        // Headers now match their column's data alignment exactly
        addTableHeaderCell(table, "Delivery Date", TextAlignment.LEFT);
        addTableHeaderCell(table, "Cans", TextAlignment.RIGHT);
        addTableHeaderCell(table, "Status", TextAlignment.RIGHT);
        addTableHeaderCell(table, "Amount", TextAlignment.RIGHT);

        boolean alternateRow = false;
        for (InvoiceLineItemResponse lineItem : invoice.lineItems()) {
            Color bg = alternateRow ? new DeviceRgb(249, 250, 251) : ColorConstants.WHITE;
            addLineItemCell(table, lineItem.deliveryDate().format(DATE_FORMAT), bg, TextAlignment.LEFT);
            addLineItemCell(table, lineItem.deliveredCans().toString(), bg, TextAlignment.RIGHT);
            addLineItemCell(table, lineItem.status().toString(), bg, TextAlignment.RIGHT);
            addLineItemCell(table, "Rs " + String.format("%.2f", lineItem.lineAmount()), bg, TextAlignment.RIGHT);
            alternateRow = !alternateRow;
        }

        document.add(table);
    }

    private void addTableHeaderCell(Table table, String text, TextAlignment align) {
        // addHeaderCell (not addCell) registers this as part of the table's
        // repeating header — iText redraws it at the top of every page the
        // table spans, instead of it only appearing once on page 1.
        table.addHeaderCell(new Cell()
                .add(new Paragraph(text).setFontSize(9).setBold().setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(PRIMARY_COLOR)
                .setPadding(9)
                .setTextAlignment(align)
                .setBorder(Border.NO_BORDER));
    }

    private void addLineItemCell(Table table, String text, Color bgColor, TextAlignment align) {
        table.addCell(new Cell()
                .add(new Paragraph(text).setFontSize(10))
                .setBackgroundColor(bgColor)
                .setPadding(9)
                .setTextAlignment(align)
                .setBorder(Border.NO_BORDER)
                .setBorderBottom(new SolidBorder(BORDER_GRAY, 0.75f)));
    }

    private void addTotalsSummary(Document document, InvoiceDetails invoice, float contentWidth) {
        document.add(new Paragraph("\n"));

        Table totalsTable = new Table(new float[]{1.6f, 1}).useAllAvailableWidth();
        totalsTable.setWidth(320);
        totalsTable.setHorizontalAlignment(HorizontalAlignment.RIGHT);

        totalsTable.addCell(new Cell()
                .add(new Paragraph("Cans delivered").setFontSize(10).setFontColor(TEXT_GRAY))
                .setBorder(Border.NO_BORDER).setPadding(6).setPaddingLeft(0));
        totalsTable.addCell(new Cell()
                .add(new Paragraph(invoice.totalCans().toString()).setFontSize(10))
                .setBorder(Border.NO_BORDER).setPadding(6).setPaddingRight(0)
                .setTextAlignment(TextAlignment.RIGHT));

        totalsTable.addCell(new Cell()
                .add(new Paragraph("TOTAL AMOUNT DUE").setFontSize(11).setBold())
                .setBackgroundColor(PRIMARY_COLOR).setFontColor(ColorConstants.WHITE)
                .setPadding(12).setBorder(Border.NO_BORDER)
                .setVerticalAlignment(VerticalAlignment.MIDDLE));
        totalsTable.addCell(new Cell()
                .add(new Paragraph("Rs " + String.format("%.2f", invoice.totalAmount())).setFontSize(14).setBold())
                .setBackgroundColor(PRIMARY_COLOR).setFontColor(ColorConstants.WHITE)
                .setTextAlignment(TextAlignment.RIGHT).setPadding(12).setBorder(Border.NO_BORDER)
                .setVerticalAlignment(VerticalAlignment.MIDDLE));

        document.add(totalsTable);
    }

    private void addProfessionalFooter(Document document, InvoiceDetails invoice, float contentWidth) {
        document.add(new Paragraph("\n\n"));

        LineSeparator rule = new LineSeparator(new SolidLine(0.75f));
        rule.setStrokeColor(BORDER_GRAY);
        rule.setWidth(contentWidth);
        rule.setMarginBottom(14);
        document.add(rule);

        Table footerTable = new Table(new float[]{1, 1}).useAllAvailableWidth();
        footerTable.setWidth(contentWidth);

        footerTable.addCell(new Cell()
                .add(new Paragraph("PAYMENT TERMS").setFontSize(8.5f).setBold().setFontColor(PRIMARY_COLOR).setMarginBottom(4))
                .add(new Paragraph("Payment due within 7 days of the invoice date.").setFontSize(8.5f))
                .setBorder(Border.NO_BORDER).setPadding(0).setVerticalAlignment(VerticalAlignment.TOP));

        String ownerContact = invoice.plantOwnerName() != null
                ? invoice.plantOwnerName() + (invoice.plantOwnerPhone() != null ? " · " + invoice.plantOwnerPhone() : "")
                : "Contact your plant owner for billing inquiries.";

        footerTable.addCell(new Cell()
                .add(new Paragraph("CONTACT").setFontSize(8.5f).setBold().setFontColor(PRIMARY_COLOR).setMarginBottom(4))
                .add(new Paragraph(ownerContact).setFontSize(8.5f))
                .setBorder(Border.NO_BORDER).setTextAlignment(TextAlignment.RIGHT).setPadding(0)
                .setVerticalAlignment(VerticalAlignment.TOP));

        document.add(footerTable);

        document.add(new Paragraph("Electronically generated invoice · " + invoice.invoiceNumber() + " · No signature required")
                .setFontSize(7).setFontColor(TEXT_GRAY)
                .setTextAlignment(TextAlignment.CENTER).setMarginTop(18));
    }

}