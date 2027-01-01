package com.davidepinna.rechnungpilot.payment;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class Camt054Parser {

    private Camt054Parser() {
    }

    public record Entry(BigDecimal amount, String currency,
                        LocalDate bookingDate, String reference,
                        String bankReference) {
    }

    public static List<Entry> parse(byte[] xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature(
                    "http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setExpandEntityReferences(false);
            Document document = factory.newDocumentBuilder()
                    .parse(new ByteArrayInputStream(xml));

            List<Entry> entries = new ArrayList<>();
            NodeList nodes = document.getElementsByTagNameNS("*", "Ntry");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element entry = (Element) nodes.item(i);
                if (!"CRDT".equals(text(entry, "CdtDbtInd"))) {
                    continue;
                }
                Element amountElement = first(entry, "Amt");
                if (amountElement == null) {
                    continue;
                }
                BigDecimal amount = new BigDecimal(
                        amountElement.getTextContent().trim());
                String currency = amountElement.getAttribute("Ccy");
                String date = text(entry, "Dt");
                LocalDate bookingDate = date == null
                        ? LocalDate.now() : LocalDate.parse(date.trim());
                String reference = text(entry, "Ref");
                String bankReference = text(entry, "AcctSvcrRef");
                if (bankReference == null) {
                    bankReference = text(entry, "InstrId");
                }
                entries.add(new Entry(amount,
                        currency == null || currency.isBlank() ? "CHF" : currency,
                        bookingDate,
                        reference == null ? null : reference.trim(),
                        bankReference == null ? null : bankReference.trim()));
            }
            return entries;
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid camt.054 file", e);
        }
    }

    private static Element first(Element parent, String localName) {
        NodeList nodes = parent.getElementsByTagNameNS("*", localName);
        return nodes.getLength() == 0 ? null : (Element) nodes.item(0);
    }

    private static String text(Element parent, String localName) {
        Element element = first(parent, localName);
        return element == null ? null : element.getTextContent();
    }
}