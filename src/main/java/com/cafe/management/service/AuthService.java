package com.cafe.management.service;

import com.cafe.management.model.Role;
import com.cafe.management.dto.LoginRequest;
import com.cafe.management.dto.RegisterRequest;
import com.cafe.management.dto.LoginResponse;
import com.cafe.management.model.User;
import com.cafe.management.repository.UserRepository;
import com.cafe.management.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;


@Service
public class AuthService {

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Gọi cỗ máy "in vé" vào đây
    @Autowired
    private JwtUtil jwtUtil;

    public String register(RegisterRequest request) {

        // 1. Kiểm tra username đã tồn tại chưa
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Tên đăng nhập này đã có người sử dụng!");
        }

        // 2. Kiểm tra email đã tồn tại chưa
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email này đã được đăng ký cho một tài khoản khác!");
        }

        // 3. Tạo User mới
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());

        // 4. Mã hóa mật khẩu
        String hashedPassword = passwordEncoder.encode(request.getPassword());
        user.setPassword(hashedPassword);

        // 5. Set quyền mặc định là STAFF (Nhân viên mới đăng ký chưa có quyền Admin/Manager)
        user.setRole(Role.STAFF);
        user.setVerified(false);

        // Chỉ cần lưu 1 lần duy nhất
        userRepository.save(user);

        // 6. Lưu vào MySQL
        userRepository.save(user);

        return "Đăng ký thành công! Hãy dùng Tên đăng nhập để đăng nhập nhé.";
    }

    // --- THÊM HÀM NÀY ĐỂ ADMIN CÓ THỂ PHÂN QUYỀN ---
//    public String changeUserRole(String targetUsername, Role newRole, String adminUsername) {
//        // 1. Kiểm tra người thực hiện có phải Admin không (Bảo mật tầng Service)
//        User admin = userRepository.findByUsername(adminUsername)
//                .orElseThrow(() -> new RuntimeException("Không tìm thấy Admin"));
//
//        if (admin.getRole() != Role.ADMIN) {
//            throw new RuntimeException("Bạn không có quyền thực hiện thao tác này!");
//        }
//
//        // 2. Tìm User cần được phân quyền
//        User targetUser = userRepository.findByUsername(targetUsername)
//                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên: " + targetUsername));
//
//        // 3. Cập nhật quyền mới
//        targetUser.setRole(newRole);
//        userRepository.save(targetUser);
//
//        return "Đã cập nhật quyền cho " + targetUsername + " thành " + newRole;
//    }

    // Đăng nhập
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Tên đăng nhập không tồn tại!"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Mật khẩu không chính xác!");
        }

        String token = jwtUtil.generateToken(user.getUsername());

        // Trả về đối tượng LoginResponse chứa cả Token và Role
        return new LoginResponse(token, user.getRole(), user);
    }

    @Autowired
    private EmailService emailService; // Tiêm cái service gửi mail vào đây
    // Quên mật khẩu
    public String forgotPassword(String email) {
        // 1. Kiểm tra xem email có tồn tại không
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email không tồn tại trong hệ thống!"));

        // 2. Tạo mã OTP 6 số ngẫu nhiên
        String otp = String.valueOf((int) (Math.random() * 900000) + 100000);

        // 3. Lưu OTP và thời gian hết hạn (ví dụ 5 phút)
        user.setOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(5));
        userRepository.save(user);

        // 4. Gửi mail
        emailService.sendOtpEmail(user.getEmail(), otp);

        return "Mã OTP đã được gửi đến email của bạn!";
    }

    public String resetPassword(String email, String otp, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email không tồn tại!"));

        // Kiểm tra OTP có khớp và còn hạn không
        if (user.getOtp() == null || !user.getOtp().equals(otp) ||
                user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Mã OTP không hợp lệ hoặc đã hết hạn!");
        }

        // Đổi mật khẩu mới (phải mã hóa nhé)
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setOtp(null); // Xóa OTP sau khi dùng xong
        user.setOtpExpiry(null);
        userRepository.save(user);

        return "Đổi mật khẩu thành công!";
    }

    @Transactional // Đảm bảo dữ liệu được cập nhật xuống DB ngay lập tức
    public void updateRole(Long userId, Role newRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng!"));
        user.setRole(newRole);
        userRepository.save(user); // Lưu thay đổi
    }

    // xóa nhân viên
    @Transactional
    public void deleteUser(Long userId) {
        userRepository.deleteById(userId);
    }

    // sửa nhân viên
    @Transactional
    public void updateUser(Long userId, String newUsername, String newEmail) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        user.setUsername(newUsername);
        user.setEmail(newEmail);
        userRepository.save(user);
    }
}