package com.cafe.management.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtRequestFilter jwtRequestFilter; // Gọi bác bảo vệ ra nhận việc

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Tắt tính năng bảo vệ CSRF vì chúng ta xài Token rồi
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**", "/login","/register", "/forgot-password","/css/**","/js/**").permitAll() // MỞ CỬA TỰ DO: Ai cũng vào được khu vực Đăng nhập/Đăng ký
                        .anyRequest().authenticated() // CÁC KHU VỰC KHÁC: Bắt buộc phải có vé (Token)
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS) // Quán không ghi sổ nợ, khách ra khỏi quán là quên luôn (Stateless)
                );

        // Bố trí bác bảo vệ đứng ngay trước cửa mặc định của hệ thống
        http.addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // Cỗ máy đóng dấu "Xác nhận đăng nhập thành công"
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    // Cỗ máy "băm" mật khẩu (Để không lưu mật khẩu thật của khách vào Database)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}