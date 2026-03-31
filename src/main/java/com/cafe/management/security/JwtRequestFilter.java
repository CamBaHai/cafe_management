package com.cafe.management.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil; // Cỗ máy in/soát vé của chúng ta

    @Autowired
    private UserDetailsService userDetailsService; // Cuốn sổ hộ khẩu (chứa thông tin User)

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        // 1. Lấy thông tin từ phần "Header" của request (giống như khách trình vé cho bảo vệ)
        final String authorizationHeader = request.getHeader("Authorization");

        String username = null;
        String jwtToken = null;

        // 2. Kiểm tra xem khách có đưa vé không và vé có đúng chuẩn bắt đầu bằng "Bearer " không
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwtToken = authorizationHeader.substring(7); // Cắt bỏ chữ "Bearer " để lấy đúng mã vé
            try {
                username = jwtUtil.extractUsername(jwtToken); // Dùng cỗ máy đọc tên từ vé
            } catch (Exception e) {
                System.out.println("Không thể đọc được vé hoặc vé đã hết hạn!");
            }
        }

        // 3. Nếu đọc được tên và người này chưa được ghi nhận là "đã vào quán"
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Đối chiếu tên trên vé với sổ hộ khẩu trong cơ sở dữ liệu
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

            // 4. Dùng cỗ máy soát vé xem có hợp lệ không
            if (jwtUtil.validateToken(jwtToken)) {
                // Nếu vé xịn, cấp thẻ ra vào (Cấp quyền trong Spring Security)
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // Đóng dấu "Đã xác thực" cho người này
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // 5. Mời người tiếp theo (Cho phép request đi tiếp vào bên trong Controller)
        chain.doFilter(request, response);
    }
}