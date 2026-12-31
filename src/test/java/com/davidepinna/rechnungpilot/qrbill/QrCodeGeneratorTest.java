package com.davidepinna.rechnungpilot.qrbill;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QrCodeGeneratorTest {

    @Test
    void generatesPngWithSwissCross() throws Exception {
        String payload = QrBillPayload.build(new QrBillPayload.Request(
                "CH44 3199 9123 0008 8901 2",
                new QrBillPayload.Party("Cafe Limmat GmbH", "Limmatstrasse",
                        "12", "8005", "Zurich", "CH"),
                new BigDecimal("207.50"), "CHF",
                new QrBillPayload.Party("Anna Muster", "Bahnhofstrasse",
                        "5", "8001", "Zurich", "CH"),
                QrBillPayload.ReferenceType.QRR,
                ReferenceGenerator.qrReference("20260001"),
                "Invoice 2026-0001"));

        byte[] png = QrCodeGenerator.png(payload, 512);

        assertTrue(png.length > 1000);
        assertEquals((byte) 0x89, png[0]);
        assertEquals((byte) 'P', png[1]);
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(png));
        assertNotNull(image);
        assertEquals(512, image.getWidth());
        assertEquals(512, image.getHeight());
        int center = image.getRGB(256, 256);
        int red = (center >> 16) & 0xFF;
        int green = (center >> 8) & 0xFF;
        int blue = center & 0xFF;
        assertTrue(red > 200 && green > 200 && blue > 200,
                "center of Swiss cross should be white");
    }
}