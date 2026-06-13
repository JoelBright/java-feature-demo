package com.example.authservice.dto;

public record AuthResponse(
        String email,
        String role,
        String token
) {
}
