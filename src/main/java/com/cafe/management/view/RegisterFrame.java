package com.cafe.management.view;

import com.cafe.management.dto.RegisterRequest;
import com.cafe.management.service.AuthService;
import jakarta.annotation.PostConstruct;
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
    @Lazy
    private LoginFrame loginFrame;
    @Autowired
    private CustomComponent component;

    private Color bgBrown = new Color(78, 56, 49);
    private Color goldColor = new Color(218, 165, 32);

    public RegisterFrame(){
    }

    @PostConstruct
    public void initRegisterUI() {
        setTitle("Sign Up");
        setSize(400, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(bgBrown);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(bgBrown);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel lblTitle = new JLabel("Create your account");
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        mainPanel.add(lblTitle);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // --- Các trường nhập liệu ---
        txtUsername = new JTextField();
        JPanel namePanel = component.createCustomField("Full name", "👤", txtUsername);
        namePanel.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT); // <-- THÊM DÒNG NÀY
        mainPanel.add(namePanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        txtEmail = new JTextField();
        JPanel emailPanel = component.createCustomField("Email address", "✉", txtEmail);
        emailPanel.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT); // <-- THÊM DÒNG NÀY
        mainPanel.add(emailPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        txtPassword = new JPasswordField();
        JPanel passPanel = component.createCustomField("Password", "🔑", txtPassword);
        passPanel.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT); // <-- THÊM DÒNG NÀY
        mainPanel.add(passPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        // --- Đã có tài khoản? ---
        JButton btnHaveAccount = new JButton("Already have account?");
        btnHaveAccount.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnHaveAccount.setForeground(new Color(200, 200, 200));
        btnHaveAccount.setContentAreaFilled(false);
        btnHaveAccount.setBorderPainted(false);
        btnHaveAccount.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel linkPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        linkPanel.setBackground(bgBrown);
        linkPanel.add(btnHaveAccount);
        linkPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        linkPanel.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT); // <-- THÊM DÒNG NÀY
        mainPanel.add(linkPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // --- Nút Sign Up ---
        JButton btnSignUp = new JButton("Sign Up");
        btnSignUp.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnSignUp.setBackground(goldColor);
        btnSignUp.setForeground(Color.WHITE);
        btnSignUp.setFocusPainted(false);
        btnSignUp.setBorderPainted(false);
        btnSignUp.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSignUp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnSignUp.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT); // <-- THÊM DÒNG NÀY
        mainPanel.add(btnSignUp);

        add(mainPanel);

        btnSignUp.addActionListener(e -> handleRegister());
        btnHaveAccount.addActionListener(e -> {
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


