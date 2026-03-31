package com.cafe.management.view;

import com.cafe.management.service.AuthService;
import com.cafe.management.dto.LoginRequest;
import org.springframework.beans.factory.annotation.Autowired;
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
    private RegisterFrame registerFrame;

    private JTextField txtUsername;
    private JPasswordField txtPassword;


    public LoginFrame() {
        setTitle("Cafe Management - Desktop");
        setSize(350, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

        // Form đăng nhập
        add(new JLabel(" Tên đăng nhập:"));
        txtUsername = new JTextField();
        add(txtUsername);

        add(new JLabel(" Mật khẩu:"));
        txtPassword = new JPasswordField();
        add(txtPassword);

        // Nút Đăng nhập
        JButton btnLogin = new JButton("Đăng Nhập");
        btnLogin.addActionListener(e -> handleLogin());
        add(btnLogin);

        // NÚT QUÊN MẬT KHẨU
        JButton btnForgot = new JButton("Quên mật khẩu?");
        btnForgot.setBorderPainted(false);
        btnForgot.setContentAreaFilled(false);
        btnForgot.setForeground(Color.BLUE);
        btnForgot.addActionListener(e -> showForgotDialog());
        add(btnForgot);

        JButton btnGoRegister = new JButton("Chưa có tài khoản? Đăng ký ngay");
        btnGoRegister.addActionListener(e -> {
            registerFrame.setVisible(true); // Hiện màn hình đăng ký
        });
        add(btnGoRegister);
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