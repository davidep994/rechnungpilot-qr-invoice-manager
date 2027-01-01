package com.davidepinna.rechnungpilot.pdf;

import com.davidepinna.rechnungpilot.qrbill.QrCodeGenerator;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfWriter;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class InvoicePdfGenerator {

    private static final float MM = 72f / 25.4f;
    private static final float PAGE_W = PageSize.A4.getWidth();
    private static final float PAGE_H = PageSize.A4.getHeight();
    private static final float STRIP_H = 105 * MM;
    private static final float RECEIPT_W = 62 * MM;
    private static final float QR_SIZE = 46 * MM;
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private InvoicePdfGenerator() {
    }

    public record Party(String name, String street, String buildingNumber,
                        String postalCode, String city, String country) {
        public String addressLine() {
            return (street + " " + buildingNumber).trim();
        }

        public String cityLine() {
            return (postalCode + " " + city).trim();
        }
    }

    public record Line(String description, BigDecimal quantity,
                       BigDecimal unitPriceNet, BigDecimal discountPercent,
                       BigDecimal vatRate, BigDecimal lineNet) {
    }

    public record VatGroup(BigDecimal rate, BigDecimal net, BigDecimal vat) {
    }

    public record Data(
            Party company, String vatNumber, Party customer,
            String invoiceNumber, LocalDate issueDate, LocalDate dueDate,
            String currency, List<Line> lines, BigDecimal subtotalNet,
            List<VatGroup> vatGroups, BigDecimal vatTotal,
            BigDecimal totalGross, String iban, String reference,
            String qrPayload) {
    }

    public static byte[] generate(Data data) {
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 0, 0, 0, 0);
            PdfWriter writer = PdfWriter.getInstance(document, output);
            document.open();
            PdfContentByte canvas = writer.getDirectContent();

            drawInvoice(canvas, data);
            drawQrStrip(canvas, data);

            document.close();
            return output.toByteArray();
        } catch (DocumentException | java.io.IOException e) {
            throw new IllegalStateException("Could not generate invoice PDF", e);
        }
    }

    private static void drawInvoice(PdfContentByte canvas, Data data)
            throws DocumentException, java.io.IOException {
        float left = 18 * MM;
        float right = PAGE_W - 18 * MM;
        float y = PAGE_H - 18 * MM;

        text(canvas, data.company().name(), left, y, 20, true);
        textRight(canvas, "Invoice", right, y, 20, true);
        y -= 16;
        text(canvas, data.company().addressLine(), left, y, 10, false);
        textRight(canvas, data.invoiceNumber(), right, y, 12, true);
        y -= 13;
        text(canvas, data.company().cityLine(), left, y, 10, false);
        textRight(canvas, "Issue date: " + DATE.format(data.issueDate()),
                right, y, 10, false);
        y -= 13;
        if (data.vatNumber() != null && !data.vatNumber().isBlank()) {
            text(canvas, "VAT " + data.vatNumber(), left, y, 10, false);
        }
        textRight(canvas, "Due date: " + DATE.format(data.dueDate()),
                right, y, 10, false);

        y -= 34;
        text(canvas, "Billed to", left, y, 10, true);
        y -= 15;
        text(canvas, data.customer().name(), left, y, 12, true);
        y -= 14;
        text(canvas, data.customer().addressLine(), left, y, 10, false);
        y -= 13;
        text(canvas, data.customer().cityLine(), left, y, 10, false);

        y -= 34;
        float qtyX = right - 190;
        float priceX = right - 125;
        float vatX = right - 62;
        text(canvas, "Description", left, y, 10, true);
        textRight(canvas, "Qty", qtyX, y, 10, true);
        textRight(canvas, "Unit net", priceX, y, 10, true);
        textRight(canvas, "VAT %", vatX, y, 10, true);
        textRight(canvas, "Line net", right, y, 10, true);
        y -= 7;
        line(canvas, left, y, right, y);
        y -= 16;

        for (Line item : data.lines()) {
            text(canvas, item.description(), left, y, 10, false);
            textRight(canvas, strip(item.quantity()), qtyX, y, 10, false);
            textRight(canvas, money(item.unitPriceNet()), priceX, y, 10, false);
            textRight(canvas, strip(item.vatRate()), vatX, y, 10, false);
            textRight(canvas, money(item.lineNet()), right, y, 10, false);
            y -= 15;
        }

        y -= 4;
        line(canvas, left, y, right, y);
        y -= 18;
        textRight(canvas, "Subtotal net", priceX, y, 10, false);
        textRight(canvas, money(data.subtotalNet()), right, y, 10, false);
        for (VatGroup group : data.vatGroups()) {
            y -= 14;
            textRight(canvas, "VAT " + strip(group.rate()) + "% on "
                    + money(group.net()), priceX, y, 10, false);
            textRight(canvas, money(group.vat()), right, y, 10, false);
        }
        y -= 18;
        textRight(canvas, "Total " + data.currency(), priceX, y, 12, true);
        textRight(canvas, money(data.totalGross()), right, y, 12, true);
    }

    private static void drawQrStrip(PdfContentByte canvas, Data data)
            throws DocumentException, java.io.IOException {
        canvas.saveState();
        canvas.setLineDash(3, 3, 0);
        canvas.setLineWidth(0.6f);
        canvas.moveTo(0, STRIP_H);
        canvas.lineTo(PAGE_W, STRIP_H);
        canvas.moveTo(RECEIPT_W, 0);
        canvas.lineTo(RECEIPT_W, STRIP_H);
        canvas.stroke();
        canvas.restoreState();

        float receiptLeft = 5 * MM;
        float y = STRIP_H - 8 * MM;
        text(canvas, "Empfangsschein", receiptLeft, y, 11, true);
        y -= 20;
        text(canvas, "Konto / Zahlbar an", receiptLeft, y, 7, true);
        y -= 10;
        text(canvas, formatIban(data.iban()), receiptLeft, y, 8, false);
        y -= 10;
        text(canvas, data.company().name(), receiptLeft, y, 8, false);
        y -= 10;
        text(canvas, data.company().addressLine(), receiptLeft, y, 8, false);
        y -= 10;
        text(canvas, data.company().cityLine(), receiptLeft, y, 8, false);
        y -= 16;
        text(canvas, "Referenz", receiptLeft, y, 7, true);
        y -= 10;
        text(canvas, formatReference(data.reference()), receiptLeft, y, 8, false);
        y -= 16;
        text(canvas, "Zahlbar durch", receiptLeft, y, 7, true);
        y -= 10;
        text(canvas, data.customer().name(), receiptLeft, y, 8, false);
        y -= 10;
        text(canvas, data.customer().addressLine(), receiptLeft, y, 8, false);
        y -= 10;
        text(canvas, data.customer().cityLine(), receiptLeft, y, 8, false);

        float amountY = 14 * MM;
        text(canvas, "Währung", receiptLeft, amountY + 11, 7, true);
        text(canvas, "Betrag", receiptLeft + 18 * MM, amountY + 11, 7, true);
        text(canvas, data.currency(), receiptLeft, amountY, 9, false);
        text(canvas, money(data.totalGross()),
                receiptLeft + 18 * MM, amountY, 9, false);

        float payLeft = RECEIPT_W + 5 * MM;
        y = STRIP_H - 8 * MM;
        text(canvas, "Zahlteil", payLeft, y, 11, true);

        Image qr = Image.getInstance(QrCodeGenerator.png(data.qrPayload(), 512));
        qr.scaleAbsolute(QR_SIZE, QR_SIZE);
        qr.setAbsolutePosition(payLeft, STRIP_H - 18 * MM - QR_SIZE);
        canvas.addImage(qr);

        float infoX = payLeft + QR_SIZE + 8 * MM;
        y = STRIP_H - 16 * MM;
        text(canvas, "Konto / Zahlbar an", infoX, y, 8, true);
        y -= 11;
        text(canvas, formatIban(data.iban()), infoX, y, 9, false);
        y -= 11;
        text(canvas, data.company().name(), infoX, y, 9, false);
        y -= 11;
        text(canvas, data.company().addressLine(), infoX, y, 9, false);
        y -= 11;
        text(canvas, data.company().cityLine(), infoX, y, 9, false);
        y -= 17;
        text(canvas, "Referenz", infoX, y, 8, true);
        y -= 11;
        text(canvas, formatReference(data.reference()), infoX, y, 9, false);
        y -= 17;
        text(canvas, "Zusätzliche Informationen", infoX, y, 8, true);
        y -= 11;
        text(canvas, "Invoice " + data.invoiceNumber(), infoX, y, 9, false);
        y -= 17;
        text(canvas, "Zahlbar durch", infoX, y, 8, true);
        y -= 11;
        text(canvas, data.customer().name(), infoX, y, 9, false);
        y -= 11;
        text(canvas, data.customer().addressLine(), infoX, y, 9, false);
        y -= 11;
        text(canvas, data.customer().cityLine(), infoX, y, 9, false);

        text(canvas, "Währung", payLeft, amountY + 11, 7, true);
        text(canvas, "Betrag", payLeft + 18 * MM, amountY + 11, 7, true);
        text(canvas, data.currency(), payLeft, amountY, 9, false);
        text(canvas, money(data.totalGross()),
                payLeft + 18 * MM, amountY, 9, false);
    }

    private static void text(PdfContentByte canvas, String value,
                             float x, float y, float size, boolean bold)
            throws DocumentException, java.io.IOException {
        canvas.beginText();
        canvas.setFontAndSize(font(bold), size);
        canvas.setColorFill(Color.BLACK);
        canvas.showTextAligned(PdfContentByte.ALIGN_LEFT,
                value == null ? "" : value, x, y, 0);
        canvas.endText();
    }

    private static void textRight(PdfContentByte canvas, String value,
                                  float x, float y, float size, boolean bold)
            throws DocumentException, java.io.IOException {
        canvas.beginText();
        canvas.setFontAndSize(font(bold), size);
        canvas.setColorFill(Color.BLACK);
        canvas.showTextAligned(PdfContentByte.ALIGN_RIGHT,
                value == null ? "" : value, x, y, 0);
        canvas.endText();
    }

    private static BaseFont font(boolean bold)
            throws DocumentException, java.io.IOException {
        return BaseFont.createFont(
                bold ? BaseFont.HELVETICA_BOLD : BaseFont.HELVETICA,
                BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
    }

    private static void line(PdfContentByte canvas,
                             float x1, float y1, float x2, float y2) {
        canvas.saveState();
        canvas.setLineWidth(0.6f);
        canvas.moveTo(x1, y1);
        canvas.lineTo(x2, y2);
        canvas.stroke();
        canvas.restoreState();
    }

    private static String money(BigDecimal value) {
        return value.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }

    private static String strip(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    private static String formatIban(String iban) {
        String compact = iban.replaceAll("\\s", "");
        return compact.replaceAll("(.{4})", "$1 ").trim();
    }

    private static String formatReference(String reference) {
        if (reference.matches("[0-9]{27}")) {
            return reference.substring(0, 2) + " "
                    + reference.substring(2, 7) + " "
                    + reference.substring(7, 12) + " "
                    + reference.substring(12, 17) + " "
                    + reference.substring(17, 22) + " "
                    + reference.substring(22);
        }
        return reference.replaceAll("(.{4})", "$1 ").trim();
    }
}