package com.cafe.management.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    // Đây là "Con dấu" để đóng mộc lên vé. Phải đủ dài và bảo mật!
    private static final String SECRET_STRING = "DayLaMotChuoiBaoMatCucKyDaiVaPhucTapChoQuanLyQuanCafe2026!!!";
    private final Key key = Keys.hmacShaKeyFor(SECRET_STRING.getBytes());

    // Thời gian sống của vé: 1 ngày (tính bằng milliseconds: 24h * 60m * 60s * 1000)
    private static final long EXPIRATION_TIME = 86400000;

    // 1. Hàm tạo Token (In vé)
    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username) // Lưu tên người dùng vào vé
                .setIssuedAt(new Date()) // Thời gian in vé
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)) // Thời gian hết hạn
                .signWith(key, SignatureAlgorithm.HS256) // Đóng mộc bằng thuật toán HS256
                .compact();
    }

    // 2. Hàm lấy Tên đăng nhập từ Token (Đọc vé)
    public String extractUsername(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    // 3. Hàm kiểm tra vé hợp lệ không (Soát vé)
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true; // Vé xịn!
        } catch (Exception e) {
            return false; // Vé giả mạo hoặc đã hết hạn!
        }
    }
}