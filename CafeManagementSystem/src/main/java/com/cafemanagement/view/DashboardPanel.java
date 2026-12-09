package com.cafemanagement.view;

import com.cafemanagement.dao.CustomerDAO;
import com.cafemanagement.dao.OrderDAO;
import com.cafemanagement.dao.ProductDAO;
import com.cafemanagement.model.Order;
import com.cafemanagement.util.FormatUtil;
import com.cafemanagement.util.ImageUtil;
import com.cafemanagement.util.UIStyleUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Màn hình Bảng tổng quan hoạt động kinh doanh (Nền trắng, Thẻ chỉ số sắc nét)
 */
public class DashboardPanel extends JPanel {
    private final OrderDAO orderDAO = new OrderDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final ProductDAO productDAO = new ProductDAO();

    private JLabel lblRevenue;
    private JLabel lblTotalOrders;
    private JLabel lblTotalCustomers;
    private JLabel lblTotalProducts;
    private JTable tblRecentOrders;
    private DefaultTableModel tableModel;
    private JComboBox<String> cbPeriod;
    private JLabel lblTableTitle;
    private JPanel chartCard;
    private RevenueChartPanel chartPanel;
    private final java.util.List<JPanel> statCards = new java.util.ArrayList<>();
    private final java.util.List<Color> statCardAccents = new java.util.ArrayList<>();
    private final java.util.List<JLabel> statCardTitles = new java.util.ArrayList<>();
    private List<Order> displayedOrders;
    private double lastRevenue = 0.0;
    private int lastOrdersCount = 0;

    public static final Color BROWN_PRIMARY = new Color(74, 44, 17);

    public DashboardPanel() {
        setLayout(new BorderLayout(15, 20));
        setBackground(Color.WHITE); // Toàn bộ nền màu trắng
        setBorder(new EmptyBorder(25, 30, 25, 30));

        initComponents();
        loadData();
    }

    private void initComponents() {
        // Top Toolbar
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("Dashboard");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(40, 40, 40));

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightActions.setBackground(Color.WHITE);

        rightActions.add(new JLabel("Kỳ thống kê:"));
        cbPeriod = new JComboBox<>(new String[]{
                "Tất cả thời gian", "Hôm nay", "7 ngày gần đây", "Tháng này", "Năm nay"
        });
        cbPeriod.setPreferredSize(new Dimension(160, 34));
        cbPeriod.addActionListener(e -> loadData());
        rightActions.add(cbPeriod);

        JButton btnExport = new JButton("Xuất báo cáo CSV", ImageUtil.getButtonIcon("icon_print.png", 15));
        btnExport.setBackground(new Color(46, 125, 50));
        btnExport.setForeground(Color.WHITE);
        btnExport.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnExport.setFocusPainted(false);
        btnExport.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExport.addActionListener(e -> exportReportCsv());
        rightActions.add(btnExport);

        JButton btnRefresh = new JButton("Refresh", ImageUtil.getButtonIcon("icon_refresh.png", 16));
        btnRefresh.setBackground(BROWN_PRIMARY);
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> loadData());
        rightActions.add(btnRefresh);

        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(rightActions, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Center Content: Cards + Revenue Chart + Table
        JPanel centerPanel = new JPanel(new BorderLayout(0, 16));
        centerPanel.setBackground(Color.WHITE);

        // 4 Summary Metric Cards (Nền trắng, viền mềm mại, chữ số màu nổi bật)
        JPanel cardsGrid = new JPanel(new GridLayout(1, 4, 18, 0));
        cardsGrid.setBackground(Color.WHITE);
        cardsGrid.setPreferredSize(new Dimension(800, 102));

        lblRevenue = new JLabel("0 VNĐ");
        lblTotalOrders = new JLabel("0");
        lblTotalCustomers = new JLabel("0");
        lblTotalProducts = new JLabel("0");

        cardsGrid.add(createStatCard("Total Sales", lblRevenue, new Color(46, 125, 50), "icon_totalsales.png"));
        cardsGrid.add(createStatCard("ORDERS", lblTotalOrders, BROWN_PRIMARY, "icon_orders.png"));
        cardsGrid.add(createStatCard("CUSTOMERS", lblTotalCustomers, new Color(190, 80, 20), "icon_customers.png"));
        cardsGrid.add(createStatCard("MENU", lblTotalProducts, new Color(110, 50, 140), "icon_menu.png"));

        centerPanel.add(cardsGrid, BorderLayout.NORTH);

        // Khu vực Biểu đồ doanh thu + Bảng đơn hàng
        JPanel bodyPanel = new JPanel(new BorderLayout(0, 16));
        bodyPanel.setBackground(Color.WHITE);

        // Biểu đồ doanh thu theo ngày (vẽ bằng Java Graphics2D)
        chartCard = new JPanel(new BorderLayout(0, 6));
        chartCard.setBackground(UIStyleUtil.bgCard());
        chartCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyleUtil.borderSubtle(), 1),
                BorderFactory.createEmptyBorder(12, 16, 10, 16)
        ));
        chartCard.setPreferredSize(new Dimension(800, 210));

        JLabel lblChartTitle = new JLabel("Biểu đồ doanh thu theo ngày (Đơn Completed)");
        lblChartTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblChartTitle.setForeground(new Color(40, 40, 40));
        chartCard.add(lblChartTitle, BorderLayout.NORTH);

        chartPanel = new RevenueChartPanel();
        chartCard.add(chartPanel, BorderLayout.CENTER);
        bodyPanel.add(chartCard, BorderLayout.NORTH);

        // Recent Orders Section
        JPanel tableSection = new JPanel(new BorderLayout(0, 8));
        tableSection.setBackground(Color.WHITE);

        lblTableTitle = new JLabel("Danh sách đơn hàng phát sinh gần nhất:");
        lblTableTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTableTitle.setForeground(new Color(40, 40, 40));
        tableSection.add(lblTableTitle, BorderLayout.NORTH);

        String[] cols = {"Mã Đơn", "Khách Hàng", "Nhân Viên Lập", "Tổng Tiền", "Trạng Thái", "Thời Gian Đặt"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblRecentOrders = new JTable(tableModel);
        UIStyleUtil.styleTable(tblRecentOrders, new int[]{0, 5}, new int[]{3}, 4);

        JScrollPane scrollPane = new JScrollPane(tblRecentOrders);
        scrollPane.getViewport().setBackground(UIStyleUtil.bgMain());
        scrollPane.setBorder(BorderFactory.createLineBorder(UIStyleUtil.borderSubtle()));
        tableSection.add(scrollPane, BorderLayout.CENTER);

        bodyPanel.add(tableSection, BorderLayout.CENTER);
        centerPanel.add(bodyPanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    public void applyTheme() {
        setBackground(UIStyleUtil.bgMain());
        UIStyleUtil.applyContainerTheme(this);
        for (int i = 0; i < statCards.size(); i++) {
            JPanel card = statCards.get(i);
            Color accent = statCardAccents.get(i);
            card.setBackground(UIStyleUtil.bgCard());
            card.setBorder(createStatCardBorder(accent));
            for (Component c : card.getComponents()) {
                if (c instanceof JPanel p) p.setBackground(UIStyleUtil.bgCard());
            }
            if (i < statCardTitles.size()) {
                statCardTitles.get(i).setForeground(UIStyleUtil.fgSecondary());
            }
        }
        if (chartCard != null) {
            chartCard.setBackground(UIStyleUtil.bgCard());
            chartCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UIStyleUtil.borderSubtle(), 1),
                    BorderFactory.createEmptyBorder(12, 16, 10, 16)
            ));
        }
        if (chartPanel != null) {
            chartPanel.setBackground(UIStyleUtil.bgCard());
            chartPanel.repaint();
        }
        UIStyleUtil.styleTable(tblRecentOrders, new int[]{0, 5}, new int[]{3}, 4);
        repaint();
    }

    private javax.swing.border.Border createStatCardBorder(Color accentColor) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyleUtil.borderSubtle(), 1),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 4, 0, 0, accentColor),
                        BorderFactory.createEmptyBorder(14, 16, 14, 16)
                )
        );
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor, String iconName) {
        JPanel card = new JPanel(new BorderLayout(12, 5));
        card.setBackground(UIStyleUtil.bgCard());
        card.setBorder(createStatCardBorder(accentColor));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        textPanel.setBackground(UIStyleUtil.bgCard());

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(UIStyleUtil.fgSecondary());

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLabel.setForeground(accentColor);

        textPanel.add(lblTitle);
        textPanel.add(valueLabel);
        card.add(textPanel, BorderLayout.CENTER);

        JLabel lblIcon = new JLabel(ImageUtil.getButtonIcon(iconName, 36));
        card.add(lblIcon, BorderLayout.EAST);

        // Hiệu ứng hover tinh tế cho thẻ chỉ số
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(UIStyleUtil.bgCardHover());
                textPanel.setBackground(UIStyleUtil.bgCardHover());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(UIStyleUtil.bgCard());
                textPanel.setBackground(UIStyleUtil.bgCard());
            }
        });

        statCards.add(card);
        statCardAccents.add(accentColor);
        statCardTitles.add(lblTitle);
        return card;
    }

    private java.sql.Date[] getSelectedDateRange() {
        String period = cbPeriod != null ? (String) cbPeriod.getSelectedItem() : "Tất cả thời gian";
        LocalDate today = LocalDate.now();
        if ("Hôm nay".equals(period)) {
            return new java.sql.Date[]{java.sql.Date.valueOf(today), java.sql.Date.valueOf(today)};
        } else if ("7 ngày gần đây".equals(period)) {
            return new java.sql.Date[]{java.sql.Date.valueOf(today.minusDays(6)), java.sql.Date.valueOf(today)};
        } else if ("Tháng này".equals(period)) {
            return new java.sql.Date[]{java.sql.Date.valueOf(today.withDayOfMonth(1)), java.sql.Date.valueOf(today)};
        } else if ("Năm nay".equals(period)) {
            return new java.sql.Date[]{java.sql.Date.valueOf(today.withDayOfYear(1)), java.sql.Date.valueOf(today)};
        }
        return new java.sql.Date[]{null, null};
    }

    public void loadData() {
        java.sql.Date[] range = getSelectedDateRange();
        final java.sql.Date fromDate = range[0];
        final java.sql.Date toDate = range[1];
        final String selectedPeriod = cbPeriod != null ? (String) cbPeriod.getSelectedItem() : "Tất cả thời gian";

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            private double revenue;
            private int ordersCount;
            private int customersCount;
            private int productsCount;
            private List<Order> recentOrders;
            private Map<String, Double> dailyRevenue;

            @Override
            protected Void doInBackground() {
                revenue = orderDAO.getRevenueByDateRange(fromDate, toDate);
                ordersCount = orderDAO.getOrderCountByDateRange(fromDate, toDate);
                customersCount = customerDAO.getTotalCustomerCount();
                productsCount = productDAO.getTotalProductCount();
                dailyRevenue = orderDAO.getDailyRevenue(fromDate, toDate);
                recentOrders = (fromDate == null && toDate == null)
                        ? orderDAO.getRecentOrders(30)
                        : orderDAO.searchOrders(null, null, fromDate, toDate);
                return null;
            }

            @Override
            protected void done() {
                lastRevenue = revenue;
                lastOrdersCount = ordersCount;
                displayedOrders = recentOrders;

                lblRevenue.setText(FormatUtil.formatCurrency(revenue));
                lblTotalOrders.setText(String.valueOf(ordersCount));
                lblTotalCustomers.setText(String.valueOf(customersCount));
                lblTotalProducts.setText(String.valueOf(productsCount));
                lblTableTitle.setText("Danh sách đơn hàng (" + selectedPeriod + "):");
                if (chartPanel != null) {
                    chartPanel.setData(dailyRevenue);
                }

                tableModel.setRowCount(0);
                if (recentOrders != null) {
                    for (Order o : recentOrders) {
                        tableModel.addRow(new Object[]{
                                "#" + o.getId(),
                                o.getCustomerName() != null ? o.getCustomerName() : "Khách vãng lai",
                                o.getUserName() != null ? o.getUserName() : "Hệ thống",
                                FormatUtil.formatCurrency(o.getTotal()),
                                o.getStatus(),
                                FormatUtil.formatDateTime(o.getOrderDate())
                        });
                    }
                }
            }
        };
        worker.execute();
    }

    private void exportReportCsv() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Lưu báo cáo doanh thu (Excel CSV)");
        fc.setFileFilter(new FileNameExtensionFilter("CSV (Excel) (*.csv)", "csv"));
        String defaultName = "BaoCaoDoanhThu_" + LocalDate.now() + ".csv";
        fc.setSelectedFile(new File(defaultName));

        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File target = fc.getSelectedFile();
        if (!target.getName().toLowerCase().endsWith(".csv")) {
            target = new File(target.getAbsolutePath() + ".csv");
        }

        String period = cbPeriod != null ? (String) cbPeriod.getSelectedItem() : "Tất cả thời gian";
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(target), StandardCharsets.UTF_8))) {
            // Ghi UTF-8 BOM để Microsoft Excel hiển thị đúng tiếng Việt có dấu
            bw.write('\uFEFF');
            bw.write("BÁO CÁO DOANH THU QUÁN CÀ PHÊ\n");
            bw.write("Kỳ thống kê," + escapeCsv(period) + "\n");
            bw.write("Ngày xuất," + escapeCsv(FormatUtil.formatDateTime(new java.util.Date())) + "\n");
            bw.write("Tổng doanh thu (Completed)," + escapeCsv(FormatUtil.formatCurrency(lastRevenue)) + "\n");
            bw.write("Tổng số đơn hàng," + lastOrdersCount + "\n\n");
            bw.write("Mã Đơn,Khách Hàng,Nhân Viên Lập,Tổng Tiền (VNĐ),Trạng Thái,Thời Gian Đặt\n");

            if (displayedOrders != null) {
                for (Order o : displayedOrders) {
                    bw.write(escapeCsv("#" + o.getId()) + ","
                            + escapeCsv(o.getCustomerName() != null ? o.getCustomerName() : "Khách vãng lai") + ","
                            + escapeCsv(o.getUserName() != null ? o.getUserName() : "Hệ thống") + ","
                            + (long) o.getTotal() + ","
                            + escapeCsv(o.getStatus()) + ","
                            + escapeCsv(FormatUtil.formatDateTime(o.getOrderDate())) + "\n");
                }
            }
            JOptionPane.showMessageDialog(this,
                    "Xuất báo cáo CSV thành công!\nTệp: " + target.getAbsolutePath(),
                    "Xuất Báo Cáo Thành Công", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi khi xuất báo cáo CSV: " + ex.getMessage(),
                    "Lỗi Xuất Tệp", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String escapeCsv(String val) {
        if (val == null) return "";
        if (val.contains(",") || val.contains("\"") || val.contains("\n")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }

    /**
     * Biểu đồ cột doanh thu theo ngày vẽ bằng Java 2D (Graphics2D)
     */
    private static class RevenueChartPanel extends JPanel {
        private Map<String, Double> data = new LinkedHashMap<>();

        public RevenueChartPanel() {
            setBackground(UIStyleUtil.bgCard());
        }

        public void setData(Map<String, Double> dailyRevenue) {
            this.data = dailyRevenue != null ? new LinkedHashMap<>(dailyRevenue) : new LinkedHashMap<>();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            setBackground(UIStyleUtil.bgCard());
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int width = getWidth();
                int height = getHeight();

                if (data.isEmpty()) {
                    g2.setColor(UIStyleUtil.fgSecondary());
                    g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                    String msg = "Chưa có dữ liệu doanh thu (Completed) trong kỳ thống kê này";
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(msg, (width - fm.stringWidth(msg)) / 2, height / 2);
                    return;
                }

                int padLeft = 64;
                int padRight = 24;
                int padTop = 26;
                int padBottom = 30;
                int chartW = Math.max(1, width - padLeft - padRight);
                int chartH = Math.max(1, height - padTop - padBottom);

                double maxVal = 0;
                for (double v : data.values()) {
                    if (v > maxVal) maxVal = v;
                }
                if (maxVal <= 0) maxVal = 100_000;
                // Làm tròn trục Y lên bội số đẹp
                double yMax = Math.ceil(maxVal / 50_000.0) * 50_000.0;

                // Vẽ lưới ngang & nhãn trục Y
                int gridLines = 4;
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                FontMetrics fmY = g2.getFontMetrics();
                Stroke dashed = new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{4, 4}, 0);
                Stroke solid = new BasicStroke(1f);

                for (int i = 0; i <= gridLines; i++) {
                    int y = padTop + chartH - (i * chartH / gridLines);
                    double tickVal = (yMax * i) / gridLines;
                    g2.setColor(i == 0 ? UIStyleUtil.borderSubtle() : UIStyleUtil.gridLine());
                    g2.setStroke(i == 0 ? solid : dashed);
                    g2.drawLine(padLeft, y, padLeft + chartW, y);

                    String tickLabel = formatShortMoney(tickVal);
                    g2.setColor(UIStyleUtil.fgSecondary());
                    g2.drawString(tickLabel, padLeft - fmY.stringWidth(tickLabel) - 8, y + fmY.getAscent() / 2 - 1);
                }
                g2.setStroke(solid);

                // Vẽ các cột doanh thu
                int n = data.size();
                int slotW = chartW / n;
                int barW = Math.min(54, Math.max(18, (int) (slotW * 0.48)));

                int idx = 0;
                for (Map.Entry<String, Double> entry : data.entrySet()) {
                    String day = entry.getKey();
                    double val = entry.getValue();

                    int barH = (int) Math.round((val / yMax) * chartH);
                    int x = padLeft + idx * slotW + (slotW - barW) / 2;
                    int y = padTop + chartH - barH;

                    // Gradient màu nâu cà phê / caramel sang trọng
                    Color barTop = UIStyleUtil.isDarkMode() ? UIStyleUtil.BROWN_ACCENT : new Color(139, 90, 43);
                    Color barBot = UIStyleUtil.isDarkMode() ? new Color(139, 90, 43) : BROWN_PRIMARY;
                    GradientPaint gp = new GradientPaint(x, y, barTop, x, padTop + chartH, barBot);
                    g2.setPaint(gp);
                    g2.fillRoundRect(x, y, barW, Math.max(barH, 2), 8, 8);
                    if (barH > 8) {
                        g2.fillRect(x, y + barH - 6, barW, 6);
                    }

                    // Giá trị phía trên cột
                    String valLabel = formatShortMoney(val);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                    g2.setColor(UIStyleUtil.fgTitleAccent());
                    FontMetrics fmVal = g2.getFontMetrics();
                    g2.drawString(valLabel, x + (barW - fmVal.stringWidth(valLabel)) / 2, y - 6);

                    // Nhãn ngày phía dưới trục X
                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                    g2.setColor(UIStyleUtil.fgPrimary());
                    FontMetrics fmDay = g2.getFontMetrics();
                    g2.drawString(day, x + (barW - fmDay.stringWidth(day)) / 2, padTop + chartH + 17);

                    idx++;
                }
            } finally {
                g2.dispose();
            }
        }

        private String formatShortMoney(double amount) {
            if (amount >= 1_000_000) {
                return String.format("%.1fM", amount / 1_000_000.0);
            } else if (amount >= 1_000) {
                return String.format("%.0fk", amount / 1_000.0);
            }
            return String.format("%.0f", amount);
        }
    }
}
