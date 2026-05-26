package com.example.demo.module.auth;

import com.example.demo.common.ApiResponse;
import com.example.demo.module.auth.dto.*;
import com.example.demo.module.auth.dto.RegisterRequest;
import com.example.demo.module.user.User;
import com.example.demo.module.user.UserRepository;
import com.example.demo.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // POST /auth/register
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        User user = authService.register(request.email, request.password, request.fullName);
        AuthResponse response = buildAuthResponse(user);
        return ResponseEntity.ok(ApiResponse.success("Đăng ký thành công", response));
    }

    // POST /auth/login
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        User user = authService.login(request.email, request.password);
        AuthResponse response = buildAuthResponse(user);
        return ResponseEntity.ok(ApiResponse.success("Đăng nhập thành công", response));
    }

    // POST /auth/refresh
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {

        RefreshToken refreshToken = authService.findRefreshToken(request.refreshToken);
        User user = refreshToken.getUser();
        AuthResponse response = buildAuthResponse(user);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    // POST /auth/logout
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @Valid @RequestBody RefreshTokenRequest request) {

        authService.revokeRefreshToken(request.refreshToken);
        return ResponseEntity.ok(ApiResponse.success("Đăng xuất thành công"));
    }

    // POST /auth/google  (nhận token từ Google, frontend gửi lên)
    @PostMapping("/google")
    public ResponseEntity<ApiResponse<AuthResponse>> googleLogin(
            @RequestBody GoogleLoginRequest request) {

        // Frontend gửi idToken từ Google SDK lên
        // Backend verify token với Google và lấy thông tin user
        // (Logic verify Google token sẽ bổ sung khi setup OAuth2)
        User user = authService.loginWithGoogle(
                request.googleId, request.email, request.fullName, request.avatarUrl);
        AuthResponse response = buildAuthResponse(user);
        return ResponseEntity.ok(ApiResponse.success("Đăng nhập thành công", response));
    }

    // ==================== PRIVATE ====================

    private AuthResponse buildAuthResponse(User user) {
        String accessToken  = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        authService.createRefreshToken(user, refreshToken, 30); // 30 ngày

        AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo();
        userInfo.id                 = user.getId();
        userInfo.email              = user.getEmail();
        userInfo.fullName           = user.getFullName();
        userInfo.avatarUrl          = user.getAvatarUrl();
        userInfo.role               = user.getRole().getName().name();
        userInfo.mustChangePassword = user.getMustChangePassword();

        AuthResponse response = new AuthResponse();
        response.accessToken  = accessToken;
        response.refreshToken = refreshToken;
        response.user         = userInfo;
        return response;
    }

}
