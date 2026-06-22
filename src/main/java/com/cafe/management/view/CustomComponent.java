package com.cafe.management.view;

import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

@Component
public class CustomComponent extends JPanel {
    // Hàm tạo ô nhập liệu có icon và viền vàng ở dưới
    JPanel createCustomField(String placeholder, String iconText, JTextField textField) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(new Color(245, 245, 245)); // Nền hơi xám trắng
        // Viền dưới màu vàng dày 3px, các viền khác 0px
        panel.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 3, 0, new Color(218, 165, 32)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10) // Padding
        ));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45)); // Cố định chiều cao

        // Icon (Dùng Unicode tạm thời, bạn có thể thay bằng ImageIcon nếu có file ảnh)
        JLabel iconLabel = new JLabel(iconText);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        iconLabel.setForeground(new Color(218, 165, 32));
        panel.add(iconLabel, BorderLayout.WEST);

        // Cấu hình TextField
        textField.setBorder(null); // Bỏ viền mặc định
        textField.setBackground(new Color(245, 245, 245));
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Xử lý Placeholder giả lập (Làm mờ chữ khi chưa nhập)
        textField.setForeground(Color.GRAY);
        textField.setText(placeholder);
        if (textField instanceof JPasswordField) ((JPasswordField) textField).setEchoChar((char) 0); // Hiện chữ thay vì dấu *

        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (textField.getText().equals(placeholder)) {
                    textField.setText("");
                    textField.setForeground(Color.BLACK);
                    if (textField instanceof JPasswordField) ((JPasswordField) textField).setEchoChar('•');
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (textField.getText().isEmpty()) {
                    textField.setForeground(Color.GRAY);
                    textField.setText(placeholder);
                    if (textField instanceof JPasswordField) ((JPasswordField) textField).setEchoChar((char) 0);
                }
            }
        });

        panel.add(textField, BorderLayout.CENTER);
        return panel;
    }
}
