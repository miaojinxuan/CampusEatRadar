package com.fugs.eat.controller.api;

import com.fugs.eat.common.constant.SessionKey;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.security.SecureRandom;

/**
 * 图形验证码，GET /api/captcha，公开；答案存 Session，登录时一次性校验。
 * 直接输出 PNG 并设置 no-store，避免缓存复用。
 * 课设不引第三方验证码库，先自己画。
 */
@Controller
public class CaptchaController {

    private static final char[] CHARS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int WIDTH = 120;
    private static final int HEIGHT = 40;

    @GetMapping("/api/captcha")
    public void captcha(HttpSession session, HttpServletResponse response) throws IOException {
        String code = randomCode(4);
        session.setAttribute(SessionKey.CAPTCHA_CODE, code.toLowerCase());

        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(new Color(247, 243, 238));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        for (int i = 0; i < 8; i++) {
            g.setColor(randomColor(170, 220));
            g.drawLine(RANDOM.nextInt(WIDTH), RANDOM.nextInt(HEIGHT),
                    RANDOM.nextInt(WIDTH), RANDOM.nextInt(HEIGHT));
        }

        for (int i = 0; i < code.length(); i++) {
            g.setFont(new Font("SansSerif", Font.BOLD, 22 + RANDOM.nextInt(4)));
            g.setColor(randomColor(35, 120));
            g.drawString(String.valueOf(code.charAt(i)), 14 + i * 26, 28 + RANDOM.nextInt(4));
        }
        g.dispose();

        response.setContentType("image/png");
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        ImageIO.write(image, "png", response.getOutputStream());
    }

    private String randomCode(int length) {
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(CHARS[RANDOM.nextInt(CHARS.length)]);
        }
        return builder.toString();
    }

    private Color randomColor(int min, int max) {
        int range = max - min;
        return new Color(min + RANDOM.nextInt(range),
                min + RANDOM.nextInt(range),
                min + RANDOM.nextInt(range));
    }
}
