package com.cafe.management.Controller;

import com.cafe.management.dto.LoginRequest;
import com.cafe.management.dto.LoginResponse;
import com.cafe.management.dto.RegisterRequest;
import com.cafe.management.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    // API Đăng ký tài khoản
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            // Gọi tầng Service để xử lý logic
            String result = authService.register(request);
            // Trả về mã 200 OK và thông báo thành công
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            // Nếu có lỗi (ví dụ: trùng email), trả về mã 400 Bad Request
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Thêm API Đăng nhập này vào dưới API Đăng ký
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        // Sửa dòng này: Hứng bằng LoginResponse thay vì String
        LoginResponse response = authService.login(request);

        // Trả về cả đối tượng response (bao gồm token và role) cho phía client
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestParam String email) {
        try {
            return ResponseEntity.ok(authService.forgotPassword(email));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestParam String email, @RequestParam String otp, @RequestParam String newPassword) {
        try {
            return ResponseEntity.ok(authService.resetPassword(email, otp, newPassword));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}