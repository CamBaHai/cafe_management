package com.cafe.management;

import com.cafe.management.model.Role;
import com.cafe.management.model.User;
import com.cafe.management.repository.UserRepository;
import com.cafe.management.view.LoginFrame;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.awt.*;

@SpringBootApplication
public class ManagementApplication {

	public static void main(String[] args) {
		// Chế độ headless(false) để chạy Swing
		ConfigurableApplicationContext context = new SpringApplicationBuilder(ManagementApplication.class)
				.headless(false)
				.run(args);

		// Hiển thị màn hình Login
		EventQueue.invokeLater(() -> {
			LoginFrame loginFrame = context.getBean(LoginFrame.class);
			loginFrame.setVisible(true);
		});
	}

	// TÁCH RA NGOÀI HÀM MAIN NHƯ THẾ NÀY:
	@Bean
	CommandLineRunner initAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		return args -> {
			// Xoá điều kiện cũ, kiểm tra trực tiếp username
			if (!userRepository.existsByUsername("admin")) {
				User admin = new User();
				admin.setUsername("admin");
				admin.setPassword(passwordEncoder.encode("admin123"));
				admin.setEmail("haicb.24ai@vku.udn.vn"); // Đổi email mới ở đây
				admin.setRole(Role.ADMIN);
				admin.setVerified(true);
				userRepository.save(admin);
				System.out.println("--------------------------------------");
				System.out.println(">>> ĐÃ TẠO ADMIN THÀNH CÔNG: admin / admin123");
				System.out.println("--------------------------------------");
			}
		};
	}
}