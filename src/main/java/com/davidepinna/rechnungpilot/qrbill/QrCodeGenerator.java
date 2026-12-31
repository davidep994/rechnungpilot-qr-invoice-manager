package com.davidepinna.rechnungpilot.qrbill;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;

public final class QrCodeGenerator {

    private QrCodeGenerator() {
    }

    public static byte[] png(String payload, int size) {
        try {
            Map<EncodeHintType, Object> hints = Map.of(
                    EncodeHintType.CHARACTER_SET, "UTF-8",
                    EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M,
                    EncodeHintType.MARGIN, 1);
            BitMatrix matrix = new QRCodeWriter().encode(
                    payload, BarcodeFormat.QR_CODE, size, size, hints);

            BufferedImage image = new BufferedImage(
                    size, size, BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = image.createGraphics();
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, size, size);
            graphics.setColor(Color.BLACK);
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    if (matrix.get(x, y)) {
                        graphics.fillRect(x, y, 1, 1);
                    }
                }
            }
            drawSwissCross(graphics, size);
            graphics.dispose();

            ByteArrayOutputStream output = new ByteArrayOutputStream();
            ImageIO.write(image, "png", output);
            return output.toByteArray();
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("Could not generate QR code", e);
        }
    }

    private static void drawSwissCross(Graphics2D graphics, int size) {
        int badge = Math.max(24, size / 6);
        int x = (size - badge) / 2;
        int y = (size - badge) / 2;
        int border = Math.max(2, badge / 12);

        graphics.setColor(Color.WHITE);
        graphics.fillRect(x - border, y - border,
                badge + border * 2, badge + border * 2);
        graphics.setColor(new Color(218, 41, 28));
        graphics.fillRect(x, y, badge, badge);

        int arm = Math.max(4, badge / 5);
        int length = badge * 3 / 5;
        int centerX = size / 2;
        int centerY = size / 2;
        graphics.setColor(Color.WHITE);
        graphics.fillRect(centerX - arm / 2, centerY - length / 2,
                arm, length);
        graphics.fillRect(centerX - length / 2, centerY - arm / 2,
                length, arm);
    }
}