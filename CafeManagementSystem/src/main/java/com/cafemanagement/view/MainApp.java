package com.cafemanagement.view;

import com.cafemanagement.util.UIStyleUtil;

import javax.swing.*;

public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Khởi tạo FlatLaf kèm bo tròn hiện đại và font chuẩn toàn ứng dụng
            UIStyleUtil.setupLookAndFeel(false);

            LoginForm loginForm = new LoginForm();
            loginForm.setVisible(true);
        });
    }
}
