package com.cafemanagement.view;

import com.cafemanagement.dao.CategoryDAO;
import com.cafemanagement.dao.ProductDAO;
import com.cafemanagement.model.Category;
import com.cafemanagement.model.Product;
import com.cafemanagement.model.User;
import com.cafemanagement.util.FormatUtil;
import com.cafemanagement.util.ImageUtil;
import com.cafemanagement.util.UIStyleUtil;
import com.cafemanagement.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Quản lý thực đơn và danh mục món ăn (Nền trắng, Panel điều khiển thao tác chuẩn xác)
 */
public class MenuPanel extends JPanel {
    private final User currentUser;
    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    private JTable tblProducts;
    private DefaultTableModel tableModel;
    private JComboBox<String> cbCategories;
    private JTextField txtSearch;
    private JLabel lblImagePreview;
    private JLabel lblPreviewName;
    private JLabel lblPreviewPrice;
    private List<Product> currentProducts;
    private List<Category> categoryList;
    private boolean isLoadingCategories = false;
    private CardLayout viewSwitchLayout;
    private JPanel viewSwitchPanel;
    private JPanel cardsGridPanel;
    private JPanel previewPanel;
    private JButton btnViewMode;
    private boolean isCardView = false;
    private int selectedCardIndex = -1;
    private final List<JPanel> renderedProductCards = new ArrayList<>();

    public static final Color BROWN_PRIMARY = new Color(74, 44, 17);

    public MenuPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE); // Toàn bộ nền màu trắng
        setBorder(new EmptyBorder(25, 30, 25, 30));

        initComponents();
        loadCategories();
        loadProducts();
    }

    private void initComponents() {
        // Top Toolbar
        JPanel topPanel = new JPanel(new BorderLayout(15, 0));
        topPanel.setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("Menu");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(40, 40, 40));
        topPanel.add(lblTitle, BorderLayout.WEST);

        // Action Buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setBackground(Color.WHITE);

        JButton btnAdd = new JButton("Add", ImageUtil.getButtonIcon("icon_add.png", 16));
        btnAdd.setBackground(new Color(46, 125, 50)); // Xanh lá
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnAdd.setFocusPainted(false);
        btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAdd.addActionListener(e -> showAddEditDialog(null));

        JButton btnEdit = new JButton("Edit", ImageUtil.getButtonIcon("icon_edit.png", 16));
        btnEdit.setBackground(BROWN_PRIMARY); // Nâu cà phê
        btnEdit.setForeground(Color.WHITE);
        btnEdit.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnEdit.setFocusPainted(false);
        btnEdit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEdit.addActionListener(e -> {
            int selected = tblProducts.getSelectedRow();
            if (selected >= 0 && currentProducts != null) {
                showAddEditDialog(currentProducts.get(selected));
            } else {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một món trong bảng để sửa!", "Thông Báo", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        JButton btnDelete = new JButton("Delete", ImageUtil.getButtonIcon("icon_delete.png", 16));
        btnDelete.setBackground(new Color(192, 57, 43)); // Đỏ
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnDelete.setFocusPainted(false);
        btnDelete.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDelete.addActionListener(e -> deleteSelectedProduct());

        JButton btnCategories = new JButton("Danh mục", ImageUtil.getButtonIcon("icon_menu.png", 16));
        btnCategories.setBackground(new Color(110, 50, 140));
        btnCategories.setForeground(Color.WHITE);
        btnCategories.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCategories.setFocusPainted(false);
        btnCategories.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCategories.addActionListener(e -> showManageCategoriesDialog());

        btnViewMode = new JButton("Dạng Thẻ", ImageUtil.getButtonIcon("icon_menu.png", 15));
        btnViewMode.setBackground(new Color(26, 86, 180)); // Xanh dương nổi bật
        btnViewMode.setForeground(Color.WHITE);
        btnViewMode.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnViewMode.setFocusPainted(false);
        btnViewMode.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnViewMode.setToolTipText("Chuyển đổi qua lại giữa Dạng Bảng và Dạng Thẻ (Grid)");
        btnViewMode.addActionListener(e -> toggleViewMode());
        actionPanel.add(btnViewMode);

        if (currentUser.isAdmin()) {
            actionPanel.add(btnCategories);
            actionPanel.add(btnAdd);
            actionPanel.add(btnEdit);
            actionPanel.add(btnDelete);
        }

        topPanel.add(actionPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // Center: Filter Bar + Table + Image Preview Sidebar
        JPanel centerPanel = new JPanel(new BorderLayout(0, 15));
        centerPanel.setBackground(Color.WHITE);

        // Filter Bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        filterBar.setBackground(Color.WHITE);

        filterBar.add(new JLabel("Phân loại:"));
        cbCategories = new JComboBox<>();
        cbCategories.setPreferredSize(new Dimension(200, 36));
        cbCategories.addActionListener(e -> filterByCategory());
        filterBar.add(cbCategories);

        filterBar.add(new JLabel("Tìm kiếm món:"));
        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(220, 36));
        txtSearch.addActionListener(e -> searchProducts());
        filterBar.add(txtSearch);

        JButton btnSearch = new JButton("Tìm", ImageUtil.getButtonIcon("icon_search.png", 15));
        btnSearch.setBackground(BROWN_PRIMARY);
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFocusPainted(false);
        btnSearch.addActionListener(e -> searchProducts());
        filterBar.add(btnSearch);

        JButton btnReset = new JButton("Tất cả");
        btnReset.setBackground(UIStyleUtil.bgNeutralButton());
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            isLoadingCategories = true;
            if (cbCategories.getItemCount() > 0) {
                cbCategories.setSelectedIndex(0);
            }
            isLoadingCategories = false;
            loadProducts();
        });
        filterBar.add(btnReset);

        centerPanel.add(filterBar, BorderLayout.NORTH);

        // Split view: Table/Card Grid (Left/Center) and Image Preview Card (Right)
        JPanel contentGrid = new JPanel(new BorderLayout(15, 0));
        contentGrid.setBackground(UIStyleUtil.bgMain());

        String[] cols = {"Mã ID", "Loại", "Tên Món / Đồ Uống", "Đơn Giá", "Mô Tả"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblProducts = new JTable(tableModel);
        UIStyleUtil.styleTable(tblProducts, new int[]{0}, new int[]{3}, -1);

        JScrollPane tableScroll = new JScrollPane(tblProducts);
        tableScroll.getViewport().setBackground(UIStyleUtil.bgMain());
        tableScroll.setBorder(BorderFactory.createLineBorder(UIStyleUtil.borderSubtle()));

        // Chế độ Lưới thẻ món (Menu Card Grid)
        cardsGridPanel = new JPanel(new GridLayout(0, 3, 14, 14));
        cardsGridPanel.setBackground(UIStyleUtil.bgMain());
        cardsGridPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel cardsWrapper = new JPanel(new BorderLayout());
        cardsWrapper.setBackground(UIStyleUtil.bgMain());
        cardsWrapper.add(cardsGridPanel, BorderLayout.NORTH);

        JScrollPane cardsScroll = new JScrollPane(cardsWrapper);
        cardsScroll.getViewport().setBackground(UIStyleUtil.bgMain());
        cardsScroll.setBorder(BorderFactory.createLineBorder(UIStyleUtil.borderSubtle()));
        cardsScroll.getVerticalScrollBar().setUnitIncrement(18);

        viewSwitchLayout = new CardLayout();
        viewSwitchPanel = new JPanel(viewSwitchLayout);
        viewSwitchPanel.setBackground(UIStyleUtil.bgMain());
        viewSwitchPanel.add(tableScroll, "table");
        viewSwitchPanel.add(cardsScroll, "cards");
        contentGrid.add(viewSwitchPanel, BorderLayout.CENTER);

        // Sidebar xem trước hình ảnh món ăn
        previewPanel = new JPanel(new BorderLayout(0, 10));
        previewPanel.setPreferredSize(new Dimension(240, 400));
        previewPanel.setBackground(UIStyleUtil.bgCard());
        previewPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyleUtil.borderSubtle()),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblPreviewTitle = new JLabel("HÌNH ẢNH MÓN", SwingConstants.CENTER);
        lblPreviewTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPreviewTitle.setForeground(UIStyleUtil.fgSecondary());
        previewPanel.add(lblPreviewTitle, BorderLayout.NORTH);

        lblImagePreview = new JLabel(ImageUtil.getImage("default_dish.png", 180, 180), SwingConstants.CENTER);
        lblImagePreview.setPreferredSize(new Dimension(190, 190));
        lblImagePreview.setBorder(BorderFactory.createLineBorder(UIStyleUtil.borderSubtle()));
        previewPanel.add(lblImagePreview, BorderLayout.CENTER);

        JPanel previewInfo = new JPanel(new GridLayout(2, 1, 0, 4));
        previewInfo.setOpaque(false);
        lblPreviewName = new JLabel("Chọn một món để xem", SwingConstants.CENTER);
        lblPreviewName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblPreviewName.setForeground(UIStyleUtil.fgTitleAccent());

        lblPreviewPrice = new JLabel(" ", SwingConstants.CENTER);
        lblPreviewPrice.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPreviewPrice.setForeground(UIStyleUtil.fgPriceAccent());

        previewInfo.add(lblPreviewName);
        previewInfo.add(lblPreviewPrice);
        previewPanel.add(previewInfo, BorderLayout.SOUTH);

        contentGrid.add(previewPanel, BorderLayout.EAST);
        centerPanel.add(contentGrid, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // Lắng nghe sự kiện click chọn dòng trong bảng để cập nhật hình ảnh xem trước
        tblProducts.getSelectionModel().addListSelectionListener(e -> {
            int selected = tblProducts.getSelectedRow();
            if (selected >= 0 && currentProducts != null && selected < currentProducts.size()) {
                selectedCardIndex = selected;
                updatePreview(currentProducts.get(selected));
                highlightSelectedCard();
            }
        });
    }

    private void toggleViewMode() {
        isCardView = !isCardView;
        if (isCardView) {
            btnViewMode.setText("Dạng Bảng");
            renderCards(currentProducts);
            viewSwitchLayout.show(viewSwitchPanel, "cards");
        } else {
            btnViewMode.setText("Dạng Thẻ");
            viewSwitchLayout.show(viewSwitchPanel, "table");
        }
    }

    private void updatePreview(Product p) {
        lblPreviewName.setText(p.getName());
        lblPreviewPrice.setText(FormatUtil.formatCurrency(p.getPrice()));
        String imgPath = p.getImagePath();
        if (imgPath == null || imgPath.trim().isEmpty()) {
            imgPath = "default_dish.png";
        }
        lblImagePreview.setIcon(ImageUtil.getImage(imgPath, 180, 180));
    }

    private void renderCards(List<Product> list) {
        cardsGridPanel.removeAll();
        renderedProductCards.clear();
        if (list == null || list.isEmpty()) {
            cardsGridPanel.setLayout(new BorderLayout());
            JLabel empty = new JLabel("Không có món nào phù hợp", SwingConstants.CENTER);
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            empty.setForeground(UIStyleUtil.fgSecondary());
            empty.setBorder(new EmptyBorder(40, 0, 40, 0));
            cardsGridPanel.add(empty, BorderLayout.CENTER);
        } else {
            cardsGridPanel.setLayout(new GridLayout(0, 3, 14, 14));
            for (int i = 0; i < list.size(); i++) {
                Product p = list.get(i);
                final int idx = i;
                JPanel card = new JPanel(new BorderLayout(0, 6));
                card.setBackground(UIStyleUtil.bgCard());
                card.setCursor(new Cursor(Cursor.HAND_CURSOR));
                card.setPreferredSize(new Dimension(170, 205));

                String imgPath = (p.getImagePath() == null || p.getImagePath().trim().isEmpty())
                        ? "default_dish.png" : p.getImagePath();
                JLabel lblPic = new JLabel(ImageUtil.getImage(imgPath, 145, 110), SwingConstants.CENTER);
                lblPic.setBorder(new EmptyBorder(4, 0, 2, 0));
                card.add(lblPic, BorderLayout.NORTH);

                JPanel info = new JPanel(new GridLayout(3, 1, 0, 2));
                info.setOpaque(false);

                JLabel lblCat = new JLabel(p.getCategoryName() != null ? p.getCategoryName() : "Khác", SwingConstants.CENTER);
                lblCat.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                lblCat.setForeground(UIStyleUtil.fgSecondary());

                JLabel lblName = new JLabel(p.getName(), SwingConstants.CENTER);
                lblName.setFont(new Font("Segoe UI", Font.BOLD, 13));
                lblName.setForeground(UIStyleUtil.fgPrimary());

                JLabel lblPrice = new JLabel(FormatUtil.formatCurrency(p.getPrice()), SwingConstants.CENTER);
                lblPrice.setFont(new Font("Segoe UI", Font.BOLD, 13));
                lblPrice.setForeground(UIStyleUtil.fgPriceAccent());

                info.add(lblCat);
                info.add(lblName);
                info.add(lblPrice);
                card.add(info, BorderLayout.CENTER);

                card.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        selectedCardIndex = idx;
                        if (idx < tblProducts.getRowCount()) {
                            tblProducts.setRowSelectionInterval(idx, idx);
                        }
                        updatePreview(p);
                        highlightSelectedCard();
                    }

                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (selectedCardIndex != idx) {
                            card.setBackground(UIStyleUtil.bgCardHover());
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        if (selectedCardIndex != idx) {
                            card.setBackground(UIStyleUtil.bgCard());
                        }
                    }
                });

                renderedProductCards.add(card);
                cardsGridPanel.add(card);
            }
            highlightSelectedCard();
        }
        cardsGridPanel.revalidate();
        cardsGridPanel.repaint();
    }

    private void highlightSelectedCard() {
        for (int i = 0; i < renderedProductCards.size(); i++) {
            JPanel card = renderedProductCards.get(i);
            boolean sel = (i == selectedCardIndex);
            card.setBackground(sel ? UIStyleUtil.bgSelection() : UIStyleUtil.bgCard());
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(sel ? BROWN_PRIMARY : UIStyleUtil.borderSubtle(), sel ? 2 : 1),
                    BorderFactory.createEmptyBorder(8, 8, 8, 8)
            ));
        }
    }

    public void applyTheme() {
        setBackground(UIStyleUtil.bgMain());
        UIStyleUtil.applyContainerTheme(this);
        UIStyleUtil.styleTable(tblProducts, new int[]{0}, new int[]{3}, -1);
        if (previewPanel != null) {
            previewPanel.setBackground(UIStyleUtil.bgCard());
            previewPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UIStyleUtil.borderSubtle()),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
        }
        lblPreviewName.setForeground(UIStyleUtil.fgTitleAccent());
        lblPreviewPrice.setForeground(UIStyleUtil.fgPriceAccent());
        if (isCardView) {
            renderCards(currentProducts);
        }
        repaint();
    }

    private void loadCategories() {
        isLoadingCategories = true;
        try {
            categoryList = categoryDAO.getAllCategories();
            cbCategories.removeAllItems();
            cbCategories.addItem("-- Tất cả danh mục --");
            for (Category c : categoryList) {
                cbCategories.addItem(c.getName());
            }
        } finally {
            isLoadingCategories = false;
        }
    }

    public void loadProducts() {
        currentProducts = productDAO.getAllProducts();
        renderTable(currentProducts);
    }

    private void filterByCategory() {
        if (isLoadingCategories) return;
        int idx = cbCategories.getSelectedIndex();
        if (idx <= 0) {
            loadProducts();
        } else if (categoryList != null && idx - 1 < categoryList.size()) {
            int catId = categoryList.get(idx - 1).getId();
            currentProducts = productDAO.getProductsByCategory(catId);
            renderTable(currentProducts);
        }
    }

    private void searchProducts() {
        String kw = txtSearch.getText().trim();
        if (kw.isEmpty()) {
            loadProducts();
        } else {
            currentProducts = productDAO.search(kw);
            renderTable(currentProducts);
        }
    }

    private void renderTable(List<Product> list) {
        tableModel.setRowCount(0);
        if (list != null && !list.isEmpty()) {
            for (Product p : list) {
                tableModel.addRow(new Object[]{
                        p.getId(),
                        p.getCategoryName() != null ? p.getCategoryName() : "Khác",
                        p.getName(),
                        FormatUtil.formatCurrency(p.getPrice()),
                        p.getDescription()
                });
            }
            tblProducts.setRowSelectionInterval(0, 0);
            selectedCardIndex = 0;
        } else {
            selectedCardIndex = -1;
            lblPreviewName.setText("Không có món nào");
            lblPreviewPrice.setText(" ");
            lblImagePreview.setIcon(ImageUtil.getImage("default_dish.png", 180, 180));
        }
        if (isCardView) {
            renderCards(list);
        }
    }

    /**
     * Hộp thoại Quản lý Danh mục (Thêm / Sửa / Xóa)
     */
    private void showManageCategoriesDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Quản lý Danh mục món", true);
        dialog.setSize(620, 440);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        DefaultTableModel catModel = new DefaultTableModel(new String[]{"ID", "Tên danh mục", "Mô tả"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblCats = new JTable(catModel);
        tblCats.setRowHeight(30);

        final List<Category> dialogCats = new java.util.ArrayList<>();
        Runnable reloadCatTable = () -> {
            dialogCats.clear();
            dialogCats.addAll(categoryDAO.getAllCategories());
            catModel.setRowCount(0);
            for (Category c : dialogCats) {
                catModel.addRow(new Object[]{c.getId(), c.getName(), c.getDescription() != null ? c.getDescription() : ""});
            }
            loadCategories();
            loadProducts();
        };
        reloadCatTable.run();

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(12, 15, 8, 15));
        JTextField txtCatName = new JTextField();
        JTextField txtCatDesc = new JTextField();
        formPanel.add(new JLabel("Tên danh mục (*):"));
        formPanel.add(txtCatName);
        formPanel.add(new JLabel("Mô tả:"));
        formPanel.add(txtCatDesc);

        tblCats.getSelectionModel().addListSelectionListener(ev -> {
            int row = tblCats.getSelectedRow();
            if (row >= 0 && row < dialogCats.size()) {
                Category c = dialogCats.get(row);
                txtCatName.setText(c.getName());
                txtCatDesc.setText(c.getDescription() != null ? c.getDescription() : "");
            }
        });

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnBar.setBackground(Color.WHITE);

        JButton btnCatAdd = new JButton("Thêm", ImageUtil.getButtonIcon("icon_add.png", 14));
        btnCatAdd.setBackground(new Color(46, 125, 50));
        btnCatAdd.setForeground(Color.WHITE);
        btnCatAdd.addActionListener(ev -> {
            String name = txtCatName.getText().trim();
            if (!ValidationUtil.requireNonEmpty(name, "Tên danh mục", dialog)) return;
            Category c = new Category(0, name, txtCatDesc.getText().trim());
            if (categoryDAO.addCategory(c)) {
                JOptionPane.showMessageDialog(dialog, "Thêm danh mục thành công!", "Thành Công", JOptionPane.INFORMATION_MESSAGE);
                txtCatName.setText("");
                txtCatDesc.setText("");
                reloadCatTable.run();
            } else {
                JOptionPane.showMessageDialog(dialog, "Lỗi thêm danh mục (Tên danh mục có thể đã tồn tại)!", "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton btnCatEdit = new JButton("Cập nhật", ImageUtil.getButtonIcon("icon_edit.png", 14));
        btnCatEdit.setBackground(BROWN_PRIMARY);
        btnCatEdit.setForeground(Color.WHITE);
        btnCatEdit.addActionListener(ev -> {
            int row = tblCats.getSelectedRow();
            if (row < 0 || row >= dialogCats.size()) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng chọn danh mục cần sửa!", "Thông Báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String name = txtCatName.getText().trim();
            if (!ValidationUtil.requireNonEmpty(name, "Tên danh mục", dialog)) return;
            Category c = dialogCats.get(row);
            c.setName(name);
            c.setDescription(txtCatDesc.getText().trim());
            if (categoryDAO.updateCategory(c)) {
                JOptionPane.showMessageDialog(dialog, "Cập nhật danh mục thành công!", "Thành Công", JOptionPane.INFORMATION_MESSAGE);
                reloadCatTable.run();
            } else {
                JOptionPane.showMessageDialog(dialog, "Lỗi cập nhật danh mục (Tên có thể bị trùng)!", "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton btnCatDel = new JButton("Xóa", ImageUtil.getButtonIcon("icon_delete.png", 14));
        btnCatDel.setBackground(new Color(192, 57, 43));
        btnCatDel.setForeground(Color.WHITE);
        btnCatDel.addActionListener(ev -> {
            int row = tblCats.getSelectedRow();
            if (row < 0 || row >= dialogCats.size()) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng chọn danh mục cần xóa!", "Thông Báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Category c = dialogCats.get(row);
            int confirm = JOptionPane.showConfirmDialog(dialog,
                    "Xóa danh mục \"" + c.getName() + "\"?\n(Các món thuộc danh mục này sẽ chuyển sang nhóm 'Khác')",
                    "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (categoryDAO.deleteCategory(c.getId())) {
                    JOptionPane.showMessageDialog(dialog, "Đã xóa danh mục thành công!", "Thành Công", JOptionPane.INFORMATION_MESSAGE);
                    txtCatName.setText("");
                    txtCatDesc.setText("");
                    reloadCatTable.run();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Không thể xóa danh mục này!", "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JButton btnClose = new JButton("Đóng");
        btnClose.addActionListener(ev -> dialog.dispose());

        btnBar.add(btnCatAdd);
        btnBar.add(btnCatEdit);
        btnBar.add(btnCatDel);
        btnBar.add(btnClose);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setBackground(Color.WHITE);
        southPanel.add(formPanel, BorderLayout.CENTER);
        southPanel.add(btnBar, BorderLayout.SOUTH);

        dialog.add(new JScrollPane(tblCats), BorderLayout.CENTER);
        dialog.add(southPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void deleteSelectedProduct() {
        int selected = tblProducts.getSelectedRow();
        if (selected < 0 || currentProducts == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn món cần xóa!", "Cảnh Báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Product p = currentProducts.get(selected);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn xóa món: " + p.getName() + " khỏi thực đơn?",
                "Xác nhận xóa món", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (productDAO.deleteProduct(p.getId())) {
                JOptionPane.showMessageDialog(this, "Đã xóa món thành công!", "Thành Công", JOptionPane.INFORMATION_MESSAGE);
                loadProducts();
            } else {
                JOptionPane.showMessageDialog(this, "Không thể xóa món này vì đã phát sinh trong hóa đơn lịch sử!", "Lỗi Xóa", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Hộp thoại Thêm / Sửa món ăn với Kiểm lỗi nhập liệu (Validation) và Chọn ảnh từ thư mục images/
     */
    private void showAddEditDialog(Product product) {
        boolean isEdit = (product != null);
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                isEdit ? "Chỉnh sửa thông tin món" : "Thêm món mới vào thực đơn", true);
        dialog.setSize(520, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 15));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(25, 30, 20, 30));

        JTextField txtName = new JTextField(isEdit ? product.getName() : "");
        JComboBox<Category> cbCat = new JComboBox<>();
        for (Category c : categoryList) cbCat.addItem(c);
        if (isEdit && product.getCategoryId() > 0) {
            for (int i = 0; i < categoryList.size(); i++) {
                if (categoryList.get(i).getId() == product.getCategoryId()) {
                    cbCat.setSelectedIndex(i);
                    break;
                }
            }
        }

        JTextField txtPrice = new JTextField(isEdit ? String.valueOf((long) product.getPrice()) : "");
        JTextArea txtDesc = new JTextArea(isEdit ? product.getDescription() : "", 3, 20);
        txtDesc.setLineWrap(true);

        // Panel chọn ảnh từ thư mục images/
        JPanel imgChooserPanel = new JPanel(new BorderLayout(5, 0));
        imgChooserPanel.setBackground(Color.WHITE);
        JTextField txtImg = new JTextField(isEdit && product.getImagePath() != null ? product.getImagePath() : "images/cafe_den.png");
        JButton btnBrowse = new JButton("📁 Chọn...");
        btnBrowse.addActionListener(e -> {
            File imagesDir = ImageUtil.getImagesDirectory();
            JFileChooser fc = new JFileChooser(imagesDir);
            int res = fc.showOpenDialog(dialog);
            if (res == JFileChooser.APPROVE_OPTION) {
                File chosen = fc.getSelectedFile();
                if (imagesDir.isDirectory() && chosen.getParentFile() != null
                        && chosen.getParentFile().getAbsoluteFile().equals(imagesDir.getAbsoluteFile())) {
                    txtImg.setText("images/" + chosen.getName());
                } else {
                    txtImg.setText(chosen.getAbsolutePath());
                }
            }
        });
        imgChooserPanel.add(txtImg, BorderLayout.CENTER);
        imgChooserPanel.add(btnBrowse, BorderLayout.EAST);

        form.add(new JLabel("Tên món / đồ uống (*):"));
        form.add(txtName);
        form.add(new JLabel("Danh mục (*):"));
        form.add(cbCat);
        form.add(new JLabel("Đơn giá VNĐ (Số dương > 0) (*):"));
        form.add(txtPrice);
        form.add(new JLabel("Tệp ảnh (trong thư mục images/):"));
        form.add(imgChooserPanel);
        form.add(new JLabel("Mô tả chi tiết:"));
        form.add(new JScrollPane(txtDesc));

        dialog.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        btnPanel.setBackground(Color.WHITE);

        JButton btnSave = new JButton(isEdit ? "Lưu thay đổi" : "Thêm vào Menu", ImageUtil.getButtonIcon("icon_add.png", 16));
        btnSave.setBackground(BROWN_PRIMARY);
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 13));

        btnSave.addActionListener(e -> {
            String name = txtName.getText().trim();
            String priceStr = txtPrice.getText().trim();

            // 1. KIỂM LỖI NHẬP LIỆU (VALIDATION)
            if (!ValidationUtil.requireNonEmpty(name, "Tên món / đồ uống", dialog)) {
                txtName.requestFocus();
                return;
            }

            // 2. Bẫy lỗi giá tiền: Bắt buộc phải là số dương lớn hơn 0
            Double price = ValidationUtil.parsePositiveDouble(priceStr, "Đơn giá", dialog);
            if (price == null) {
                txtPrice.requestFocus();
                return;
            }

            Category selectedCat = (Category) cbCat.getSelectedItem();
            int catId = selectedCat != null ? selectedCat.getId() : 1;
            String imagePath = txtImg.getText().trim();
            if (imagePath.isEmpty()) {
                imagePath = "images/default_dish.png";
            }

            if (isEdit) {
                product.setName(name);
                product.setCategoryId(catId);
                product.setPrice(price);
                product.setDescription(txtDesc.getText().trim());
                product.setImagePath(imagePath);
                if (productDAO.updateProduct(product)) {
                    JOptionPane.showMessageDialog(dialog, "Cập nhật thông tin món thành công!", "Thành Công", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadProducts();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Lỗi cập nhật CSDL!", "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                Product newP = new Product(0, catId, name, txtDesc.getText().trim(), price, imagePath);
                if (productDAO.addProduct(newP)) {
                    JOptionPane.showMessageDialog(dialog, "Thêm món vào Menu thành công!", "Thành Công", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadProducts();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Lỗi thêm món vào CSDL!", "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JButton btnCancel = new JButton("Hủy bỏ");
        btnCancel.addActionListener(e -> dialog.dispose());

        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);
        dialog.add(btnPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
}
