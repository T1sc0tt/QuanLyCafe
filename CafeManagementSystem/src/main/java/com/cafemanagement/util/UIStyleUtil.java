package com.cafemanagement.util;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * Tiện ích quản lý giao diện hiện đại (FlatLaf bo tròn, Sáng/Tối, Zebra JTable, Status Badge)
 */
public class UIStyleUtil {

    public static final Color BROWN_PRIMARY = new Color(74, 44, 17);    // #4A2C11
    public static final Color BROWN_DARK = new Color(50, 28, 9);        // #321C09
    public static final Color BROWN_HOVER = new Color(98, 59, 25);      // #623B19
    public static final Color BROWN_ACCENT = new Color(212, 163, 115);  // #D4A373

    private static boolean darkMode = false;

    public static boolean isDarkMode() {
        return darkMode;
    }

    /**
     * Thiết lập Look & Feel FlatLaf kèm thông số bo tròn hiện đại
     */
    public static void setupLookAndFeel(boolean dark) {
        darkMode = dark;
        try {
            if (dark) {
                FlatDarkLaf.setup();
            } else {
                FlatLightLaf.setup();
            }
            applyGlobalProperties();
            FlatLaf.updateUI();
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }
    }

    public static boolean toggleDarkMode() {
        setupLookAndFeel(!darkMode);
        return darkMode;
    }

    public static void applyGlobalProperties() {
        Font defaultFont = new Font("Segoe UI", Font.PLAIN, 14);
        UIManager.put("defaultFont", defaultFont);
        UIManager.put("Label.font", defaultFont);
        UIManager.put("Button.font", defaultFont);
        UIManager.put("Table.font", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("TextField.font", defaultFont);
        UIManager.put("ComboBox.font", defaultFont);

        // Bo tròn hiện đại toàn ứng dụng (FlatLaf)
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("ProgressBar.arc", 10);
        UIManager.put("CheckBox.arc", 6);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
    }

    // =========================================================================
    // BẢNG MÀU THÍCH ỨNG SÁNG / TỐI (THEME-AWARE PALETTE)
    // =========================================================================
    public static Color bgMain() {
        return darkMode ? new Color(30, 27, 24) : Color.WHITE;
    }

    public static Color bgCard() {
        return darkMode ? new Color(42, 37, 32) : Color.WHITE;
    }

    public static Color bgCardHover() {
        return darkMode ? new Color(52, 46, 40) : new Color(252, 249, 245);
    }

    public static Color bgTableHeader() {
        return darkMode ? new Color(48, 42, 36) : new Color(246, 243, 239);
    }

    public static Color bgZebraEven() {
        return darkMode ? new Color(36, 32, 28) : Color.WHITE;
    }

    public static Color bgZebraOdd() {
        return darkMode ? new Color(43, 38, 33) : new Color(250, 247, 242);
    }

    public static Color bgSelection() {
        return darkMode ? new Color(82, 56, 34) : new Color(243, 229, 216);
    }

    public static Color fgSelection() {
        return darkMode ? Color.WHITE : BROWN_DARK;
    }

    public static Color fgPrimary() {
        return darkMode ? new Color(242, 235, 227) : new Color(40, 34, 30);
    }

    public static Color fgSecondary() {
        return darkMode ? new Color(180, 168, 156) : new Color(110, 102, 96);
    }

    public static Color borderSubtle() {
        return darkMode ? new Color(68, 59, 50) : new Color(226, 220, 214);
    }

    public static Color gridLine() {
        return darkMode ? new Color(56, 49, 43) : new Color(238, 232, 226);
    }

    public static Color bgNeutralButton() {
        return darkMode ? new Color(62, 55, 48) : new Color(240, 237, 233);
    }

    public static Color fgPriceAccent() {
        return darkMode ? new Color(111, 227, 153) : new Color(46, 125, 50);
    }

    public static Color fgTitleAccent() {
        return darkMode ? BROWN_ACCENT : BROWN_PRIMARY;
    }

    // =========================================================================
    // LÀM ĐẸP JTABLE (ZEBRA STRIPING, CĂN LỀ, BỎ KẺ DỌC, STATUS BADGE)
    // =========================================================================
    public static void styleTable(JTable table, int[] centerCols, int[] rightCols, int statusCol) {
        table.setRowHeight(36);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(gridLine());
        table.setBackground(bgZebraEven());
        table.setForeground(fgPrimary());
        table.setSelectionBackground(bgSelection());
        table.setSelectionForeground(fgSelection());
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setFont(new Font("Segoe UI", Font.BOLD, 13));
            header.setBackground(bgTableHeader());
            header.setForeground(fgPrimary());
            header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
            header.setReorderingAllowed(false);
        }

        DefaultTableCellRenderer baseRenderer = createZebraRenderer(SwingConstants.LEFT, false);
        table.setDefaultRenderer(Object.class, baseRenderer);

        if (centerCols != null) {
            DefaultTableCellRenderer centerR = createZebraRenderer(SwingConstants.CENTER, false);
            for (int col : centerCols) {
                if (col >= 0 && col < table.getColumnModel().getColumnCount()) {
                    table.getColumnModel().getColumn(col).setCellRenderer(centerR);
                }
            }
        }
        if (rightCols != null) {
            DefaultTableCellRenderer rightR = createZebraRenderer(SwingConstants.RIGHT, true);
            for (int col : rightCols) {
                if (col >= 0 && col < table.getColumnModel().getColumnCount()) {
                    table.getColumnModel().getColumn(col).setCellRenderer(rightR);
                }
            }
        }
        if (statusCol >= 0 && statusCol < table.getColumnModel().getColumnCount()) {
            table.getColumnModel().getColumn(statusCol).setCellRenderer(createStatusBadgeRenderer());
        }
    }

    public static DefaultTableCellRenderer createZebraRenderer(int alignment, boolean boldPrice) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(alignment);
                lbl.setBorder(new EmptyBorder(0, 10, 0, 10));
                if (isSelected) {
                    lbl.setBackground(bgSelection());
                    lbl.setForeground(fgSelection());
                } else {
                    lbl.setBackground(row % 2 == 0 ? bgZebraEven() : bgZebraOdd());
                    lbl.setForeground(boldPrice ? fgPriceAccent() : fgPrimary());
                }
                lbl.setFont(new Font("Segoe UI", boldPrice ? Font.BOLD : Font.PLAIN, 13));
                return lbl;
            }
        };
    }

    /**
     * Renderer vẽ thẻ trạng thái màu bo tròn (Status Badge Pill) cho Completed / Processing / Pending / Cancelled
     */
    public static DefaultTableCellRenderer createStatusBadgeRenderer() {
        return new DefaultTableCellRenderer() {
            private String currentStatus = "";
            private boolean rowSelected = false;
            private int currentRow = 0;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                this.currentStatus = value != null ? value.toString() : "";
                this.rowSelected = isSelected;
                this.currentRow = row;
                setText("");
                setOpaque(true);
                setBackground(isSelected ? bgSelection() : (row % 2 == 0 ? bgZebraEven() : bgZebraOdd()));
                return this;
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (currentStatus == null || currentStatus.isEmpty()) return;

                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                    Color pillBg;
                    Color pillFg;
                    String s = currentStatus.trim().toLowerCase();
                    if (s.equals("completed")) {
                        pillBg = darkMode ? new Color(29, 64, 45) : new Color(230, 244, 234);
                        pillFg = darkMode ? new Color(111, 227, 153) : new Color(27, 118, 52);
                    } else if (s.equals("processing")) {
                        pillBg = darkMode ? new Color(27, 50, 82) : new Color(232, 240, 254);
                        pillFg = darkMode ? new Color(122, 184, 255) : new Color(26, 86, 219);
                    } else if (s.equals("pending")) {
                        pillBg = darkMode ? new Color(74, 54, 20) : new Color(254, 243, 199);
                        pillFg = darkMode ? new Color(252, 211, 77) : new Color(180, 83, 9);
                    } else if (s.equals("cancelled")) {
                        pillBg = darkMode ? new Color(78, 30, 36) : new Color(253, 232, 232);
                        pillFg = darkMode ? new Color(252, 165, 165) : new Color(200, 30, 30);
                    } else {
                        pillBg = darkMode ? new Color(64, 58, 52) : new Color(238, 238, 238);
                        pillFg = fgPrimary();
                    }

                    g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    FontMetrics fm = g2.getFontMetrics();
                    int textW = fm.stringWidth(currentStatus);
                    int pillW = Math.max(86, textW + 22);
                    int pillH = 24;
                    int x = (getWidth() - pillW) / 2;
                    int y = (getHeight() - pillH) / 2;

                    g2.setColor(pillBg);
                    g2.fillRoundRect(x, y, pillW, pillH, 14, 14);

                    g2.setColor(pillFg);
                    int tx = x + (pillW - textW) / 2;
                    int ty = y + ((pillH - fm.getHeight()) / 2) + fm.getAscent();
                    g2.drawString(currentStatus, tx, ty);
                } finally {
                    g2.dispose();
                }
            }
        };
    }

    /**
     * Tự động đổi màu nền/chữ cho các container thông thường khi chuyển Sáng/Tối
     */
    public static void applyContainerTheme(Container root) {
        if (root == null) return;
        for (Component c : root.getComponents()) {
            if (c instanceof JPanel panel) {
                if (panel.isOpaque()) {
                    panel.setBackground(bgMain());
                }
                applyContainerTheme(panel);
            } else if (c instanceof JScrollPane sp) {
                sp.getViewport().setBackground(bgMain());
                sp.setBorder(BorderFactory.createLineBorder(borderSubtle()));
                if (sp.getViewport().getView() instanceof Container vc) {
                    applyContainerTheme(vc);
                }
            } else if (c instanceof JLabel lbl) {
                Color cur = lbl.getForeground();
                // Chỉ đổi màu các label chữ trung tính (đen/xám/trắng), giữ nguyên label màu nhấn
                if (cur != null && isNeutralColor(cur)) {
                    lbl.setForeground(fgPrimary());
                }
            } else if (c instanceof Container sub) {
                applyContainerTheme(sub);
            }
        }
    }

    private static boolean isNeutralColor(Color c) {
        int max = Math.max(c.getRed(), Math.max(c.getGreen(), c.getBlue()));
        int min = Math.min(c.getRed(), Math.min(c.getGreen(), c.getBlue()));
        return (max - min) <= 22;
    }
}
