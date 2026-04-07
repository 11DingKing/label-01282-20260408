package com.pointmall.service;

import com.pointmall.common.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class FileService {

    @Value("${upload.path}")
    private String uploadPath;

    /** 初始化时确保上传目录存在，并生成默认头像 */
    @PostConstruct
    public void init() {
        File dir = new File(uploadPath);
        if (!dir.isAbsolute()) {
            dir = dir.getAbsoluteFile();
        }
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            log.info("上传目录创建: path={}, success={}", dir.getAbsolutePath(), created);
        }
        log.info("上传目录: {}", dir.getAbsolutePath());

        // 生成默认头像（简单的SVG转PNG替代：直接写一个小的纯色PNG）
        File defaultAvatar = new File(dir, "default-avatar.png");
        if (!defaultAvatar.exists()) {
            try {
                // 生成一个简单的 1x1 橙色 PNG 占位图
                // 实际显示时前端会用 text-avatar 替代，这里只是防止404
                byte[] pngData = createSimplePng();
                java.nio.file.Files.write(defaultAvatar.toPath(), pngData);
                log.info("默认头像已生成: {}", defaultAvatar.getAbsolutePath());
            } catch (Exception e) {
                log.warn("默认头像生成失败: {}", e.getMessage());
            }
        }
    }

    /** 创建一个最小的有效PNG文件（1x1像素，橙色） */
    private byte[] createSimplePng() {
        // 使用 Java AWT 生成一个 100x100 的橙色圆形头像
        try {
            int size = 100;
            java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g = img.createGraphics();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new java.awt.Color(0xFF, 0x99, 0x00));
            g.fillOval(0, 0, size, size);
            g.setColor(java.awt.Color.WHITE);
            g.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 40));
            java.awt.FontMetrics fm = g.getFontMetrics();
            String text = "U";
            int tx = (size - fm.stringWidth(text)) / 2;
            int ty = (size - fm.getHeight()) / 2 + fm.getAscent();
            g.drawString(text, tx, ty);
            g.dispose();
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            javax.imageio.ImageIO.write(img, "png", baos);
            return baos.toByteArray();
        } catch (Exception e) {
            log.warn("生成PNG失败，使用最小PNG: {}", e.getMessage());
            // 最小有效1x1透明PNG
            return new byte[]{
                (byte)0x89,0x50,0x4E,0x47,0x0D,0x0A,0x1A,0x0A,0x00,0x00,0x00,0x0D,0x49,0x48,0x44,0x52,
                0x00,0x00,0x00,0x01,0x00,0x00,0x00,0x01,0x08,0x02,0x00,0x00,0x00,(byte)0x90,0x77,0x53,
                (byte)0xDE,0x00,0x00,0x00,0x0C,0x49,0x44,0x41,0x54,0x08,(byte)0xD7,0x63,(byte)0xF8,0x4F,
                0x00,0x00,0x00,0x01,0x01,0x00,0x05,0x18,(byte)0xD8,0x4E,0x00,0x00,0x00,0x00,0x49,0x45,
                0x4E,0x44,(byte)0xAE,0x42,0x60,(byte)0x82
            };
        }
    }

    /** 允许的图片MIME类型 */
    private static final List<String> ALLOWED_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/webp", "image/bmp"
    );

    /** 允许的文件扩展名 */
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            ".jpg", ".jpeg", ".png", ".gif", ".webp", ".bmp"
    );

    /** 最大文件大小 5MB */
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    /** JPEG文件头魔数 */
    private static final byte[] JPEG_MAGIC = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    /** PNG文件头魔数 */
    private static final byte[] PNG_MAGIC = {(byte) 0x89, 0x50, 0x4E, 0x47};
    /** GIF文件头魔数 */
    private static final byte[] GIF_MAGIC = {0x47, 0x49, 0x46};

    public String upload(MultipartFile file) {
        if (file.isEmpty()) throw new BusinessException("文件不能为空");

        // 1. 文件大小校验
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException("文件大小不能超过5MB");
        }

        // 2. MIME类型校验
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
            throw new BusinessException("仅支持上传图片文件（JPG/PNG/GIF/WebP）");
        }

        // 3. 文件扩展名校验
        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.contains(".")) {
            throw new BusinessException("文件名无效");
        }
        String ext = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new BusinessException("不支持的文件格式，仅允许: JPG/PNG/GIF/WebP");
        }

        // 4. 文件头魔数校验（防止伪造扩展名）
        byte[] fileBytes;
        try {
            fileBytes = file.getBytes();
            byte[] header = new byte[Math.min(8, fileBytes.length)];
            System.arraycopy(fileBytes, 0, header, 0, header.length);
            if (!isValidImageHeader(header)) {
                log.warn("文件头校验失败，疑似伪造图片: originalName={}", originalName);
                throw new BusinessException("文件内容与格式不匹配，上传被拒绝");
            }
        } catch (IOException e) {
            throw new BusinessException("文件读取失败");
        }

        // 5. 文件名安全处理（防止路径穿越）
        String safeFileName = UUID.randomUUID().toString().replace("-", "") + ext;

        File dir = new File(uploadPath);
        if (!dir.isAbsolute()) {
            dir = dir.getAbsoluteFile();
        }
        if (!dir.exists()) dir.mkdirs();

        try {
            File dest = new File(dir, safeFileName);
            // 使用 getBytes 写入，避免 transferTo 的流消耗问题
            java.nio.file.Files.write(dest.toPath(), fileBytes);
            log.info("文件上传成功: {}, path={}, size={}KB, type={}", safeFileName, dest.getAbsolutePath(), file.getSize() / 1024, contentType);
            return "/uploads/" + safeFileName;
        } catch (IOException e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            throw new BusinessException("文件上传失败");
        }
    }

    /** 校验文件头魔数是否为合法图片 */
    private boolean isValidImageHeader(byte[] header) {
        return startsWith(header, JPEG_MAGIC)
                || startsWith(header, PNG_MAGIC)
                || startsWith(header, GIF_MAGIC)
                || (header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F') // WebP (RIFF)
                || (header[0] == 'B' && header[1] == 'M'); // BMP
    }

    private boolean startsWith(byte[] data, byte[] prefix) {
        if (data.length < prefix.length) return false;
        for (int i = 0; i < prefix.length; i++) {
            if (data[i] != prefix[i]) return false;
        }
        return true;
    }
}
