package com.example.demo.module.auth.dto;

import jakarta.validation.constraints.NotBlank;

public class RefreshTokenRequest {
    @NotBlank(message = "Refresh token không được để trống")
    public String refreshToken;
}
