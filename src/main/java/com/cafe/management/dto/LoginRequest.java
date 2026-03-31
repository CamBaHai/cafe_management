package com.cafe.management.dto;

public class LoginRequest {
    private String username;
    private String password;

    // Constructor không tham số
    public LoginRequest() {
    }

    // Constructor có 2 tham số (Cái này sẽ sửa lỗi ở LoginFrame)
    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Getter và Setter
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}