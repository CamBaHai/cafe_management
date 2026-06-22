package com.cafe.management.view;

import com.cafe.management.service.AuthService;
import com.cafe.management.dto.LoginRequest;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import com.cafe.management.dto.LoginResponse;

import javax.swing.*;
import java.awt.*;

@Component
public class LoginFrame extends JFrame {

    @Autowired
    private AuthService authService;

    @Autowired // THÊM DÒNG NÀY ĐỂ HẾT ĐỎ BIẾN mainDashboard
    private MainDashboard mainDashboard;

    @Autowired
    @Lazy
    private RegisterFrame registerFrame;

    @Autowired
    private CustomComponent component;

    private JTextField txtUsername;
    private JPasswordField txtPassword;

    // Định nghĩa các mã màu từ bản thiết kế
    private Color bgBrown = new Color(78, 56, 49);
    private Color goldColor = new Color(218, 165, 32);

    public LoginFrame(){
    }
    @PostConstruct
    public void initLoginUI() {
        setTitle("Sign In");
        setSize(400, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(bgBrown);

        // Panel chính chứa toàn bộ nội dung
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(bgBrown);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        // Tiêu đề
        JLabel lblTitle = new JLabel("Sign in to your account");
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        mainPanel.add(lblTitle);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // --- Các trường nhập liệu ---
        txtUsername = new JTextField();
        JPanel userPanel = component.createCustomField("Username", "👤", txtUsername);
        userPanel.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT); // <-- THÊM DÒNG NÀY
        mainPanel.add(userPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        txtPassword = new JPasswordField();
        JPanel passPanel = component.createCustomField("Password", "🔑", txtPassword);
        passPanel.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT); // <-- THÊM DÒNG NÀY
        mainPanel.add(passPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // --- Nút Đăng nhập ---
        JButton btnLogin = new JButton("Sign In");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnLogin.setBackground(goldColor);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45)); // Chiều cao nút
        btnLogin.addActionListener(e -> handleLogin());
        btnLogin.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT); // <-- THÊM DÒNG NÀY
        mainPanel.add(btnLogin);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        // --- Nút Quên mật khẩu ---
        JButton btnForgot = new JButton("Forgot my password?");
        btnForgot.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnForgot.setForeground(new Color(200, 200, 200));
        btnForgot.setContentAreaFilled(false);
        btnForgot.setBorderPainted(false);
        btnForgot.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnForgot.setAlignmentX(java.awt.Component.RIGHT_ALIGNMENT);
        btnForgot.addActionListener(e -> showForgotDialog());

        // Gói nút forgot vào panel để căn phải
        JPanel forgotPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        forgotPanel.setBackground(bgBrown);
        forgotPanel.add(btnForgot);
        forgotPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        forgotPanel.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT); // <-- THÊM DÒNG NÀY
        mainPanel.add(forgotPanel);

        mainPanel.add(Box.createRigidArea(new Dimension(0, 40)));

        // --- Nút Đăng ký ---
        JButton btnGoRegister = new JButton("Register");
        btnGoRegister.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnGoRegister.setBackground(Color.WHITE);
        btnGoRegister.setForeground(goldColor);
        btnGoRegister.setFocusPainted(false);
        btnGoRegister.setBorderPainted(false);
        btnGoRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGoRegister.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnGoRegister.addActionListener(e -> registerFrame.setVisible(true));
        btnGoRegister.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT); // <-- THÊM DÒNG NÀY
        mainPanel.add(btnGoRegister);

        add(mainPanel);
    }

    private void handleLogin() {
        try {
            LoginRequest request = new LoginRequest(txtUsername.getText(), new String(txtPassword.getPassword()));
            LoginResponse response = authService.login(request);

            // BƯỚC QUAN TRỌNG NHẤT:
            // Truyền cả đối tượng User vào Dashboard trước khi hiện màn hình lên
            mainDashboard.setCurrentUser(response.getUser());
            mainDashboard.setupPermissions(response.getRole());

            this.setVisible(false);
            mainDashboard.setCurrentUser(response.getUser());
            mainDashboard.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
        }
    }

    private void showForgotDialog() {
        String email = JOptionPane.showInputDialog(this, "Nhập email để nhận mã OTP:");
        if (email != null && !email.isEmpty()) {
            try {
                // Gọi Service gửi OTP
                String msg = authService.forgotPassword(email);
                JOptionPane.showMessageDialog(this, msg);

                // Sau khi gửi OTP thành công, hiện tiếp bảng nhập OTP và mật khẩu mới
                showResetPasswordDialog(email);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
            }
        }
    }

    private void showResetPasswordDialog(String email) {
        JTextField otpField = new JTextField();
        JPasswordField newPassField = new JPasswordField();
        Object[] message = {
                "Mã OTP (6 số):", otpField,
                "Mật khẩu mới:", newPassField
        };

        int option = JOptionPane.showConfirmDialog(null, message, "Đặt lại mật khẩu", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                authService.resetPassword(email, otpField.getText(), new String(newPassField.getPassword()));
                JOptionPane.showMessageDialog(this, "Đổi mật khẩu thành công!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
            }
        }
    }

}