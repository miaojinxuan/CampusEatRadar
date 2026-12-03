package com.fugs.eat.controller.api;

import com.fugs.eat.service.CaptchaService;
import com.fugs.eat.util.CookieUtil;
import com.fugs.eat.vo.CaptchaVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import javax.imageio.ImageIO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.security.SecureRandom;

/**
 * 图形验证码，GET /api/captcha，公开。
 * <p>
 * 答案存本机内存，captchaId 通过 HttpOnly Cookie 往返；不写 Session、不写数据库。
 * 直接输出 PNG 并设置 no-store，避免缓存复用。
 */
@Controller
public class CaptchaController {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int WIDTH = 120;
    private static final int HEIGHT = 40;

    @Autowired
    private CaptchaService captchaService;

    @Value("${cookie.secure:false}")
    private boolean cookieSecure;

    @GetMapping("/api/captcha")
    public void captcha(HttpServletRequest request, HttpServletResponse response) throws IOException {
        CaptchaVO challenge = captchaService.generate();
        CookieUtil.write(response, CaptchaService.COOKIE_NAME, challenge.getCaptchaId(),
                challenge.getTtlSeconds(), request.getContextPath(), cookieSecure);

        String code = challenge.getCode();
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

    private Color randomColor(int min, int max) {
        int range = max - min;
        return new Color(min + RANDOM.nextInt(range),
                min + RANDOM.nextInt(range),
                min + RANDOM.nextInt(range));
    }
}
