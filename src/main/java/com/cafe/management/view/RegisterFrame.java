package com.cafe.management.view;

import com.cafe.management.dto.RegisterRequest;
import com.cafe.management.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;

@Component
public class RegisterFrame extends JFrame {

    @Autowired
    @Lazy
    private AuthService authService;

    private JTextField txtUsername, txtEmail;
    private JPasswordField txtPassword;
    @Autowired
    private LoginFrame loginFrame;

    public RegisterFrame() {
        setTitle("Đăng Ký Nhân Viên Mới");
        setSize(350, 400);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(7, 1, 10, 10));

        add(new JLabel("  Tên đăng nhập:"));
        txtUsername = new JTextField();
        add(txtUsername);

        add(new JLabel("  Email:"));
        txtEmail = new JTextField();
        add(txtEmail);

        add(new JLabel("  Mật khẩu:"));
        txtPassword = new JPasswordField();
        add(txtPassword);

        JButton btnRegister = new JButton("Đăng Ký");
        btnRegister.setBackground(new Color(111, 78, 55)); // Màu nâu cafe
        btnRegister.setForeground(Color.WHITE);
        add(btnRegister);

        // Nút quay lại Đăng nhập
        JButton btnBack = new JButton("Quay lại Đăng nhập");
        add(btnBack);

        btnRegister.addActionListener(e -> handleRegister());
        btnBack.addActionListener(e -> {
            this.setVisible(false);
            loginFrame.setVisible(true); //Quay lại màn hình đăng nhập
            // Chúng ta sẽ gọi LoginFrame hiện lên sau
        });
    }

    private void handleRegister() {
        try {
            RegisterRequest request = new RegisterRequest();
            request.setUsername(txtUsername.getText());
            request.setEmail(txtEmail.getText());
            request.setPassword(new String(txtPassword.getPassword()));

            String message = authService.register(request);
            JOptionPane.showMessageDialog(this, message);
            this.setVisible(false); // Đăng ký xong thì đóng để đăng nhập
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
        }
    }
}


