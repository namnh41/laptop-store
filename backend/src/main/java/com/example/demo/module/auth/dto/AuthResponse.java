package com.example.demo.module.auth.dto;

import lombok.Data;

@Data
public class AuthResponse {
    public String accessToken;
    public String refreshToken;
    public UserInfo user;

    @Data
    public static class UserInfo {
        public Long id;
        public String email;
        public String fullName;
        public String avatarUrl;
        public String role;
    }
}