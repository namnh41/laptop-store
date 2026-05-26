package com.example.demo.module.auth.dto;

public class AuthResponse {
    public String accessToken;
    public String refreshToken;
    public UserInfo user;

    public static class UserInfo {
        public Long id;
        public String email;
        public String fullName;
        public String avatarUrl;
        public String role;
        public Boolean mustChangePassword;
    }
}