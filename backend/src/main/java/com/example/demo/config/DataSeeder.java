package com.example.demo.config;

import com.example.demo.module.user.Role;
import com.example.demo.module.user.RoleRepository;
import com.example.demo.module.user.User;
import com.example.demo.module.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // 1. Khởi tạo các Role cơ bản nếu chưa có trong DB
        for (Role.RoleName roleName : Role.RoleName.values()) {
            roleRepository.findByName(roleName).orElseGet(() -> {
                Role role = new Role();
                role.setName(roleName);
                role.setDescription("Vai trò " + roleName.name());
                return roleRepository.save(role);
            });
        }

        // 2. Tạo hoặc cập nhật tài khoản admin mặc định để luôn đảm bảo mật khẩu là 123456
        Role adminRole = roleRepository.findByName(Role.RoleName.ADMIN)
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy Role ADMIN"));

        User admin = userRepository.findByEmail("admin@gmail.com").orElse(new User());
        admin.setEmail("admin@gmail.com");
        admin.setPasswordHash(passwordEncoder.encode("123456"));
        admin.setFullName("Quản Trị Viên");
        admin.setRole(adminRole);
        admin.setIsActive(true);
        admin.setAuthProvider(User.AuthProvider.LOCAL);
        
        userRepository.save(admin);
        System.out.println("===============================================");
        System.out.println("Đã đồng bộ/tạo tài khoản mặc định: admin@gmail.com / 123456");
        System.out.println("===============================================");
    }
}
