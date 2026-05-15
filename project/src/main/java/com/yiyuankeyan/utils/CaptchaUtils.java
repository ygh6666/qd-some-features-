package com.yiyuankeyan.utils;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Captcha utility.
 * Uses SVG data URI to avoid AWT/headless runtime dependency issues.
 */
public final class CaptchaUtils {

    private static final char[] CHAR_POOL = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();

    private CaptchaUtils() {
    }

    public static CaptchaImage generate(int width, int height, int length) {
        int safeWidth = Math.max(width, 80);
        int safeHeight = Math.max(height, 30);
        int safeLength = Math.max(length, 4);
        String code = randomCode(safeLength);
        String svg = buildSvg(code, safeWidth, safeHeight);
        String base64 = Base64.getEncoder().encodeToString(svg.getBytes(StandardCharsets.UTF_8));
        return new CaptchaImage(code, "data:image/svg+xml;base64," + base64);
    }

    private static String randomCode(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHAR_POOL[RANDOM.nextInt(CHAR_POOL.length)]);
        }
        return sb.toString();
    }

    private static String buildSvg(String code, int width, int height) {
        StringBuilder sb = new StringBuilder(512);
        sb.append("<svg xmlns='http://www.w3.org/2000/svg' width='")
                .append(width)
                .append("' height='")
                .append(height)
                .append("' viewBox='0 0 ")
                .append(width)
                .append(" ")
                .append(height)
                .append("'>");

        sb.append("<rect x='0' y='0' width='100%' height='100%' fill='#ffffff'/>");

        // Noise lines
        for (int i = 0; i < 8; i++) {
            int x1 = RANDOM.nextInt(width);
            int y1 = RANDOM.nextInt(height);
            int x2 = RANDOM.nextInt(width);
            int y2 = RANDOM.nextInt(height);
            int gray = 160 + RANDOM.nextInt(70);
            sb.append("<line x1='").append(x1)
                    .append("' y1='").append(y1)
                    .append("' x2='").append(x2)
                    .append("' y2='").append(y2)
                    .append("' stroke='rgb(").append(gray).append(",").append(gray).append(",").append(gray)
                    .append(")' stroke-width='1'/>");
        }

        int unit = Math.max(1, width / code.length());
        int fontSize = Math.max(18, height - 12);

        for (int i = 0; i < code.length(); i++) {
            int r = 20 + RANDOM.nextInt(140);
            int g = 20 + RANDOM.nextInt(140);
            int b = 20 + RANDOM.nextInt(140);
            int x = i * unit + 8;
            int y = height - 8 + RANDOM.nextInt(4);
            int rotate = RANDOM.nextInt(31) - 15;
            sb.append("<text x='").append(x)
                    .append("' y='").append(y)
                    .append("' fill='rgb(").append(r).append(",").append(g).append(",").append(b).append(")' ")
                    .append("font-size='").append(fontSize).append("' font-family='Arial,Helvetica,sans-serif' ")
                    .append("font-weight='700' transform='rotate(").append(rotate).append(" ").append(x).append(" ").append(y).append(")'>")
                    .append(code.charAt(i))
                    .append("</text>");
        }

        sb.append("</svg>");
        return sb.toString();
    }

    @Getter
    @AllArgsConstructor
    public static class CaptchaImage {
        private String code;
        private String imageBase64;
    }
}
