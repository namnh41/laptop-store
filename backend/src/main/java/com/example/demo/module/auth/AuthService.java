package com.example.demo.module.auth;

import com.example.demo.module.user.Role;
import com.example.demo.module.user.RoleRepository;
import com.example.demo.module.user.User;
import com.example.demo.module.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    // ==================== ĐĂNG KÝ ====================

    @Transactional
    public User register(String email, String password, String fullName) {
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email đã được sử dụng: " + email);
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setFullName(fullName);
        user.setAuthProvider(User.AuthProvider.LOCAL);
        user.setIsActive(true);

        // Load Role từ DB thay vì tạo object rỗng
        Role role = roleRepository.findByName(Role.RoleName.CUSTOMER)
                .orElseThrow(() -> new RuntimeException("Role CUSTOMER không tồn tại, hãy chạy file SQL init"));
        user.setRole(role);

        return userRepository.save(user);
    }

    // ==================== ĐĂNG NHẬP JWT ====================

    public User login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email hoặc mật khẩu không đúng"));

        if (!user.getIsActive()) {
            throw new RuntimeException("Tài khoản đã bị khóa");
        }

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new RuntimeException("Email hoặc mật khẩu không đúng");
        }

        return user;
    }

    // ==================== GOOGLE OAUTH ====================

    @Transactional
    public User loginWithGoogle(String googleId, String email, String fullName, String avatarUrl) {
        Optional<User> existingByGoogleId = userRepository.findByGoogleId(googleId);
        if (existingByGoogleId.isPresent()) {
            User user = existingByGoogleId.get();
            user.setFullName(fullName);
            if (avatarUrl != null) user.setAvatarUrl(avatarUrl);
            return userRepository.save(user);
        }

        Optional<User> existingByEmail = userRepository.findByEmail(email);
        if (existingByEmail.isPresent()) {
            User user = existingByEmail.get();
            user.setGoogleId(googleId);
            user.setFullName(fullName);
            if (avatarUrl != null) user.setAvatarUrl(avatarUrl);
            return userRepository.save(user);
        }

        // Tạo tài khoản mới từ Google
        User user = new User();
        user.setEmail(email);
        user.setFullName(fullName);
        user.setAvatarUrl(avatarUrl);
        user.setGoogleId(googleId);
        user.setAuthProvider(User.AuthProvider.GOOGLE);
        user.setIsActive(true);

        Role role = roleRepository.findByName(Role.RoleName.CUSTOMER)
                .orElseThrow(() -> new RuntimeException("Role CUSTOMER không tồn tại"));
        user.setRole(role);

        return userRepository.save(user);
    }

    // ==================== REFRESH TOKEN ====================

    @Transactional
    public RefreshToken createRefreshToken(User user, String token, int daysValid) {
        refreshTokenRepository.deleteByUser(user);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(token);
        refreshToken.setExpiredAt(LocalDateTime.now().plusDays(daysValid));

        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken findRefreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Refresh token không hợp lệ"));

        if (refreshToken.getExpiredAt().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new RuntimeException("Refresh token đã hết hạn");
        }

        return refreshToken;
    }

    @Transactional
    public void revokeRefreshToken(String token) {
        refreshTokenRepository.deleteByToken(token);
    }

    // ==================== ĐỔI MẬT KHẨU ====================

    @Transactional
    public void changePassword(User user, String oldPassword, String newPassword) {
        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new RuntimeException("Mật khẩu cũ không đúng");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}