package com.cafemanagement.util;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;

/**
 * Tiện ích quản lý và tải hình ảnh món ăn, biểu tượng nút bấm
 */
public class ImageUtil {

    private static final String DEFAULT_IMAGE_DIR = "images";

    /**
     * Tìm thư mục images/ thực tế trên đĩa (hỗ trợ chạy từ CafeManagementSystem hoặc thư mục cha)
     */
    public static File getImagesDirectory() {
        File dir = new File(DEFAULT_IMAGE_DIR);
        if (dir.isDirectory()) {
            return dir;
        }
        File nestedDir = new File("CafeManagementSystem", DEFAULT_IMAGE_DIR);
        if (nestedDir.isDirectory()) {
            return nestedDir;
        }
        return dir;
    }

    /**
     * Tải ImageIcon từ thư mục images/ hoặc tài nguyên dự án (Classpath)
     */
    public static ImageIcon getImage(String filename, int width, int height) {
        if (filename == null || filename.trim().isEmpty()) {
            return createPlaceholderIcon(width, height, "☕");
        }

        String normalized = filename.trim().replace('\\', '/');
        String cleanName = stripImagesPrefix(normalized);

        try {
            // 1. Thử tìm từ thư mục cục bộ (File System)
            File file = resolveImageFile(normalized, cleanName);
            if (file != null) {
                Image img = loadFromFile(file);
                if (img != null) {
                    return scale(img, width, height);
                }
            }

            // 2. Thử tìm từ Classpath (Resources: /images/<cleanName>)
            String resPath = "/images/" + cleanName;
            URL url = ImageUtil.class.getResource(resPath);
            if (url == null && normalized.startsWith("/")) {
                url = ImageUtil.class.getResource(normalized);
            }
            if (url != null) {
                Image img = loadFromUrl(url);
                if (img != null) {
                    return scale(img, width, height);
                }
            }
        } catch (Exception ignored) {
        }

        // 3. Dự phòng hình ảnh nếu không tìm thấy tệp
        return createPlaceholderIcon(width, height, "☕");
    }

    /**
     * Tải icon cho các nút bấm (Sidebar, Action buttons)
     */
    public static ImageIcon getButtonIcon(String iconName, int size) {
        return getImage(iconName, size, size);
    }

    /**
     * Tải biểu tượng ứng dụng (Window / Taskbar icon) từ cafe_logo.png
     */
    public static Image getAppIcon() {
        return getImage("cafe_logo.png", 64, 64).getImage();
    }

    private static String stripImagesPrefix(String path) {
        String p = path;
        while (p.startsWith("/")) {
            p = p.substring(1);
        }
        if (p.regionMatches(true, 0, "images/", 0, 7)) {
            p = p.substring(7);
        }
        return p;
    }

    private static File resolveImageFile(String normalized, String cleanName) {
        File direct = new File(normalized);
        if (direct.isFile()) {
            return direct;
        }
        File inDefaultDir = new File(DEFAULT_IMAGE_DIR, cleanName);
        if (inDefaultDir.isFile()) {
            return inDefaultDir;
        }
        File inNestedDir = new File(new File("CafeManagementSystem", DEFAULT_IMAGE_DIR), cleanName);
        if (inNestedDir.isFile()) {
            return inNestedDir;
        }
        return null;
    }

    private static Image loadFromFile(File file) {
        try {
            BufferedImage bi = ImageIO.read(file);
            if (bi != null && bi.getWidth() > 0 && bi.getHeight() > 0) {
                return bi;
            }
        } catch (Exception ignored) {
        }
        ImageIcon icon = new ImageIcon(file.getAbsolutePath());
        if (icon.getIconWidth() > 0 && icon.getIconHeight() > 0) {
            return icon.getImage();
        }
        return null;
    }

    private static Image loadFromUrl(URL url) {
        try {
            BufferedImage bi = ImageIO.read(url);
            if (bi != null && bi.getWidth() > 0 && bi.getHeight() > 0) {
                return bi;
            }
        } catch (Exception ignored) {
        }
        ImageIcon icon = new ImageIcon(url);
        if (icon.getIconWidth() > 0 && icon.getIconHeight() > 0) {
            return icon.getImage();
        }
        return null;
    }

    private static ImageIcon scale(Image source, int w, int h) {
        int srcW = source.getWidth(null);
        int srcH = source.getHeight(null);
        if (srcW <= 0 || srcH <= 0) {
            return createPlaceholderIcon(w, h, "☕");
        }
        BufferedImage resized = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = resized.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(source, 0, 0, w, h, null);
        g2.dispose();
        return new ImageIcon(resized);
    }

    /**
     * Tạo biểu tượng tạm thời đẹp mắt khi chưa có tệp ảnh
     */
    public static ImageIcon createPlaceholderIcon(int w, int h, String symbol) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Nền nâu cà phê ấm áp
        g2.setColor(new Color(74, 44, 17));
        g2.fillRoundRect(0, 0, w, h, 8, 8);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI Emoji", Font.BOLD, Math.max(12, w / 2)));
        FontMetrics fm = g2.getFontMetrics();
        int x = (w - fm.stringWidth(symbol)) / 2;
        int y = ((h - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(symbol, x, y);

        g2.dispose();
        return new ImageIcon(img);
    }
}
