package com.cafe.management.dto;

import com.cafe.management.model.Role;
import com.cafe.management.model.User;

public class LoginResponse {
    private String token;
    private Role role;
    private User user;

    // QUAN TRỌNG: Thứ tự phải là (String, Role)
    public LoginResponse(String token, Role role, User user) {
        this.token = token;
        this.role = role;
        this.user = user;
    }

    public String getToken() { return token; }
    public Role getRole() { return role; }
    public User getUser() { return user; }
}