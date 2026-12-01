package com.fugs.eat.service;

import com.fugs.eat.common.constant.AppConstant;
import com.fugs.eat.common.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 图片上传：校验扩展名与魔数 → 解码 → 重编码（去 EXIF）→ 存外部目录。
 * 读取时由 UploadController 流式返回，不依赖 Tomcat 虚拟目录。
 */
@Service
public class UploadService {

    /** 输出文件名固定为 32 位 hex + .jpg */
    private static final Pattern OUTPUT_NAME = Pattern.compile("^[a-f0-9]{32}\\.jpg$");
    private static final int MAX_EDGE = 1600;

    @Value("${upload.root:}")
    private String configuredRoot;

    /**
     * 保存图片：大小 → 扩展名 → 魔数 → 解码 → 像素上限 → 重编码为 JPEG。
     * 始终重新编码而非原样落盘，既去除 EXIF（含 GPS）等元数据，也规避图片内嵌恶意载荷。
     *
     * @return 站内相对路径 /upload/yyyy/MM/{32位hex}.jpg
     */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择图片");
        }
        if (file.getSize() > AppConstant.UPLOAD_MAX_SIZE) {
            throw new BusinessException("图片不能超过 5MB");
        }
        String ext = extension(file.getOriginalFilename());
        if (!"jpg".equals(ext) && !"jpeg".equals(ext) && !"png".equals(ext)) {
            throw new BusinessException("只支持 JPG / PNG 图片");
        }
        checkMagic(file, ext);

        BufferedImage source = decode(file);
        if ((long) source.getWidth() * source.getHeight() > AppConstant.UPLOAD_MAX_PIXELS) {
            throw new BusinessException("图片像素过大，请压缩后再传");
        }
        BufferedImage output = toJpeg(source);

        LocalDate today = LocalDate.now();
        String year = String.valueOf(today.getYear());
        String month = String.format("%02d", today.getMonthValue());
        String name = UUID.randomUUID().toString().replace("-", "") + ".jpg";

        Path dir = root().resolve(year).resolve(month);
        try {
            Files.createDirectories(dir);
            if (!ImageIO.write(output, "jpg", dir.resolve(name).toFile())) {
                throw new BusinessException("图片保存失败");
            }
        } catch (IOException e) {
            throw new BusinessException("图片保存失败");
        }
        return "/upload/" + year + "/" + month + "/" + name;
    }

    /**
     * 只允许读取本服务生成的文件名；格式不合法直接返回 null。
     * 解析后先 normalize 再校验 startsWith(根目录)，双重阻断 "../../" 路径穿越。
     */
    public Path load(String year, String month, String name) {
        if (year == null || month == null || name == null
                || !year.matches("\\d{4}") || !month.matches("\\d{2}")
                || !OUTPUT_NAME.matcher(name).matches()) {
            return null;
        }
        Path base = root();
        Path file = base.resolve(year).resolve(month).resolve(name).normalize();
        if (!file.startsWith(base) || !Files.isRegularFile(file)) {
            return null;
        }
        return file;
    }

    /** 上传根目录：优先取配置项，否则落到用户主目录，避免写进 webroot 被容器直接当静态资源执行。 */
    private Path root() {
        String configured = configuredRoot == null ? "" : configuredRoot.trim();
        Path base = configured.isEmpty()
                ? Paths.get(System.getProperty("user.home"), "campus-eat-upload")
                : Paths.get(configured);
        return base.toAbsolutePath().normalize();
    }

    /**
     * 校验文件头（JPEG: FF D8 FF，PNG: 89 50 4E 47），要求扩展名与真实内容一致，
     * 挡住把脚本/可执行文件改后缀成图片上传的情况。
     */
    private void checkMagic(MultipartFile file, String ext) {
        byte[] head = new byte[8];
        int read;
        try (InputStream in = file.getInputStream()) {
            read = in.read(head);
        } catch (IOException e) {
            throw new BusinessException("图片读取失败");
        }
        boolean jpeg = read >= 3
                && (head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xD8 && (head[2] & 0xFF) == 0xFF;
        boolean png = read >= 8
                && (head[0] & 0xFF) == 0x89 && head[1] == 'P' && head[2] == 'N' && head[3] == 'G';
        boolean matched = "png".equals(ext) ? png : jpeg;
        if (!matched) {
            throw new BusinessException("文件内容不是有效图片");
        }
    }

    /** 解码图片；ImageIO 返回 null 说明格式无法识别，统一提示“内容不是有效图片”。 */
    private BufferedImage decode(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            BufferedImage image = ImageIO.read(in);
            if (image == null) {
                throw new BusinessException("文件内容不是有效图片");
            }
            return image;
        } catch (IOException e) {
            throw new BusinessException("图片读取失败");
        }
    }

    /**
     * 统一转成 RGB 再写 JPEG：丢掉 EXIF/ICC 等元数据，同时限制最长边。
     */
    private BufferedImage toJpeg(BufferedImage source) {
        int width = source.getWidth();
        int height = source.getHeight();
        double scale = Math.min(1.0, (double) MAX_EDGE / Math.max(width, height));
        int targetWidth = Math.max(1, (int) Math.round(width * scale));
        int targetHeight = Math.max(1, (int) Math.round(height * scale));

        BufferedImage output = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = output.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, targetWidth, targetHeight);
            g.drawImage(source, 0, 0, targetWidth, targetHeight, null);
        } finally {
            g.dispose();
        }
        return output;
    }

    /** 取小写扩展名；无扩展名返回空串，由调用方拒绝。 */
    private String extension(String filename) {
        if (filename == null) {
            return "";
        }
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
