//(File vừa tạo ở bước trước) Để tự động tạo tài khoản Admin mặc định khi chạy ứng dụng.
package com.petcare.shen.config;

import com.petcare.shen.entity.Role;
import com.petcare.shen.entity.User;
import com.petcare.shen.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Kiểm tra xem đã có tài khoản Admin nào chưa
        // (Ở đây mình kiểm tra theo email mặc định)
        String adminEmail = "admin@vetclinic.com";
        Optional<User> userOptional = userRepository.findByEmail(adminEmail);

        if (userOptional.isEmpty()) {
            // Nếu chưa có thì tạo mới (Seed Data)
            User admin = new User();
            admin.setFullName("Super Administrator");
            admin.setEmail(adminEmail);
            admin.setPhoneNumber("0909999999");
            admin.setRole(Role.ADMIN); // Role Admin trong bảng Users
            admin.setIsActive(true);
            
            // Mật khẩu mặc định: 123456
            admin.setPasswordHash(passwordEncoder.encode("123456"));

            userRepository.save(admin);
            
            System.out.println(">>> ĐÃ KHỞI TẠO TÀI KHOẢN ADMIN MẶC ĐỊNH: " + adminEmail);
        } else {
            System.out.println(">>> Tài khoản Admin đã tồn tại, bỏ qua bước khởi tạo.");
        }
    }
}