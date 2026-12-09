package com.cafemanagement.view;

import com.cafemanagement.dao.UserDAO;
import com.cafemanagement.model.User;
import com.cafemanagement.util.ImageUtil;
import com.cafemanagement.util.UIStyleUtil;
import com.cafemanagement.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Giao diện chính (Khung sườn ứng dụng với Sidebar màu nâu cà phê, vùng nội dung màu trắng)
 */
public class DashboardForm extends JFrame {
    private final User currentUser;
    private JPanel mainContentPanel;
    private CardLayout cardLayout;
    private final Map<String, JButton> navButtons = new HashMap<>();
    private String activeNav = "dashboard";
    private DashboardPanel pnlDashboard;
    private MenuPanel pnlMenu;
    private CustomersPanel pnlCustomers;
    private OrdersPanel pnlOrders;
    private UsersPanel pnlUsers;
    private JButton btnThemeToggle;
    private JLabel lblClock;
    private Thread clockThread;
    private volatile boolean clockRunning = false;
    private static final DateTimeFormatter CLOCK_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss - dd/MM/yyyy");

    // Bảng màu chuẩn: Panel điều khiển màu nâu cà phê, còn lại màu trắng
    public static final Color BROWN_PRIMARY = new Color(74, 44, 17);    // #4A2C11
    public static final Color BROWN_DARK = new Color(50, 28, 9);        // #321C09
    public static final Color BROWN_HOVER = new Color(98, 59, 25);      // #623B19
    public static final Color BROWN_ACCENT = new Color(212, 163, 115);  // #D4A373

    public DashboardForm(User user) {
        this.currentUser = user;
        setTitle("Coffee Shop - " + user.getFullname() + " [" + user.getRole() + "]");
        setIconImage(ImageUtil.getAppIcon());
        setSize(1200, 750);
        setMinimumSize(new Dimension(1024, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        startRealtimeClock();
    }

    private void initComponents() {
        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(Color.WHITE);

        // ========================================================
        // 1. PANEL ĐIỀU KHIỂN BÊN TRÁI (SIDEBAR - MÀU NÂU CÀ PHÊ)
        // ========================================================
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(250, 750));
        sidebar.setBackground(BROWN_PRIMARY);

        // Header thương hiệu, đồng hồ thời gian thực & người dùng (Nâu đậm hơn một chút để tạo chiều sâu)
        JPanel brandPanel = new JPanel(new BorderLayout(10, 8));
        brandPanel.setBackground(BROWN_DARK);
        brandPanel.setBorder(new EmptyBorder(22, 20, 18, 20));

        JPanel brandTop = new JPanel(new BorderLayout(0, 6));
        brandTop.setOpaque(false);

        JLabel lblLogo = new JLabel("CAFE MANAGEMENT", ImageUtil.getButtonIcon("cafe_logo.png", 32), SwingConstants.LEFT);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setIconTextGap(10);

        lblClock = new JLabel(LocalDateTime.now().format(CLOCK_FORMATTER), SwingConstants.RIGHT);
        lblClock.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblClock.setForeground(new Color(245, 214, 175));
        lblClock.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(90, 56, 26)),
                new EmptyBorder(2, 0, 8, 0)
        ));

        brandTop.add(lblLogo, BorderLayout.NORTH);
        brandTop.add(lblClock, BorderLayout.SOUTH);

        JPanel userBox = new JPanel(new GridLayout(2, 1, 0, 3));
        userBox.setOpaque(false);
        userBox.setBorder(new EmptyBorder(4, 0, 0, 0));

        JLabel lblUser = new JLabel("" + currentUser.getFullname());
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblUser.setForeground(new Color(250, 240, 230));

        JLabel lblRole = new JLabel("Role: " + (currentUser.isAdmin() ? "Quản trị viên (Admin)" : "Nhân viên (User)"));
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblRole.setForeground(BROWN_ACCENT);

        userBox.add(lblUser);
        userBox.add(lblRole);

        brandPanel.add(brandTop, BorderLayout.NORTH);
        brandPanel.add(userBox, BorderLayout.CENTER);
        sidebar.add(brandPanel, BorderLayout.NORTH);

        // Danh sách các nút chức năng điều khiển
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(BROWN_PRIMARY);
        menuPanel.setBorder(new EmptyBorder(15, 10, 15, 10));

        addNavButton(menuPanel, "Dashboard", "dashboard", "icon_dashboard.png");
        addNavButton(menuPanel, "Menu", "menu", "icon_menu.png");
        addNavButton(menuPanel, "Customers", "customers", "icon_customers.png");
        addNavButton(menuPanel, "Orders", "orders", "icon_orders.png");

        if (currentUser.isAdmin()) {
            addNavButton(menuPanel, "Users", "users", "icon_users.png");
        }

        sidebar.add(menuPanel, BorderLayout.CENTER);

        // Nút Chế độ Sáng/Tối, Đổi mật khẩu & Đăng xuất ở cuối sidebar điều khiển
        JPanel bottomPanel = new JPanel(new GridLayout(3, 1, 0, 8));
        bottomPanel.setBackground(BROWN_PRIMARY);
        bottomPanel.setBorder(new EmptyBorder(12, 15, 18, 15));

        btnThemeToggle = new JButton(UIStyleUtil.isDarkMode() ? "Chế độ Sáng" : "Chế độ Tối");
        btnThemeToggle.setPreferredSize(new Dimension(220, 36));
        btnThemeToggle.setBackground(BROWN_DARK);
        btnThemeToggle.setForeground(BROWN_ACCENT);
        btnThemeToggle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnThemeToggle.setFocusPainted(false);
        btnThemeToggle.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnThemeToggle.setBorder(BorderFactory.createLineBorder(new Color(115, 75, 38), 1));
        btnThemeToggle.addActionListener(e -> toggleTheme());
        bottomPanel.add(btnThemeToggle);

        JButton btnChangePass = new JButton("Đổi mật khẩu", ImageUtil.getButtonIcon("icon_edit.png", 16));
        btnChangePass.setPreferredSize(new Dimension(220, 38));
        btnChangePass.setBackground(BROWN_HOVER);
        btnChangePass.setForeground(Color.WHITE);
        btnChangePass.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnChangePass.setFocusPainted(false);
        btnChangePass.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnChangePass.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        btnChangePass.addActionListener(e -> showChangePasswordDialog());
        bottomPanel.add(btnChangePass);

        JButton btnLogout = new JButton("Sign Out", ImageUtil.getButtonIcon("icon_logout.png", 18));
        btnLogout.setPreferredSize(new Dimension(220, 40));
        btnLogout.setBackground(new Color(150, 40, 30)); // Đỏ nâu
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        btnLogout.addActionListener(e -> logout());
        bottomPanel.add(btnLogout);

        sidebar.add(bottomPanel, BorderLayout.SOUTH);
        rootPanel.add(sidebar, BorderLayout.WEST);

        // ========================================================
        // 2. KHU VỰC NỘI DUNG CHÍNH (TOÀN BỘ CÒN LẠI LÀ MÀU TRẮNG)
        // ========================================================
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(Color.WHITE);

        pnlDashboard = new DashboardPanel();
        pnlMenu = new MenuPanel(currentUser);
        pnlCustomers = new CustomersPanel();
        pnlOrders = new OrdersPanel(currentUser);

        mainContentPanel.add(pnlDashboard, "dashboard");
        mainContentPanel.add(pnlMenu, "menu");
        mainContentPanel.add(pnlCustomers, "customers");
        mainContentPanel.add(pnlOrders, "orders");

        if (currentUser.isAdmin()) {
            pnlUsers = new UsersPanel(currentUser);
            mainContentPanel.add(pnlUsers, "users");
        }

        rootPanel.add(mainContentPanel, BorderLayout.CENTER);
        setContentPane(rootPanel);

        // Mặc định chọn tab Tổng quan
        setActiveNav("dashboard");
        if (UIStyleUtil.isDarkMode()) {
            mainContentPanel.setBackground(UIStyleUtil.bgMain());
            pnlDashboard.applyTheme();
            pnlMenu.applyTheme();
            pnlCustomers.applyTheme();
            pnlOrders.applyTheme();
            if (pnlUsers != null) pnlUsers.applyTheme();
        }
    }

    private void addNavButton(JPanel container, String text, String cardName, String iconName) {
        JButton btn = new JButton(text, ImageUtil.getButtonIcon(iconName, 20));
        btn.setMaximumSize(new Dimension(230, 44));
        btn.setPreferredSize(new Dimension(230, 44));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setIconTextGap(12);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(BROWN_PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(4, 8, 4, 8),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> {
            cardLayout.show(mainContentPanel, cardName);
            setActiveNav(cardName);
            refreshActiveTab(cardName);
        });

        // Hiệu ứng Hover mượt mà khi di chuột qua các nút Sidebar
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!cardName.equals(activeNav)) {
                    btn.setBackground(new Color(88, 53, 22));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!cardName.equals(activeNav)) {
                    btn.setBackground(BROWN_PRIMARY);
                }
            }
        });

        navButtons.put(cardName, btn);
        container.add(btn);
        container.add(Box.createRigidArea(new Dimension(0, 8)));
    }

    private void toggleTheme() {
        boolean dark = UIStyleUtil.toggleDarkMode();
        btnThemeToggle.setText(dark ? "Chế độ Sáng" : "Chế độ Tối");
        mainContentPanel.setBackground(UIStyleUtil.bgMain());
        SwingUtilities.updateComponentTreeUI(this);
        setActiveNav(activeNav);
        if (pnlDashboard != null) pnlDashboard.applyTheme();
        if (pnlMenu != null) pnlMenu.applyTheme();
        if (pnlCustomers != null) pnlCustomers.applyTheme();
        if (pnlOrders != null) pnlOrders.applyTheme();
        if (pnlUsers != null) pnlUsers.applyTheme();
        repaint();
    }

    private void refreshActiveTab(String cardName) {
        switch (cardName) {
            case "dashboard" -> { if (pnlDashboard != null) pnlDashboard.loadData(); }
            case "menu" -> { if (pnlMenu != null) pnlMenu.loadProducts(); }
            case "customers" -> { if (pnlCustomers != null) pnlCustomers.loadCustomers(); }
            case "orders" -> { if (pnlOrders != null) pnlOrders.loadOrders(); }
            case "users" -> { if (pnlUsers != null) pnlUsers.loadUsers(); }
            default -> {}
        }
    }

    private void showChangePasswordDialog() {
        JDialog dialog = new JDialog(this, "Đổi mật khẩu - " + currentUser.getEmail(), true);
        dialog.setSize(430, 310);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 14));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(25, 28, 20, 28));

        JPasswordField txtOldPass = new JPasswordField();
        JPasswordField txtNewPass = new JPasswordField();
        JPasswordField txtConfirmPass = new JPasswordField();

        form.add(new JLabel("Mật khẩu hiện tại (*):"));
        form.add(txtOldPass);
        form.add(new JLabel("Mật khẩu mới (*):"));
        form.add(txtNewPass);
        form.add(new JLabel("Xác nhận mật khẩu mới (*):"));
        form.add(txtConfirmPass);

        dialog.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        btnPanel.setBackground(Color.WHITE);

        JButton btnSave = new JButton("Cập nhật mật khẩu", ImageUtil.getButtonIcon("icon_edit.png", 15));
        btnSave.setBackground(BROWN_PRIMARY);
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSave.addActionListener(e -> {
            String oldPass = new String(txtOldPass.getPassword()).trim();
            String newPass = new String(txtNewPass.getPassword()).trim();
            String confirmPass = new String(txtConfirmPass.getPassword()).trim();

            if (!ValidationUtil.requireNonEmpty(oldPass, "Mật khẩu hiện tại", dialog)) {
                txtOldPass.requestFocus();
                return;
            }
            if (!ValidationUtil.requireNonEmpty(newPass, "Mật khẩu mới", dialog)) {
                txtNewPass.requestFocus();
                return;
            }
            if (newPass.length() < 4) {
                JOptionPane.showMessageDialog(dialog, "Mật khẩu mới phải có ít nhất 4 ký tự!", "Cảnh Báo", JOptionPane.WARNING_MESSAGE);
                txtNewPass.requestFocus();
                return;
            }
            if (!newPass.equals(confirmPass)) {
                JOptionPane.showMessageDialog(dialog, "Mật khẩu xác nhận không khớp!", "Cảnh Báo", JOptionPane.WARNING_MESSAGE);
                txtConfirmPass.requestFocus();
                return;
            }
            if (oldPass.equals(newPass)) {
                JOptionPane.showMessageDialog(dialog, "Mật khẩu mới không được trùng mật khẩu hiện tại!", "Cảnh Báo", JOptionPane.WARNING_MESSAGE);
                txtNewPass.requestFocus();
                return;
            }

            UserDAO userDAO = new UserDAO();
            if (userDAO.changePassword(currentUser.getId(), oldPass, newPass)) {
                currentUser.setPassword(newPass);
                JOptionPane.showMessageDialog(dialog, "Đổi mật khẩu thành công!", "Thành Công", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Mật khẩu hiện tại không chính xác!", "Lỗi Đổi Mật Khẩu", JOptionPane.ERROR_MESSAGE);
                txtOldPass.requestFocus();
            }
        });

        JButton btnCancel = new JButton("Hủy bỏ");
        btnCancel.addActionListener(e -> dialog.dispose());

        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void setActiveNav(String cardName) {
        this.activeNav = cardName;
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton btn = entry.getValue();
            if (entry.getKey().equals(cardName)) {
                btn.setBackground(BROWN_HOVER);
                btn.setForeground(BROWN_ACCENT);
                btn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 4, 0, 0, BROWN_ACCENT),
                        BorderFactory.createEmptyBorder(6, 8, 6, 10)
                ));
            } else {
                btn.setBackground(BROWN_PRIMARY);
                btn.setForeground(Color.WHITE);
                btn.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 10));
            }
        }
    }

    /**
     * Khởi chạy luồng chạy ngầm (Thread) cập nhật đồng hồ thời gian thực mỗi giây
     */
    private void startRealtimeClock() {
        clockRunning = true;
        clockThread = new Thread(() -> {
            while (clockRunning) {
                String currentTime = LocalDateTime.now().format(CLOCK_FORMATTER);
                SwingUtilities.invokeLater(() -> {
                    if (lblClock != null) {
                        lblClock.setText(currentTime);
                    }
                });
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }, "RealtimeClock-Thread");
        clockThread.setDaemon(true);
        clockThread.start();
    }

    private void stopRealtimeClock() {
        clockRunning = false;
        if (clockThread != null) {
            clockThread.interrupt();
        }
    }

    @Override
    public void dispose() {
        stopRealtimeClock();
        super.dispose();
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn đăng xuất khỏi hệ thống?",
                "Xác nhận đăng xuất", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            stopRealtimeClock();
            new LoginForm().setVisible(true);
            dispose();
        }
    }
}
